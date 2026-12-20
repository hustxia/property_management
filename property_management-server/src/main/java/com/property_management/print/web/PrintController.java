package com.property_management.print.web;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.property_management.common.auth.PermissionChecker;
import com.property_management.common.context.UserContext;
import com.property_management.common.result.Result;
import com.property_management.print.model.BatchPrintRequest;
import com.property_management.print.model.PrintContext;
import com.property_management.print.model.PrintTemplate;
import com.property_management.print.model.RenderResult;
import com.property_management.print.service.PrintBatchService;
import com.property_management.print.service.PrintListService;
import com.property_management.print.service.PrintLogService;
import com.property_management.print.service.PrintRenderService;
import com.property_management.print.service.PrintSettingService;
import com.property_management.print.service.PrintTemplateService;
import com.property_management.print.support.PrintException;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.util.Map;
import java.util.UUID;

/**
 * 打印中心接口（全站统一前缀 /print，经网关 /api/demo/print 或直连 /print）。
 *
 * <p>流式接口（render / batch / task download / template preview）成功返回 PDF 或 HTML 字节，
 * 失败由 {@link PrintExceptionHandler} 统一返回标准 Result JSON；非流式接口返回 Result。
 */
@Tag(name = "打印中心", description = "单据渲染/预览、批量打印、通用列表打印、模板管理、打印日志、打印参数")
@RestController
@RequestMapping("/print")
public class PrintController {

    private static final String ACT_PRINT = "PRINT";
    private static final String ACT_REPRINT = "REPRINT";
    private static final String PERM_REPRINT = "print:reprint";

    @Autowired
    private PrintRenderService renderService;
    @Autowired
    private PrintTemplateService templateService;
    @Autowired
    private PrintSettingService settingService;
    @Autowired
    private PrintLogService logService;
    @Autowired
    private PrintBatchService batchService;
    @Autowired
    private PrintListService listService;
    @Autowired
    private PermissionChecker permissionChecker;

    private final ObjectMapper objectMapper = new ObjectMapper();

    // ================================================================== 1. 单张渲染

    @Operation(summary = "渲染单张单据（PDF/HTML），自动写打印日志；收据重复打印判为补打")
    @GetMapping("/render/{templateCode}")
    public ResponseEntity<byte[]> render(@PathVariable String templateCode,
                                         @RequestParam(required = false) Long bizId,
                                         @RequestParam(required = false, defaultValue = "1") String inline,
                                         @RequestParam(required = false, defaultValue = "pdf") String format,
                                         @RequestParam(required = false) Integer copies,
                                         HttpServletRequest request) {
        if (bizId == null || bizId <= 0) {
            throw PrintException.badRequest("缺少业务单据 ID（bizId）");
        }
        String operator = operator();
        String ip = clientIp(request);
        PrintContext ctx = PrintContext.of(operator, ip);
        long t0 = System.currentTimeMillis();
        RenderResult r;
        try {
            r = renderService.render(templateCode, bizId, ctx);
        } catch (PrintException e) {
            logService.record(templateCode, null, bizId, null, ACT_PRINT, 1, null, operator, ip, false, e.getMessage(),
                    System.currentTimeMillis() - t0);
            throw e;
        }
        int copiesVal = copies == null || copies < 1 ? (r.getTemplate().getCopies() == null ? 1 : r.getTemplate().getCopies()) : Math.min(5, copies);
        if (r.isReprint() && !permissionChecker.has(operator, PERM_REPRINT)) {
            String msg = "该收据已打印过，补打需要「打印补打」权限（" + PERM_REPRINT + "）";
            logService.record(templateCode, r.getBizType(), bizId, r.getBizNo(), ACT_REPRINT, copiesVal, null, operator, ip, false, msg,
                    System.currentTimeMillis() - t0);
            throw PrintException.forbidden(msg);
        }
        logService.record(templateCode, r.getBizType(), bizId, r.getBizNo(), r.getAction(), copiesVal, null, operator, ip, true, null,
                System.currentTimeMillis() - t0);

        String traceId = traceId();
        if ("html".equalsIgnoreCase(format)) {
            byte[] html = (r.getHtml() == null ? "" : r.getHtml()).getBytes(StandardCharsets.UTF_8);
            return ResponseEntity.ok()
                    .contentType(new MediaType("text", "html", StandardCharsets.UTF_8))
                    .header(HttpHeaders.CONTENT_DISPOSITION, disposition("inline", safeName(r.getTitle() + "_" + r.getBizNo(), "html")))
                    .header("X-Print-Trace-Id", traceId)
                    .header("X-Print-Action", r.getAction())
                    .body(html);
        }
        return pdfResponse(r.getPdf(), safeName(r.getTitle() + "_" + r.getBizNo(), "pdf"),
                !"0".equals(inline) && !"false".equalsIgnoreCase(inline), traceId)
                .header("X-Print-Action", r.getAction())
                .header("X-Print-Action-Label", r.isReprint() ? "REPRINT" : "PRINT")
                .body(r.getPdf());
    }

