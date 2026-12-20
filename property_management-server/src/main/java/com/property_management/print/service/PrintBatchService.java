package com.property_management.print.service;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.property_management.print.model.BatchPrintRequest;
import com.property_management.print.model.PrintContext;
import com.property_management.print.model.PrintTemplate;
import com.property_management.print.model.RenderResult;
import com.property_management.print.support.PrintException;
import org.apache.pdfbox.io.MemoryUsageSetting;
import org.apache.pdfbox.multipdf.PDFMergerUtility;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.support.GeneratedKeyHolder;
import org.springframework.jdbc.support.KeyHolder;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.scheduling.concurrent.ThreadPoolTaskExecutor;
import org.springframework.stereotype.Service;

import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.sql.PreparedStatement;
import java.sql.Statement;
import java.sql.Timestamp;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Stream;

/**
 * 批量打印：≤ 异步阈值（默认 50 张）同步渲染合并返回；超过阈值或 async=true 落 print_task 异步生成，
 * 前端轮询 /print/task/{id} 进度 → 完成后 /print/task/{id}/download 下载。临时文件 24h 定时清理。
 */
@Service
public class PrintBatchService {

    private static final Logger log = LoggerFactory.getLogger(PrintBatchService.class);
    private static final int MAX_BATCH = 500;
    private static final DateTimeFormatter DAY = DateTimeFormatter.ofPattern("yyyyMMdd");
    private static final DateTimeFormatter TS = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");

    @Autowired
    private JdbcTemplate jdbcTemplate;
    @Autowired
    private PrintRenderService renderService;
    @Autowired
    private PrintTemplateService templateService;
    @Autowired
    private PrintLogService logService;
    @Autowired
    @Qualifier("printTaskExecutor")
    private ThreadPoolTaskExecutor executor;

    @Value("${app.print.tmp-dir:./print-tmp}")
    private String tmpDir;
    @Value("${app.print.async-threshold:50}")
    private int asyncThreshold;

    private final ObjectMapper objectMapper = new ObjectMapper();

    /** 批量结果：同步返回 {async:false, pdf, count, fileName}；异步返回 {async:true, taskId, total} */
    public Map<String, Object> submit(BatchPrintRequest req, PrintContext ctx) {
        if (req == null || req.getTemplateCode() == null || req.getTemplateCode().isBlank()) {
            throw PrintException.badRequest("模板编码不能为空");
        }
        List<Long> ids = req.getBizIds();
        if (ids == null || ids.isEmpty()) {
            throw PrintException.badRequest("请选择要打印的单据");
        }
        List<Long> clean = new ArrayList<>();
        for (Long id : ids) {
            if (id != null && id > 0 && !clean.contains(id)) {
                clean.add(id);
            }
        }
        if (clean.isEmpty()) {
            throw PrintException.badRequest("请选择要打印的单据");
        }
        if (clean.size() > MAX_BATCH) {
            throw PrintException.badRequest("单次批量最多 " + MAX_BATCH + " 张，当前 " + clean.size() + " 张，请缩小筛选范围");
        }
        PrintTemplate template = templateService.getEnabledByCode(req.getTemplateCode().trim());
        // 提前校验 bizType 有对应 Provider，避免异步任务排队后才发现不支持
        renderService.provider(template.getBizType());
        int copies = req.getCopies() == null || req.getCopies() < 1 ? (template.getCopies() == null ? 1 : template.getCopies()) : Math.min(5, req.getCopies());
        Map<String, Object> result = new LinkedHashMap<>();
        if (clean.size() > asyncThreshold || Boolean.TRUE.equals(req.getAsync())) {
            long taskId = createTask(template.getTemplateCode(), clean, copies, ctx);
            final PrintContext taskCtx = ctx;
            executor.execute(() -> processTask(taskId, template.getTemplateCode(), clean, copies, taskCtx));
            result.put("async", true);
            result.put("taskId", taskId);
            result.put("total", clean.size());
            return result;
        }
        // 同步：逐张渲染 + 合并
        long batchId = System.currentTimeMillis();
        List<byte[]> pdfs = new ArrayList<>();
        int index = 0;
        for (Long id : clean) {
            index++;
            long t0 = System.currentTimeMillis();
            try {
                RenderResult r = renderService.render(template.getTemplateCode(), id, ctx);
                logService.record(template.getTemplateCode(), r.getBizType(), id, r.getBizNo(), "BATCH", copies, batchId,
                        ctx.getOperator(), ctx.getClientIp(), true, null, System.currentTimeMillis() - t0);
                pdfs.add(r.getPdf());
            } catch (PrintException e) {
                logService.record(template.getTemplateCode(), template.getBizType(), id, null, "BATCH", copies, batchId,
                        ctx.getOperator(), ctx.getClientIp(), false, e.getMessage(), System.currentTimeMillis() - t0);
                throw PrintException.badRequest("第 " + index + " 张（ID=" + id + "）打印失败：" + e.getMessage());
            }
        }
        byte[] merged = merge(pdfs);
        result.put("async", false);
        result.put("pdf", merged);
        result.put("count", clean.size());
        result.put("batchId", batchId);
        result.put("fileName", buildFileName(template.getBizType(), clean.size()));
        return result;
    }

