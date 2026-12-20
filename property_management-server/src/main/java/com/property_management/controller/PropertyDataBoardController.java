package com.property_management.controller;

import com.property_management.common.exception.BusinessException;
import com.property_management.common.result.Result;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.apache.poi.ss.usermodel.Row;
import org.apache.poi.ss.usermodel.Sheet;
import org.apache.poi.ss.usermodel.Workbook;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.RowCallbackHandler;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.time.LocalDateTime;
import java.time.YearMonth;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * 数据看板与报表：收费收缴趋势、欠费账龄、工单时效。
 *
 * <p>纯只读聚合，口径与列表页一致（deleted = 0）；欠费默认排除已结清（dun_status = 2）。
 * 三个指标都提供明细钻取（/xxx/detail）与 Excel 导出（/export）。
 */
@Tag(name = "数据看板与报表", description = "收费收缴趋势、欠费账龄、工单时效及其钻取与导出")
@RestController
@RequestMapping("/property_data_board")
public class PropertyDataBoardController {

    /** 账单 / 收款表按房屋挂到项目上的关联片段（别名固定为 b = property_fee_bill） */
    private static final String BILL_HOUSE_JOIN = "JOIN property_house h ON h.id=b.house_id "
            + "JOIN property_unit u ON u.id=h.unit_id "
            + "JOIN property_building bd ON bd.id=u.building_id ";
    /** 欠费表按房屋挂到项目上的关联片段（别名固定为 a = property_arrears） */
    private static final String ARREARS_HOUSE_JOIN = "JOIN property_house h ON h.id=a.house_id "
            + "JOIN property_unit u ON u.id=h.unit_id "
            + "JOIN property_building bd ON bd.id=u.building_id ";
    /** 报修表按房屋挂到项目上的关联片段（别名固定为 r = property_repair） */
    private static final String REPAIR_HOUSE_JOIN = "JOIN property_house h ON h.id=r.house_id "
            + "JOIN property_unit u ON u.id=h.unit_id "
            + "JOIN property_building bd ON bd.id=u.building_id ";
    private static final String HOUSE_LABEL = "CONCAT(COALESCE(p.project_name,''),'-',COALESCE(bd.building_no,''),'-',"
            + "COALESCE(u.unit_no,''),'-',COALESCE(h.house_no,''))";
    /** 房屋 -> 项目整条链路，用于拼 houseLabel */
    private static final String HOUSE_LABEL_JOIN = "LEFT JOIN property_project p ON p.id=bd.project_id ";

    private static final Map<Integer, String> HANDLE_STATUS = new LinkedHashMap<>();
    private static final Map<Integer, String> BILL_STATUS = new LinkedHashMap<>();
    private static final Map<Integer, String> URGENCY = new LinkedHashMap<>();
    private static final Map<Integer, String> DUN_STATUS = new LinkedHashMap<>();

    static {
        HANDLE_STATUS.put(0, "待受理");
        HANDLE_STATUS.put(1, "处理中");
        HANDLE_STATUS.put(2, "待复核");
        HANDLE_STATUS.put(3, "已完成");
        BILL_STATUS.put(0, "未缴费");
        BILL_STATUS.put(1, "已缴费");
        BILL_STATUS.put(2, "部分缴费");
        BILL_STATUS.put(3, "已逾期");
        URGENCY.put(0, "一般");
        URGENCY.put(1, "较急");
        URGENCY.put(2, "紧急");
        DUN_STATUS.put(0, "未催缴");
        DUN_STATUS.put(1, "已催缴");
        DUN_STATUS.put(2, "已结清");
    }

    private final JdbcTemplate jdbcTemplate;