    // ================================================================== 2. 批量打印

    @Operation(summary = "批量打印：≤50 张同步返回合并 PDF；>50 张或 async=true 返回 taskId 走异步")
    @PostMapping("/batch")
    public ResponseEntity<byte[]> batch(@RequestBody BatchPrintRequest req, HttpServletRequest request) {
        PrintContext ctx = PrintContext.of(operator(), clientIp(request));
        Map<String, Object> r = batchService.submit(req, ctx);
        if (Boolean.TRUE.equals(r.get("async"))) {
            try {
                byte[] json = objectMapper.writeValueAsBytes(Result.ok(r));
                return ResponseEntity.ok().contentType(MediaType.APPLICATION_JSON).body(json);
            } catch (Exception e) {
                throw PrintException.server("序列化批量任务失败");
            }
        }
        byte[] pdf = (byte[]) r.get("pdf");
        String fileName = (String) r.get("fileName");
        return pdfResponse(pdf, fileName, false, traceId())
                .header("X-Print-Count", String.valueOf(r.get("count")))
                .header("X-Print-Batch-Id", String.valueOf(r.get("batchId")))
                .body(pdf);
    }

    @Operation(summary = "批量打印按条件筛选：返回命中总数与按输出顺序排列的业务 ID（最多 limit 条）")
    @GetMapping("/batch/filter")
    public Result<Map<String, Object>> batchFilter(@RequestParam String templateCode,
                                                   @RequestParam(required = false) Integer limit,
                                                   @RequestParam Map<String, String> params) {
        PrintTemplate t = templateService.getEnabledByCode(templateCode);
        Map<String, Object> r = listService.findIds(t.getBizType(), params, limit == null ? PrintListService.DEFAULT_LIMIT : limit);
        r.put("templateCode", t.getTemplateCode());
        r.put("title", t.getTemplateName());
        return Result.ok(r);
    }

    @Operation(summary = "查询异步批量任务进度")
    @GetMapping("/task/{id}")
    public Result<Map<String, Object>> taskStatus(@PathVariable long id) {
        return Result.ok(batchService.taskStatus(id, operator()));
    }

    @Operation(summary = "下载异步批量任务 PDF")
    @GetMapping("/task/{id}/download")
    public ResponseEntity<byte[]> taskDownload(@PathVariable long id) {
        Map<String, Object> r = batchService.taskFile(id, operator());
        byte[] pdf = (byte[]) r.get("bytes");
        return pdfResponse(pdf, String.valueOf(r.get("fileName")), false, traceId())
                .header("X-Print-Count", String.valueOf(r.get("total")))
                .body(pdf);
    }

    // ================================================================== 3. 通用列表打印

    @Operation(summary = "通用列表打印数据：colums/rows/total/truncated（最多 500 行）")
    @GetMapping("/list/{bizType}")
    public Result<Map<String, Object>> list(@PathVariable String bizType,
                                            @RequestParam(required = false, defaultValue = "500") Integer pageSize,
                                            @RequestParam Map<String, String> params) {
        return Result.ok(listService.page(bizType, params, operator(), pageSize == null ? PrintListService.DEFAULT_LIMIT : pageSize));
    }

    // ================================================================== 4. 模板管理

    @Operation(summary = "模板分页查询")
    @GetMapping("/template/page")
    public Result<Map<String, Object>> templatePage(@RequestParam(required = false) String templateCode,
                                                    @RequestParam(required = false) String templateName,
                                                    @RequestParam(required = false) String bizType,
                                                    @RequestParam(required = false) Integer status,
                                                    @RequestParam(required = false, defaultValue = "1") int pageNum,
                                                    @RequestParam(required = false, defaultValue = "10") int pageSize) {
        return Result.ok(templateService.page(templateCode, templateName, bizType, status, pageNum, pageSize));
    }

    @Operation(summary = "模板详情（含 HTML/CSS 源码）")
    @GetMapping("/template/{id}")
    public Result<PrintTemplate> templateDetail(@PathVariable long id) {
        return Result.ok(templateService.getById(id));
    }

    @Operation(summary = "新增模板（HTML 白名单校验，保存即 version=1）")
    @PostMapping("/template")
    public Result<Map<String, Object>> templateCreate(@RequestBody PrintTemplate t) {
        long id = templateService.create(t);
        return Result.ok(Map.of("id", id));
    }