    private long createTask(String templateCode, List<Long> ids, int copies, PrintContext ctx) {
        KeyHolder keyHolder = new GeneratedKeyHolder();
        String paramsJson;
        try {
            Map<String, Object> p = new LinkedHashMap<>();
            p.put("bizIds", ids);
            p.put("copies", copies);
            paramsJson = objectMapper.writeValueAsString(p);
        } catch (Exception e) {
            paramsJson = "{}";
        }
        final String json = paramsJson;
        jdbcTemplate.update(con -> {
            PreparedStatement ps = con.prepareStatement(
                    "INSERT INTO print_task (template_code, params_json, status, total, done, operator, create_time) VALUES (?,?,?,?,?,?,?)",
                    Statement.RETURN_GENERATED_KEYS);
            ps.setString(1, templateCode);
            ps.setString(2, json);
            ps.setInt(3, 0);
            ps.setInt(4, ids.size());
            ps.setInt(5, 0);
            ps.setString(6, ctx.getOperator());
            ps.setTimestamp(7, Timestamp.valueOf(LocalDateTime.now()));
            return ps;
        }, keyHolder);
        Number key = keyHolder.getKey();
        return key == null ? 0L : key.longValue();
    }

    /** 异步执行体：逐张渲染并更新进度；全部成功后合并落盘（print-tmp/yyyyMMdd/task-{id}.pdf） */
    public void processTask(long taskId, String templateCode, List<Long> ids, int copies, PrintContext ctx) {
        long start = System.currentTimeMillis();
        try {
            jdbcTemplate.update("UPDATE print_task SET status = 1 WHERE id = ?", taskId);
            List<byte[]> pdfs = new ArrayList<>(ids.size());
            int done = 0;
            for (Long id : ids) {
                long t0 = System.currentTimeMillis();
                try {
                    RenderResult r = renderService.render(templateCode, id, ctx);
                    logService.record(templateCode, r.getBizType(), id, r.getBizNo(), "BATCH", copies, taskId,
                            ctx.getOperator(), ctx.getClientIp(), true, null, System.currentTimeMillis() - t0);
                    pdfs.add(r.getPdf());
                } catch (PrintException e) {
                    logService.record(templateCode, null, id, null, "BATCH", copies, taskId,
                            ctx.getOperator(), ctx.getClientIp(), false, e.getMessage(), System.currentTimeMillis() - t0);
                    throw new IllegalStateException("第 " + (done + 1) + " 张（ID=" + id + "）打印失败：" + e.getMessage());
                }
                done++;
                jdbcTemplate.update("UPDATE print_task SET done = ? WHERE id = ?", done, taskId);
            }
            byte[] merged = merge(pdfs);
            Path dir = Paths.get(tmpDir, LocalDate.now().format(DAY));
            Files.createDirectories(dir);
            Path file = dir.resolve("task-" + taskId + ".pdf");
            Files.write(file, merged);
            jdbcTemplate.update("UPDATE print_task SET status = 2, done = ?, file_path = ?, finish_time = ? WHERE id = ?",
                    ids.size(), file.toString(), Timestamp.valueOf(LocalDateTime.now()), taskId);
            log.info("print task {} finished: {} docs, {} bytes, {}ms", taskId, ids.size(), merged.length, System.currentTimeMillis() - start);
        } catch (Exception e) {
            String msg = e.getMessage() == null ? e.getClass().getSimpleName() : e.getMessage();
            if (msg.length() > 500) {
                msg = msg.substring(0, 500);
            }
            log.warn("print task {} failed: {}", taskId, msg);
            jdbcTemplate.update("UPDATE print_task SET status = 3, error_msg = ?, finish_time = ? WHERE id = ?",
                    msg, Timestamp.valueOf(LocalDateTime.now()), taskId);
        }
    }