    public PropertyDataBoardController(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    @Operation(summary = "数据看板总览：收费趋势 + 欠费账龄 + 工单时效")
    @GetMapping("/overview")
    public Result<Map<String, Object>> overview(@RequestParam(value = "months", required = false) Integer months,
                                                @RequestParam(value = "projectId", required = false) Long projectId) {
        List<Map<String, Object>> trend = buildFeeTrend(months, projectId);

        BigDecimal receivable = BigDecimal.ZERO;
        BigDecimal received = BigDecimal.ZERO;
        for (Map<String, Object> row : trend) {
            receivable = receivable.add(new BigDecimal(String.valueOf(row.get("receivable"))));
            received = received.add(new BigDecimal(String.valueOf(row.get("received"))));
        }

        Map<String, Object> fee = new LinkedHashMap<>();
        fee.put("receivable", money(receivable));
        fee.put("received", money(received));
        fee.put("rate", rate(received, receivable));
        fee.put("gap", money(receivable.subtract(received)));

        List<Map<String, Object>> aging = buildArrearsAging(projectId);
        Map<String, Object> arrears = new LinkedHashMap<>();
        BigDecimal arrearsTotal = BigDecimal.ZERO;
        long arrearsRecords = 0;
        long arrearsHouses = 0;
        long worstBucketCount = 0L;
        for (Map<String, Object> bucket : aging) {
            arrearsTotal = arrearsTotal.add(new BigDecimal(String.valueOf(bucket.get("amount"))));
            arrearsRecords += ((Number) bucket.get("count")).longValue();
            arrearsHouses += ((Number) bucket.get("houses")).longValue();
            if ("90+".equals(bucket.get("key"))) {
                worstBucketCount = ((Number) bucket.get("count")).longValue();
            }
        }
        arrears.put("total", money(arrearsTotal));
        arrears.put("records", arrearsRecords);
        arrears.put("houses", arrearsHouses);
        arrears.put("worstBucketCount", worstBucketCount);
        arrears.put("buckets", aging);

        Map<String, Object> repair = buildRepairTimeliness(months);
        Map<String, Object> ticket = buildTicketTimeliness();

        Map<String, Object> data = new LinkedHashMap<>();
        data.put("now", LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss")));
        data.put("months", clampMonths(months));
        data.put("projectId", projectId);
        data.put("fee", fee);
        data.put("arrears", arrears);
        data.put("repair", repair);
        data.put("ticket", ticket);
        data.put("trend", trend);
        return Result.ok(data);
    }

    @Operation(summary = "按项目下拉（看板筛选器用）")
    @GetMapping("/projects")
    public Result<List<Map<String, Object>>> projects() {
        return Result.ok(jdbcTemplate.queryForList(
                "SELECT id, project_name AS label FROM property_project WHERE deleted=0 ORDER BY id"));
    }

    @Operation(summary = "收费趋势钻取：某账期账单明细")
    @GetMapping("/fee-trend/detail")
    public Result<List<Map<String, Object>>> feeTrendDetail(@RequestParam("month") String month,
                                                            @RequestParam(value = "projectId", required = false) Long projectId) {
        return Result.ok(queryFeeDetail(month, projectId, 500));
    }

    @Operation(summary = "欠费账龄钻取：某账龄区间的欠费清单")
    @GetMapping("/arrears-aging/detail")
    public Result<List<Map<String, Object>>> arrearsAgingDetail(@RequestParam("bucket") String bucket,
                                                                @RequestParam(value = "projectId", required = false) Long projectId,
                                                                @RequestParam(value = "limit", required = false) Integer limit) {
        return Result.ok(queryArrearsDetail(bucket, projectId, safeLimit(limit)));
    }

    @Operation(summary = "报修时效钻取：按处理状态列出报修单与处理耗时")
    @GetMapping("/repair-timeliness/detail")
    public Result<List<Map<String, Object>>> repairTimelinessDetail(@RequestParam(value = "status", required = false) Integer status,
                                                                    @RequestParam(value = "limit", required = false) Integer limit) {
        return Result.ok(queryRepairDetail(status, safeLimit(limit)));
    }

    @Operation(summary = "工单时效钻取：待办 / 超期 / 已完成的服务工单")
    @GetMapping("/ticket-timeliness/detail")
    public Result<List<Map<String, Object>>> ticketTimelinessDetail(@RequestParam(value = "scope", required = false) String scope,
                                                                    @RequestParam(value = "limit", required = false) Integer limit) {
        return Result.ok(queryTicketDetail(scope, safeLimit(limit)));
    }

    @Operation(summary = "看板数据导出 Excel")
    @PostMapping("/export")
    public ResponseEntity<byte[]> export(@RequestBody(required = false) Map<String, Object> body) throws IOException {
        String type = body == null ? "trend" : String.valueOf(body.getOrDefault("type", "trend"));
        Integer months = intValue(body, "months");
        Long projectId = longValue(body, "projectId");

        String sheetName;
        List<String> headers = new ArrayList<>();
        List<List<Object>> rows = new ArrayList<>();

        switch (type) {
            case "feeDetail" -> {
                sheetName = "账单明细";
                headers.addAll(List.of("账单号", "账期", "房屋", "应收金额", "实收金额", "账单状态"));
                for (Map<String, Object> r : queryFeeDetail(String.valueOf(body.get("month")), projectId, 5000)) {
                    rows.add(List.of(text(r.get("billNo")), text(r.get("billPeriod")), text(r.get("houseLabel")),
                            text(r.get("amountDue")), text(r.get("amountPaid")), text(r.get("billStatusText"))));
                }
            }
            case "aging" -> {
                sheetName = "欠费账龄汇总";
                headers.addAll(List.of("账龄区间", "笔数", "户数", "欠费金额", "金额占比(%)"));
                for (Map<String, Object> r : buildArrearsAging(projectId)) {
                    rows.add(List.of(text(r.get("label")), text(r.get("count")), text(r.get("houses")),
                            text(r.get("amount")), text(r.get("pct"))));
                }
            }
            case "agingDetail" -> {
                sheetName = "欠费明细";
                headers.addAll(List.of("房屋", "欠费金额", "逾期天数", "催缴状态", "催缴次数", "更新时间"));
                for (Map<String, Object> r : queryArrearsDetail(String.valueOf(body.get("bucket")), projectId, 5000)) {
                    rows.add(List.of(text(r.get("houseLabel")), text(r.get("arrearsAmount")), text(r.get("overdueDays")),
                            text(r.get("dunStatusText")), text(r.get("dunCount")), text(r.get("updateTime"))));
                }
            }
            case "repairDetail" -> {
                sheetName = "报修时效明细";
                headers.addAll(List.of("报修单号", "房屋", "报修类型", "紧急程度", "处理状态", "创建时间", "完成时间", "处理耗时(小时)"));
                Integer status = intValue(body, "status");
                for (Map<String, Object> r : queryRepairDetail(status, 5000)) {
                    rows.add(List.of(text(r.get("repairNo")), text(r.get("houseLabel")), text(r.get("repairType")),
                            text(r.get("urgencyText")), text(r.get("handleStatusText")), text(r.get("createTime")),
                            text(r.get("updateTime")), text(r.get("hours"))));
                }
            }
            case "ticketDetail" -> {
                sheetName = "服务工单明细";
                headers.addAll(List.of("工单号", "类型", "内容", "处理状态", "时限", "创建时间", "更新时间"));
                for (Map<String, Object> r : queryTicketDetail(String.valueOf(body.getOrDefault("scope", "pending")), 5000)) {
                    rows.add(List.of(text(r.get("ticketNo")), text(r.get("type")), text(r.get("content")),
                            text(r.get("handleStatusText")), text(r.get("deadline")), text(r.get("createTime")),
                            text(r.get("updateTime"))));
                }
            }
            default -> {
                sheetName = "收费趋势";
                headers.addAll(List.of("月份", "应收金额", "实收金额", "收缴率(%)"));
                for (Map<String, Object> r : buildFeeTrend(months, projectId)) {
                    rows.add(List.of(text(r.get("month")), text(r.get("receivable")), text(r.get("received")), text(r.get("rate"))));
                }
            }
        }

        try (Workbook wb = new XSSFWorkbook(); ByteArrayOutputStream bos = new ByteArrayOutputStream()) {
            Sheet sheet = wb.createSheet(sheetName);
            Row header = sheet.createRow(0);
            for (int i = 0; i < headers.size(); i++) {
                header.createCell(i).setCellValue(headers.get(i));
                sheet.setColumnWidth(i, 18 * 256);
            }
            int rowIndex = 1;
            for (List<Object> cells : rows) {
                Row row = sheet.createRow(rowIndex++);
                for (int i = 0; i < cells.size(); i++) {
                    row.createCell(i).setCellValue(text(cells.get(i)));
                }
            }
            wb.write(bos);
            String fileName = URLEncoder.encode(sheetName + ".xlsx", StandardCharsets.UTF_8).replace("+", "%20");
            return ResponseEntity.ok()
                    .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename*=UTF-8''" + fileName)
                    .contentType(MediaType.APPLICATION_OCTET_STREAM)
                    .body(bos.toByteArray());
        }
    }

    /* ==================== 收费趋势 ==================== */

    private List<Map<String, Object>> buildFeeTrend(Integer months, Long projectId) {
        int span = clampMonths(months);
        YearMonth end = YearMonth.now();
        YearMonth start = end.minusMonths(span - 1L);

        Map<String, BigDecimal> dueByPeriod = new LinkedHashMap<>();
        StringBuilder dueSql = new StringBuilder("SELECT b.bill_period p, COALESCE(SUM(b.amount_due),0) v FROM property_fee_bill b ");
        if (projectId != null) {
            dueSql.append(BILL_HOUSE_JOIN);
        }
        dueSql.append("WHERE b.deleted=0");
        if (projectId != null) {
            dueSql.append(" AND bd.project_id=?");
        }
        dueSql.append(" GROUP BY b.bill_period");
        RowCallbackHandler dueHandler = rs -> dueByPeriod.put(rs.getString("p"), rs.getBigDecimal("v"));
        if (projectId == null) {
            jdbcTemplate.query(dueSql.toString(), dueHandler);
        } else {
            jdbcTemplate.query(dueSql.toString(), dueHandler, projectId);
        }

        Map<String, BigDecimal> receivedByMonth = new LinkedHashMap<>();
        StringBuilder paySql = new StringBuilder("SELECT DATE_FORMAT(pm.pay_time,'%Y-%m') m, COALESCE(SUM(pm.amount),0) v FROM property_payment pm ");
        if (projectId != null) {
            paySql.append("JOIN property_fee_bill b ON b.id=pm.bill_id ").append(BILL_HOUSE_JOIN);
        }
        paySql.append("WHERE pm.deleted=0 AND pm.pay_time>=? AND pm.pay_time<?");
        if (projectId != null) {
            paySql.append(" AND bd.project_id=?");
        }
        paySql.append(" GROUP BY m");
        RowCallbackHandler payHandler = rs -> receivedByMonth.put(rs.getString("m"), rs.getBigDecimal("v"));
        Object[] payArgs = projectId == null
                ? new Object[]{start.atDay(1).toString(), end.plusMonths(1).atDay(1).toString()}
                : new Object[]{start.atDay(1).toString(), end.plusMonths(1).atDay(1).toString(), projectId};
        jdbcTemplate.query(paySql.toString(), payHandler, payArgs);

        List<Map<String, Object>> trend = new ArrayList<>();
        for (YearMonth ym = start; !ym.isAfter(end); ym = ym.plusMonths(1)) {
            String period = ym.getYear() + "年" + String.format("%02d", ym.getMonthValue()) + "月";
            String key = ym.toString();
            BigDecimal due = dueByPeriod.getOrDefault(period, BigDecimal.ZERO);
            BigDecimal recv = receivedByMonth.getOrDefault(key, BigDecimal.ZERO);
            Map<String, Object> row = new LinkedHashMap<>();
            row.put("month", key);
            row.put("label", ym.getMonthValue() + "月");
            row.put("receivable", money(due));
            row.put("received", money(recv));
            row.put("rate", rate(recv, due));
            trend.add(row);
        }
        return trend;
    }

    private List<Map<String, Object>> queryFeeDetail(String month, Long projectId, int limit) {
        if (month == null || !month.matches("\\d{4}-\\d{2}")) {
            throw new BusinessException(400, "账期格式应为 yyyy-MM");
        }
        YearMonth ym = YearMonth.parse(month);
        String period = ym.getYear() + "年" + String.format("%02d", ym.getMonthValue()) + "月";
        StringBuilder sql = new StringBuilder("SELECT b.id, b.bill_no, b.bill_period, b.amount_due, b.bill_status, ")
                .append(HOUSE_LABEL).append(" AS house_label, ")
                .append("(SELECT COALESCE(SUM(pm.amount),0) FROM property_payment pm WHERE pm.deleted=0 AND pm.bill_id=b.id) AS paid ")
                .append("FROM property_fee_bill b LEFT JOIN property_house h ON h.id=b.house_id ")
                .append("LEFT JOIN property_unit u ON u.id=h.unit_id ")
                .append("LEFT JOIN property_building bd ON bd.id=u.building_id ")
                .append(HOUSE_LABEL_JOIN)
                .append("WHERE b.deleted=0 AND b.bill_period=?");
        List<Object> args = new ArrayList<>();
        args.add(period);
        if (projectId != null) {
            sql.append(" AND bd.project_id=?");
            args.add(projectId);
        }
        sql.append(" ORDER BY b.id DESC LIMIT ").append(limit);
        return jdbcTemplate.query(sql.toString(), (rs, i) -> {
            Map<String, Object> row = new LinkedHashMap<>();
            row.put("id", rs.getLong("id"));
            row.put("billNo", rs.getString("bill_no"));
            row.put("billPeriod", rs.getString("bill_period"));
            row.put("houseLabel", rs.getString("house_label"));
            row.put("amountDue", rs.getBigDecimal("amount_due"));
            row.put("amountPaid", rs.getBigDecimal("paid"));
            Integer status = (Integer) rs.getObject("bill_status");
            row.put("billStatus", status);
            row.put("billStatusText", BILL_STATUS.getOrDefault(status, "其他"));
            return row;
        }, args.toArray());
    }

    /* ==================== 欠费账龄 ==================== */

    private List<Map<String, Object>> buildArrearsAging(Long projectId) {
        String bucketExpr = "CASE WHEN a.overdue_days IS NULL THEN '未逾期' WHEN a.overdue_days<=30 THEN '1-30' "
                + "WHEN a.overdue_days<=60 THEN '31-60' WHEN a.overdue_days<=90 THEN '61-90' ELSE '90+' END";
        StringBuilder sql = new StringBuilder("SELECT ").append(bucketExpr)
                .append(" b, COUNT(*) cnt, COALESCE(SUM(a.arrears_amount),0) amt, COUNT(DISTINCT a.house_id) houses ")
                .append("FROM property_arrears a ");
        if (projectId != null) {
            sql.append(ARREARS_HOUSE_JOIN);
        }
        sql.append("WHERE a.deleted=0 AND (a.dun_status IS NULL OR a.dun_status<>2)");
        if (projectId != null) {
            sql.append(" AND bd.project_id=?");
        }
        sql.append(" GROUP BY b");
        RowMapper<Map<String, Object>> mapper = (rs, i) -> {
            Map<String, Object> row = new LinkedHashMap<>();
            row.put("key", rs.getString("b"));
            row.put("count", rs.getLong("cnt"));
            row.put("amount", rs.getBigDecimal("amt"));
            row.put("houses", rs.getLong("houses"));
            return row;
        };
        List<Map<String, Object>> raw = projectId == null
                ? jdbcTemplate.query(sql.toString(), mapper)
                : jdbcTemplate.query(sql.toString(), mapper, projectId);

        Map<String, Map<String, Object>> byKey = new LinkedHashMap<>();
        for (Map<String, Object> row : raw) {
            byKey.put(String.valueOf(row.get("key")), row);
        }
        String[][] order = {{"1-30", "1-30 天"}, {"31-60", "31-60 天"}, {"61-90", "61-90 天"}, {"90+", "90 天以上"}, {"未逾期", "未逾期"}};
        BigDecimal total = BigDecimal.ZERO;
        for (String[] item : order) {
            Map<String, Object> hit = byKey.get(item[0]);
            if (hit != null) {
                total = total.add((BigDecimal) hit.get("amount"));
            }
        }
        List<Map<String, Object>> buckets = new ArrayList<>();
        for (String[] item : order) {
            Map<String, Object> hit = byKey.get(item[0]);
            Map<String, Object> row = new LinkedHashMap<>();
            BigDecimal amount = hit == null ? BigDecimal.ZERO : (BigDecimal) hit.get("amount");
            row.put("key", item[0]);
            row.put("label", item[1]);
            row.put("count", hit == null ? 0L : hit.get("count"));
            row.put("houses", hit == null ? 0L : hit.get("houses"));
            row.put("amount", money(amount));
            row.put("pct", rate(amount, total));
            buckets.add(row);
        }
        return buckets;
    }

    private List<Map<String, Object>> queryArrearsDetail(String bucket, Long projectId, int limit) {
        String condition = arrearsBucketCondition(bucket);
        if (condition == null) {
            throw new BusinessException(400, "不支持的账龄区间：" + bucket);
        }
        StringBuilder sql = new StringBuilder("SELECT a.id, a.arrears_amount, a.overdue_days, a.dun_status, a.dun_count, a.update_time, ")
                .append(HOUSE_LABEL).append(" AS house_label ")
                .append("FROM property_arrears a LEFT JOIN property_house h ON h.id=a.house_id ")
                .append("LEFT JOIN property_unit u ON u.id=h.unit_id ")
                .append("LEFT JOIN property_building bd ON bd.id=u.building_id ")
                .append(HOUSE_LABEL_JOIN)
                .append("WHERE a.deleted=0 AND (a.dun_status IS NULL OR a.dun_status<>2) AND ").append(condition);
        List<Object> args = new ArrayList<>();
        if (projectId != null) {
            sql.append(" AND bd.project_id=?");
            args.add(projectId);
        }
        sql.append(" ORDER BY a.arrears_amount DESC, a.id DESC LIMIT ").append(limit);
        return jdbcTemplate.query(sql.toString(), (rs, i) -> {
            Map<String, Object> row = new LinkedHashMap<>();
            row.put("id", rs.getLong("id"));
            row.put("houseLabel", rs.getString("house_label"));
            row.put("arrearsAmount", rs.getBigDecimal("arrears_amount"));
            row.put("overdueDays", rs.getObject("overdue_days"));
            Integer dunStatus = (Integer) rs.getObject("dun_status");
            row.put("dunStatus", dunStatus);
            row.put("dunStatusText", DUN_STATUS.getOrDefault(dunStatus, "未催缴"));
            row.put("dunCount", rs.getObject("dun_count"));
            row.put("updateTime", rs.getString("update_time"));
            return row;
        }, args.toArray());
    }

    private static String arrearsBucketCondition(String bucket) {
        if (bucket == null) {
            return null;
        }
        return switch (bucket) {
            case "1-30" -> "a.overdue_days BETWEEN 1 AND 30";
            case "31-60" -> "a.overdue_days BETWEEN 31 AND 60";
            case "61-90" -> "a.overdue_days BETWEEN 61 AND 90";
            case "90+" -> "a.overdue_days > 90";
            case "未逾期" -> "a.overdue_days IS NULL";
            default -> null;
        };
    }

    /* ==================== 工单时效 ==================== */

    private Map<String, Object> buildRepairTimeliness(Integer months) {
        List<Map<String, Object>> statusRows = jdbcTemplate.query(
                "SELECT handle_status st, COUNT(*) c, ROUND(AVG(TIMESTAMPDIFF(MINUTE, create_time, update_time))/60, 1) h "
                        + "FROM property_repair WHERE deleted=0 GROUP BY handle_status",
                (rs, i) -> {
                    Map<String, Object> row = new LinkedHashMap<>();
                    row.put("status", rs.getObject("st"));
                    row.put("count", rs.getLong("c"));
                    row.put("avgHours", rs.getObject("h"));
                    return row;
                });
        Map<Integer, Map<String, Object>> byStatus = new LinkedHashMap<>();
        long total = 0;
        for (Map<String, Object> row : statusRows) {
            Object st = row.get("status");
            int key = st == null ? 0 : ((Number) st).intValue();
            byStatus.put(key, row);
            total += ((Number) row.get("count")).longValue();
        }
        List<Map<String, Object>> statuses = new ArrayList<>();
        for (int st = 0; st <= 3; st++) {
            Map<String, Object> hit = byStatus.get(st);
            Map<String, Object> row = new LinkedHashMap<>();
            long count = hit == null ? 0L : ((Number) hit.get("count")).longValue();
            row.put("status", st);
            row.put("name", HANDLE_STATUS.get(st));
            row.put("count", count);
            row.put("pct", total == 0 ? 0.0 : round1(count * 100.0 / total));
            row.put("avgHours", hit == null ? null : hit.get("avgHours"));
            statuses.add(row);
        }

        long done = byStatus.containsKey(3) ? ((Number) byStatus.get(3).get("count")).longValue() : 0L;
        Object doneAvg = byStatus.containsKey(3) ? byStatus.get(3).get("avgHours") : null;
        long sla48 = num("SELECT COUNT(*) FROM property_repair WHERE deleted=0 AND handle_status=3 "
                + "AND create_time IS NOT NULL AND update_time IS NOT NULL AND TIMESTAMPDIFF(HOUR, create_time, update_time)<=48");

        int span = clampMonths(months);
        YearMonth end = YearMonth.now();
        YearMonth start = end.minusMonths(span - 1L);
        Map<String, Map<String, Object>> monthly = new LinkedHashMap<>();
        jdbcTemplate.query("SELECT DATE_FORMAT(create_time,'%Y-%m') m, COUNT(*) c, "
                        + "SUM(CASE WHEN handle_status=3 THEN 1 ELSE 0 END) done, "
                        + "ROUND(AVG(CASE WHEN handle_status=3 THEN TIMESTAMPDIFF(MINUTE, create_time, update_time) END)/60, 1) h "
                        + "FROM property_repair WHERE deleted=0 AND create_time>=? AND create_time<? GROUP BY m",
                (RowCallbackHandler) rs -> {
                    Map<String, Object> row = new LinkedHashMap<>();
                    row.put("created", rs.getLong("c"));
                    row.put("done", rs.getLong("done"));
                    row.put("avgHours", rs.getObject("h"));
                    monthly.put(rs.getString("m"), row);
                },
                start.atDay(1).toString(), end.plusMonths(1).atDay(1).toString());
        List<Map<String, Object>> trend = new ArrayList<>();
        for (YearMonth ym = start; !ym.isAfter(end); ym = ym.plusMonths(1)) {
            Map<String, Object> hit = monthly.get(ym.toString());
            Map<String, Object> row = new LinkedHashMap<>();
            row.put("month", ym.toString());
            row.put("label", ym.getMonthValue() + "月");
            row.put("created", hit == null ? 0L : hit.get("created"));
            row.put("done", hit == null ? 0L : hit.get("done"));
            row.put("avgHours", hit == null ? null : hit.get("avgHours"));
            trend.add(row);
        }

        Map<String, Object> data = new LinkedHashMap<>();
        data.put("total", total);
        data.put("done", done);
        data.put("pending", total - done);
        data.put("doneRate", total == 0 ? 0.0 : round1(done * 100.0 / total));
        data.put("avgHours", doneAvg);
        data.put("sla48Rate", done == 0 ? 0.0 : round1(sla48 * 100.0 / done));
        data.put("statuses", statuses);
        data.put("trend", trend);
        return data;
    }

    private Map<String, Object> buildTicketTimeliness() {
        long total = num("SELECT COUNT(*) FROM property_service_ticket WHERE deleted=0");
        long done = num("SELECT COUNT(*) FROM property_service_ticket WHERE deleted=0 AND handle_status=3");
        long pending = num("SELECT COUNT(*) FROM property_service_ticket WHERE deleted=0 AND (handle_status IS NULL OR handle_status<>3)");
        long overdue = num("SELECT COUNT(*) FROM property_service_ticket WHERE deleted=0 AND (handle_status IS NULL OR handle_status<>3) "
                + "AND deadline IS NOT NULL AND deadline < ?", LocalDateTime.now().toString());
        Double avgHours = jdbcTemplate.queryForObject(
                "SELECT ROUND(AVG(TIMESTAMPDIFF(MINUTE, create_time, update_time))/60, 1) FROM property_service_ticket "
                        + "WHERE deleted=0 AND handle_status=3", Double.class);

        Map<String, Object> data = new LinkedHashMap<>();
        data.put("total", total);
        data.put("done", done);
        data.put("pending", pending);
        data.put("overdue", overdue);
        data.put("doneRate", total == 0 ? 0.0 : round1(done * 100.0 / total));
        data.put("avgHours", avgHours);
        return data;
    }

    private List<Map<String, Object>> queryRepairDetail(Integer status, int limit) {
        StringBuilder sql = new StringBuilder("SELECT r.id, r.repair_no, r.repair_type, r.urgency, r.handle_status, ")
                .append("r.create_time, r.update_time, ")
                .append("ROUND(TIMESTAMPDIFF(MINUTE, r.create_time, r.update_time)/60, 1) AS hours, ")
                .append(HOUSE_LABEL).append(" AS house_label ")
                .append("FROM property_repair r LEFT JOIN property_house h ON h.id=r.house_id ")
                .append("LEFT JOIN property_unit u ON u.id=h.unit_id ")
                .append("LEFT JOIN property_building bd ON bd.id=u.building_id ")
                .append(HOUSE_LABEL_JOIN)
                .append("WHERE r.deleted=0");
        List<Object> args = new ArrayList<>();
        if (status != null) {
            sql.append(" AND r.handle_status=?");
            args.add(status);
        }
        sql.append(" ORDER BY r.update_time DESC, r.id DESC LIMIT ").append(limit);
        return jdbcTemplate.query(sql.toString(), (rs, i) -> {
            Map<String, Object> row = new LinkedHashMap<>();
            row.put("id", rs.getLong("id"));
            row.put("repairNo", rs.getString("repair_no"));
            row.put("repairType", rs.getString("repair_type"));
            Integer urgency = (Integer) rs.getObject("urgency");
            row.put("urgency", urgency);
            row.put("urgencyText", URGENCY.getOrDefault(urgency, "一般"));
            Integer handleStatus = (Integer) rs.getObject("handle_status");
            row.put("handleStatus", handleStatus);
            row.put("handleStatusText", HANDLE_STATUS.getOrDefault(handleStatus, "待受理"));
            row.put("createTime", rs.getString("create_time"));
            row.put("updateTime", rs.getString("update_time"));
            row.put("hours", rs.getObject("hours"));
            row.put("houseLabel", rs.getString("house_label"));
            return row;
        }, args.toArray());
    }

    private List<Map<String, Object>> queryTicketDetail(String scope, int limit) {
        StringBuilder sql = new StringBuilder("SELECT t.id, t.ticket_no, t.type, t.content, t.handle_status, t.deadline, "
                + "t.create_time, t.update_time FROM property_service_ticket t WHERE t.deleted=0");
        String sc = scope == null ? "pending" : scope;
        switch (sc) {
            case "overdue" -> sql.append(" AND (t.handle_status IS NULL OR t.handle_status<>3) AND t.deadline IS NOT NULL AND t.deadline<NOW()");
            case "done" -> sql.append(" AND t.handle_status=3");
            case "all" -> {
                // 不加条件
            }
            default -> sql.append(" AND (t.handle_status IS NULL OR t.handle_status<>3)");
        }
        sql.append(" ORDER BY t.deadline ASC, t.id DESC LIMIT ").append(limit);
        return jdbcTemplate.query(sql.toString(), (rs, i) -> {
            Map<String, Object> row = new LinkedHashMap<>();
            row.put("id", rs.getLong("id"));
            row.put("ticketNo", rs.getString("ticket_no"));
            row.put("type", rs.getString("type"));
            row.put("content", rs.getString("content"));
            Integer handleStatus = (Integer) rs.getObject("handle_status");
            row.put("handleStatus", handleStatus);
            row.put("handleStatusText", HANDLE_STATUS.getOrDefault(handleStatus, "待受理"));
            row.put("deadline", rs.getString("deadline"));
            row.put("createTime", rs.getString("create_time"));
            row.put("updateTime", rs.getString("update_time"));
            return row;
        }, new Object[0]);
    }

    /* ==================== 通用小工具 ==================== */

    private long num(String sql, Object... args) {
        Long v = jdbcTemplate.queryForObject(sql, Long.class, args);
        return v == null ? 0L : v;
    }

    private static int clampMonths(Integer months) {
        if (months == null) {
            return 12;
        }
        return Math.max(1, Math.min(24, months));
    }

    private static int safeLimit(Integer limit) {
        if (limit == null) {
            return 200;
        }
        return Math.max(1, Math.min(1000, limit));
    }

    private static double money(BigDecimal v) {
        return (v == null ? BigDecimal.ZERO : v).setScale(2, RoundingMode.HALF_UP).doubleValue();
    }

    private static double rate(BigDecimal part, BigDecimal total) {
        if (total == null || total.signum() == 0) {
            return 0.0;
        }
        return (part == null ? BigDecimal.ZERO : part).multiply(BigDecimal.valueOf(100))
                .divide(total, 1, RoundingMode.HALF_UP).doubleValue();
    }

    private static double round1(double v) {
        return BigDecimal.valueOf(v).setScale(1, RoundingMode.HALF_UP).doubleValue();
    }

    private static String text(Object value) {
        return value == null ? "" : String.valueOf(value);
    }

    private static Integer intValue(Map<String, Object> body, String key) {
        Object value = body == null ? null : body.get(key);
        if (value instanceof Number number) {
            return number.intValue();
        }
        if (value instanceof String str && str.trim().matches("-?\\d+")) {
            return Integer.valueOf(str.trim());
        }
        return null;
    }

    private static Long longValue(Map<String, Object> body, String key) {
        Object value = body == null ? null : body.get(key);
        if (value instanceof Number number) {
            return number.longValue();
        }
        if (value instanceof String str && str.trim().matches("\\d+")) {
            return Long.valueOf(str.trim());
        }
        return null;
    }
}