    @Operation(summary = "修改模板（保存即 version+1）")
    @PutMapping("/template/{id}")
    public Result<Void> templateUpdate(@PathVariable long id, @RequestBody PrintTemplate t) {
        templateService.update(id, t);
        return Result.ok();
    }

    @Operation(summary = "删除模板（逻辑删除；默认模板不可删）")
    @DeleteMapping("/template/{id}")
    public Result<Void> templateDelete(@PathVariable long id) {
        templateService.delete(id);
        return Result.ok();
    }

    @Operation(summary = "模板在线预览：取该业务最近一条记录渲染 PDF（不写打印日志）")
    @PostMapping("/template/{id}/preview")
    public ResponseEntity<byte[]> templatePreview(@PathVariable long id, HttpServletRequest request) {
        PrintTemplate t = templateService.getById(id);
        PrintContext ctx = PrintContext.of(operator(), clientIp(request));
        RenderResult r = renderService.preview(t, ctx);
        return pdfResponse(r.getPdf(), safeName(t.getTemplateCode() + "_预览", "pdf"), true, traceId()).body(r.getPdf());
    }

    // ================================================================== 5. 日志与参数

    @Operation(summary = "打印日志分页（按单号/模板/动作/操作人/时间筛选）")
    @GetMapping("/log/page")
    public Result<Map<String, Object>> logPage(@RequestParam(required = false) String bizNo,
                                               @RequestParam(required = false) String templateCode,
                                               @RequestParam(required = false) String action,
                                               @RequestParam(required = false) String operator,
                                               @RequestParam(required = false) String bizType,
                                               @RequestParam(required = false) String startTime,
                                               @RequestParam(required = false) String endTime,
                                               @RequestParam(required = false, defaultValue = "1") int pageNum,
                                               @RequestParam(required = false, defaultValue = "10") int pageSize) {
        return Result.ok(logService.page(bizNo, templateCode, action, operator, bizType, startTime, endTime, pageNum, pageSize));
    }

    @Operation(summary = "打印参数列表")
    @GetMapping("/setting/list")
    public Result<Object> settingList() {
        return Result.ok(settingService.listRows());
    }

    @Operation(summary = "保存打印参数（org.name/org.logo/org.phone/org.address/footer.note/watermark.enabled/mask.enabled/qr.verify-base）")
    @PutMapping("/setting")
    public Result<Void> settingSave(@RequestBody Map<String, String> values) {
        settingService.save(values);
        return Result.ok();
    }

    // ================================================================== 工具方法

    private static String operator() {
        String u = UserContext.getUsername();
        return u == null || u.isBlank() ? "system" : u;
    }

    private static String clientIp(HttpServletRequest request) {
        String forwarded = request.getHeader("X-Forwarded-For");
        if (forwarded != null && !forwarded.isBlank()) {
            String first = forwarded.split(",")[0].trim();
            if (!first.isEmpty()) {
                return first;
            }
        }
        String realIp = request.getHeader("X-Real-IP");
        if (realIp != null && !realIp.isBlank()) {
            return realIp.trim();
        }
        return request.getRemoteAddr();
    }

    private static String traceId() {
        return UUID.randomUUID().toString().replace("-", "");
    }

    /** 文件名安全化：去掉路径分隔与控制字符，限制长度 */
    private static String safeName(String raw, String ext) {
        String name = raw == null ? "print" : raw;
        name = name.replaceAll("[\\\\/:*?\"<>|\\r\\n\\t]", "_").trim();
        if (name.length() > 80) {
            name = name.substring(0, 80);
        }
        if (name.isEmpty()) {
            name = "print";
        }
        return name + "." + ext;
    }

    private static String disposition(String type, String fileName) {
        String encoded = URLEncoder.encode(fileName, StandardCharsets.UTF_8).replace("+", "%20");
        return type + "; filename*=UTF-8''" + encoded;
    }

    /** PDF 响应构造（inline 预览 / attachment 下载） */
    private static ResponseEntity.BodyBuilder pdfResponse(byte[] pdf, String fileName, boolean inline, String traceId) {
        return ResponseEntity.ok()
                .contentType(MediaType.APPLICATION_PDF)
                .header(HttpHeaders.CONTENT_DISPOSITION, disposition(inline ? "inline" : "attachment", fileName))
                .header(HttpHeaders.ACCEPT_RANGES, "none")
                .header(HttpHeaders.CACHE_CONTROL, "no-store")
                .header("X-Print-Trace-Id", traceId);
    }
}