    public Map<String, Object> taskStatus(long taskId, String operator) {
        Map<String, Object> row = taskRow(taskId);
        if (row == null) {
            throw PrintException.notFound("打印任务不存在");
        }
        String owner = String.valueOf(row.get("operator"));
        if (!owner.equals(operator)) {
            throw PrintException.forbidden("无权查看他人的打印任务");
        }
        Map<String, Object> r = new LinkedHashMap<>();
        int status = ((Number) row.get("status")).intValue();
        r.put("id", taskId);
        r.put("templateCode", row.get("template_code"));
        r.put("status", status);
        r.put("statusText", new String[]{"排队中", "生成中", "已完成", "失败", "已下载"}[Math.min(4, Math.max(0, status))]);
        r.put("total", row.get("total"));
        r.put("done", row.get("done"));
        r.put("errorMsg", row.get("error_msg"));
        r.put("createTime", fmtTime(row.get("create_time")));
        r.put("finishTime", fmtTime(row.get("finish_time")));
        r.put("fileName", status == 2 || status == 4 ? buildFileName(String.valueOf(row.get("template_code")), ((Number) row.get("total")).intValue()) : null);
        return r;
    }

    /** 下载异步任务文件；返回 {bytes, fileName, taskId} */
    public Map<String, Object> taskFile(long taskId, String operator) {
        Map<String, Object> row = taskRow(taskId);
        if (row == null) {
            throw PrintException.notFound("打印任务不存在");
        }
        if (!String.valueOf(row.get("operator")).equals(operator)) {
            throw PrintException.forbidden("无权下载他人的打印任务");
        }
        int status = ((Number) row.get("status")).intValue();
        if (status == 0 || status == 1) {
            throw PrintException.badRequest("打印任务尚未完成，请稍候");
        }
        if (status == 3) {
            throw PrintException.badRequest("打印任务失败：" + (row.get("error_msg") == null ? "未知原因" : row.get("error_msg")));
        }
        String path = row.get("file_path") == null ? "" : String.valueOf(row.get("file_path"));
        if (path.isBlank()) {
            throw PrintException.badRequest("任务文件不存在");
        }
        try {
            byte[] bytes = Files.readAllBytes(Paths.get(path));
            if (status == 2) {
                jdbcTemplate.update("UPDATE print_task SET status = 4 WHERE id = ?", taskId);
                logService.record(String.valueOf(row.get("template_code")), "BATCH", null, "TASK-" + taskId, "DOWNLOAD",
                        ((Number) row.get("total")).intValue(), taskId, operator, null, true, null, 0);
            }
            Map<String, Object> r = new LinkedHashMap<>();
            r.put("bytes", bytes);
            r.put("fileName", buildFileName(String.valueOf(row.get("template_code")), ((Number) row.get("total")).intValue()));
            r.put("taskId", taskId);
            r.put("total", row.get("total"));
            r.put("templateCode", row.get("template_code"));
            return r;
        } catch (PrintException e) {
            throw e;
        } catch (Exception e) {
            throw PrintException.badRequest("任务文件已过期或不可读，请重新发起批量打印");
        }
    }

    /** 每天 03:30 清理 24 小时前的临时批量文件（任务记录保留，仅删文件） */
    @Scheduled(cron = "0 30 3 * * ?")
    public void cleanupExpiredFiles() {
        try {
            Path root = Paths.get(tmpDir);
            if (!Files.exists(root)) {
                return;
            }
            long threshold = System.currentTimeMillis() - 24L * 3600 * 1000;
            try (Stream<Path> walk = Files.walk(root)) {
                walk.sorted(Comparator.reverseOrder()).forEach(p -> {
                    try {
                        if (Files.isRegularFile(p) && Files.getLastModifiedTime(p).toMillis() < threshold) {
                            Files.deleteIfExists(p);
                            jdbcTemplate.update("UPDATE print_task SET file_path = NULL WHERE file_path = ?", p.toString());
                        } else if (Files.isDirectory(p) && !p.equals(root) && isDirEmpty(p)) {
                            Files.deleteIfExists(p);
                        }
                    } catch (Exception ignore) {
                        // 单个文件清理失败不阻断整体
                    }
                });
            }
        } catch (Exception e) {
            log.warn("清理打印临时文件失败: {}", e.getMessage());
        }
    }

    private boolean isDirEmpty(Path dir) {
        try (Stream<Path> s = Files.list(dir)) {
            return s.findAny().isEmpty();
        } catch (Exception e) {
            return false;
        }
    }

    private Map<String, Object> taskRow(long taskId) {
        List<Map<String, Object>> rows = jdbcTemplate.queryForList("SELECT * FROM print_task WHERE id = ?", taskId);
        return rows.isEmpty() ? null : rows.get(0);
    }

    private static String fmtTime(Object ts) {
        if (ts instanceof Timestamp t) {
            return t.toLocalDateTime().format(TS);
        }
        return ts == null ? null : String.valueOf(ts);
    }

    public byte[] merge(List<byte[]> pdfs) {
        if (pdfs.size() == 1) {
            return pdfs.get(0);
        }
        try {
            PDFMergerUtility merger = new PDFMergerUtility();
            ByteArrayOutputStream out = new ByteArrayOutputStream();
            merger.setDestinationStream(out);
            for (byte[] pdf : pdfs) {
                merger.addSource(new ByteArrayInputStream(pdf));
            }
            merger.mergeDocuments(MemoryUsageSetting.setupMainMemoryOnly());
            return out.toByteArray();
        } catch (Exception e) {
            throw PrintException.server("合并 PDF 失败：" + e.getMessage());
        }
    }

    /** 下载文件名：业务类型中文 + 张数 + 时间（服务端拼接，不含用户输入路径字符） */
    public static String buildFileName(String bizOrTemplate, int count) {
        String code = bizOrTemplate == null ? "PRINT" : bizOrTemplate;
        String label;
        switch (code) {
            case "FEE_BILL": case "FEE_BILL_A5": label = "物业费账单"; break;
            case "PAYMENT": case "PAYMENT_RECEIPT_A5": label = "物业费收据"; break;
            case "REPAIR": case "REPAIR_DISPATCH_A4": label = "报修派工单"; break;
            case "TICKET": case "TICKET_HANDLE_A4": label = "服务工单"; break;
            case "ARREARS": case "ARREARS_NOTICE_A4": label = "欠费催缴单"; break;
            case "NOTICE": case "NOTICE_POSTER_A4": label = "公告张贴页"; break;
            default: label = code;
        }
        return label + "_批量" + count + "张_" + LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyyMMdd-HHmmss")) + ".pdf";
    }
}
