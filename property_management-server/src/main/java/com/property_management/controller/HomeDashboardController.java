package com.property_management.controller;

import com.property_management.common.result.Result;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.YearMonth;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * 首页总览：聚合各业务表，为首页看板提供 KPI、趋势与分布数据。
 * 纯只读查询；统计口径与各业务列表一致（deleted = 0）。
 */
@Tag(name = "首页总览", description = "首页经营指标与统计图表数据")
@RestController
@RequestMapping("/home")
public class HomeDashboardController {

    private static final Map<Integer, String> BILL_STATUS = new LinkedHashMap<>();
    private static final Map<Integer, String> PAY_METHOD = new LinkedHashMap<>();
    private static final Map<Integer, String> HANDLE_STATUS = new LinkedHashMap<>();

    static {
        BILL_STATUS.put(0, "未缴费");
        BILL_STATUS.put(1, "已缴费");
        BILL_STATUS.put(2, "部分缴费");
        BILL_STATUS.put(3, "已逾期");
        PAY_METHOD.put(0, "现金");
        PAY_METHOD.put(1, "微信");
        PAY_METHOD.put(2, "支付宝");
        PAY_METHOD.put(3, "银行转账");
        HANDLE_STATUS.put(0, "待受理");
        HANDLE_STATUS.put(1, "处理中");
        HANDLE_STATUS.put(2, "待复核");
        HANDLE_STATUS.put(3, "已完成");
    }

    private final JdbcTemplate jdbcTemplate;

    public HomeDashboardController(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    @Operation(summary = "首页总览统计")
    @GetMapping("/overview")
    public Result<Map<String, Object>> overview() {
        LocalDate today = LocalDate.now();
        int year = today.getYear();
        String yearPrefix = year + "年";
        int month = today.getMonthValue();
        String curPeriod = String.format("%d年%02d月", year, month);
        String monthStart = YearMonth.of(year, month).atDay(1).toString();
        String nextMonthStart = YearMonth.of(year, month).plusMonths(1).atDay(1).toString();

        Map<String, Object> data = new LinkedHashMap<>();
        data.put("now", LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss")));
        data.put("year", year);
        data.put("month", month);
        data.put("curPeriod", curPeriod);

        /* ---------------- KPI ---------------- */
        Map<String, Object> kpi = new LinkedHashMap<>();
        BigDecimal monthReceivable = dec("SELECT COALESCE(SUM(amount_due),0) FROM property_fee_bill WHERE deleted=0 AND bill_period=?", curPeriod);
        BigDecimal monthReceived = dec("SELECT COALESCE(SUM(amount),0) FROM property_payment WHERE deleted=0 AND pay_time>=? AND pay_time<?", monthStart, nextMonthStart);
        BigDecimal yearReceivable = dec("SELECT COALESCE(SUM(amount_due),0) FROM property_fee_bill WHERE deleted=0 AND bill_period LIKE ?", yearPrefix + "%");
        BigDecimal yearReceived = dec("SELECT COALESCE(SUM(amount),0) FROM property_payment WHERE deleted=0 AND pay_time>=? AND pay_time<?", year + "-01-01", (year + 1) + "-01-01");
        kpi.put("monthReceivable", money(monthReceivable));
        kpi.put("monthReceived", money(monthReceived));
        kpi.put("collectionRate", rate(monthReceived, monthReceivable));
        kpi.put("yearReceivable", money(yearReceivable));
        kpi.put("yearReceived", money(yearReceived));
        kpi.put("yearCollectionRate", rate(yearReceived, yearReceivable));
        kpi.put("monthBillCount", num("SELECT COUNT(*) FROM property_fee_bill WHERE deleted=0 AND bill_period=?", curPeriod));
        kpi.put("monthPaidCount", num("SELECT COUNT(*) FROM property_fee_bill WHERE deleted=0 AND bill_period=? AND bill_status=1", curPeriod));

        kpi.put("arrearsTotal", money(dec("SELECT COALESCE(SUM(arrears_amount),0) FROM property_arrears WHERE deleted=0 AND (dun_status IS NULL OR dun_status<>2)")));
        kpi.put("arrearsCount", num("SELECT COUNT(DISTINCT house_id) FROM property_arrears WHERE deleted=0 AND (dun_status IS NULL OR dun_status<>2)"));
        kpi.put("arrearsRecords", num("SELECT COUNT(*) FROM property_arrears WHERE deleted=0 AND (dun_status IS NULL OR dun_status<>2)"));

        kpi.put("pendingRepair", num("SELECT COUNT(*) FROM property_repair WHERE deleted=0 AND handle_status IN (0,1,2)"));
        kpi.put("monthRepairNew", num("SELECT COUNT(*) FROM property_repair WHERE deleted=0 AND create_time>=?", monthStart));
        kpi.put("urgentRepair", num("SELECT COUNT(*) FROM property_repair WHERE deleted=0 AND urgency=2 AND handle_status IN (0,1,2)"));
        kpi.put("monthRepairDone", num("SELECT COUNT(*) FROM property_repair WHERE deleted=0 AND handle_status=3 AND create_time>=?", monthStart));

        kpi.put("pendingTicket", num("SELECT COUNT(*) FROM property_service_ticket WHERE deleted=0 AND handle_status IN (0,1,2)"));
        kpi.put("monthTicketNew", num("SELECT COUNT(*) FROM property_service_ticket WHERE deleted=0 AND create_time>=?", monthStart));
        kpi.put("overdueTicket", num("SELECT COUNT(*) FROM property_service_ticket WHERE deleted=0 AND handle_status IN (0,1,2) AND deadline IS NOT NULL AND deadline < ?", today.toString()));

        List<Map<String, Object>> sat = jdbcTemplate.query(
                "SELECT period, score, trend FROM property_satisfaction_stat WHERE deleted=0 ORDER BY id DESC LIMIT 2",
                (org.springframework.jdbc.core.ResultSetExtractor<List<Map<String, Object>>>) rs -> {
                    List<Map<String, Object>> rows = new ArrayList<>();
                    while (rs.next()) {
                        Map<String, Object> r = new LinkedHashMap<>();
                        r.put("period", rs.getString("period"));
                        r.put("score", rs.getDouble("score"));
                        r.put("trend", rs.getString("trend"));
                        rows.add(r);
                    }
                    return rows;
                });
        if (sat != null) {
            if (!sat.isEmpty()) {
                kpi.put("satisfactionScore", sat.get(0).get("score"));
                kpi.put("satisfactionPeriod", sat.get(0).get("period"));
                kpi.put("satisfactionTrend", sat.get(0).get("trend"));
                if (sat.size() > 1) {
                    double delta = ((Number) sat.get(0).get("score")).doubleValue() - ((Number) sat.get(1).get("score")).doubleValue();
                    kpi.put("satisfactionDelta", BigDecimal.valueOf(delta).setScale(1, RoundingMode.HALF_UP));
                }
            }
        }
        data.put("kpi", kpi);

        /* ---------------- 资产总览 ---------------- */
        Map<String, Object> assets = new LinkedHashMap<>();
        assets.put("companyCount", num("SELECT COUNT(*) FROM property_company WHERE deleted=0"));
        assets.put("projectCount", num("SELECT COUNT(*) FROM property_project WHERE deleted=0"));
        assets.put("buildingCount", num("SELECT COUNT(*) FROM property_building WHERE deleted=0"));
        assets.put("unitCount", num("SELECT COUNT(*) FROM property_unit WHERE deleted=0"));
        assets.put("houseCount", num("SELECT COUNT(*) FROM property_house WHERE deleted=0"));
        assets.put("ownerCount", num("SELECT COUNT(*) FROM property_owner WHERE deleted=0"));
        assets.put("residentCount", num("SELECT COUNT(*) FROM property_resident WHERE deleted=0"));
        assets.put("parkingCount", num("SELECT COUNT(*) FROM property_parking WHERE deleted=0"));
        long parkingUsed = num("SELECT COUNT(*) FROM property_parking WHERE deleted=0 AND parking_status IN (1,2)");
        long parkingTotal = ((Number) assets.get("parkingCount")).longValue();
        assets.put("parkingUsed", parkingUsed);
        assets.put("parkingRate", parkingTotal == 0 ? 0.0 : BigDecimal.valueOf(parkingUsed * 100.0 / parkingTotal).setScale(1, RoundingMode.HALF_UP).doubleValue());
        long equipmentTotal = num("SELECT COUNT(*) FROM property_equipment WHERE deleted=0");
        long equipmentNormal = num("SELECT COUNT(*) FROM property_equipment WHERE deleted=0 AND status=1");
        assets.put("equipmentCount", equipmentTotal);
        assets.put("equipmentNormal", equipmentNormal);
        assets.put("equipmentRate", equipmentTotal == 0 ? 0.0 : BigDecimal.valueOf(equipmentNormal * 100.0 / equipmentTotal).setScale(1, RoundingMode.HALF_UP).doubleValue());
        assets.put("staffCount", num("SELECT COUNT(*) FROM property_staff WHERE deleted=0 AND work_status=1"));
        assets.put("monthVisitor", num("SELECT COUNT(*) FROM property_visitor WHERE deleted=0 AND in_time>=? AND in_time<?", monthStart, nextMonthStart));
        assets.put("todayVisitor", num("SELECT COUNT(*) FROM property_visitor WHERE deleted=0 AND DATE(in_time)=?", today.toString()));
        data.put("assets", assets);

        /* ---------------- 近 12 个月收费趋势 ---------------- */
        Map<String, BigDecimal> dueByPeriod = new LinkedHashMap<>();
        jdbcTemplate.query("SELECT bill_period, COALESCE(SUM(amount_due),0) v FROM property_fee_bill WHERE deleted=0 AND bill_period LIKE ? GROUP BY bill_period",
                rs -> {
                    dueByPeriod.put(rs.getString("bill_period"), rs.getBigDecimal("v"));
                }, yearPrefix + "%");
        Map<String, BigDecimal> recvByMonth = new LinkedHashMap<>();
        jdbcTemplate.query("SELECT DATE_FORMAT(pay_time,'%Y-%m') m, COALESCE(SUM(amount),0) v FROM property_payment WHERE deleted=0 AND pay_time>=? AND pay_time<? GROUP BY DATE_FORMAT(pay_time,'%Y-%m')",
                rs -> {
                    recvByMonth.put(rs.getString("m"), rs.getBigDecimal("v"));
                }, year + "-01-01", (year + 1) + "-01-01");
        List<Map<String, Object>> feeTrend = new ArrayList<>();
        int trendMonths = Math.min(month, 12);
        int startMonth = Math.max(1, month - 11);
        for (int m = startMonth; m <= startMonth + trendMonths - 1 && m <= 12; m++) {
            String period = String.format("%d年%02d月", year, m);
            String ym = String.format("%d-%02d", year, m);
            BigDecimal due = dueByPeriod.getOrDefault(period, BigDecimal.ZERO);
            BigDecimal recv = recvByMonth.getOrDefault(ym, BigDecimal.ZERO);
            Map<String, Object> row = new LinkedHashMap<>();
            row.put("month", ym);
            row.put("label", m + "月");
            row.put("receivable", money(due));
            row.put("received", money(recv));
            row.put("rate", rate(recv, due));
            feeTrend.add(row);
        }
        data.put("feeTrend", feeTrend);

        /* ---------------- 年度账单状态分布 ---------------- */
        Map<Integer, Long> billStatusCount = new LinkedHashMap<>();
        jdbcTemplate.query("SELECT bill_status, COUNT(*) c FROM property_fee_bill WHERE deleted=0 AND bill_period LIKE ? GROUP BY bill_status",
                rs -> {
                    billStatusCount.put(rs.getInt("bill_status"), rs.getLong("c"));
                }, yearPrefix + "%");
        long billTotal = billStatusCount.values().stream().mapToLong(Long::longValue).sum();
        List<Map<String, Object>> billStatus = new ArrayList<>();
        int[] statusOrder = {1, 2, 0, 3};
        for (int st : statusOrder) {
            long c = billStatusCount.getOrDefault(st, 0L);
            Map<String, Object> row = new LinkedHashMap<>();
            row.put("status", st);
            row.put("name", BILL_STATUS.get(st));
            row.put("value", c);
            row.put("pct", billTotal == 0 ? 0.0 : BigDecimal.valueOf(c * 100.0 / billTotal).setScale(1, RoundingMode.HALF_UP).doubleValue());
            billStatus.add(row);
        }
        data.put("billStatus", billStatus);
        data.put("billYearTotal", billTotal);

        /* ---------------- 缴费方式占比（年度） ---------------- */
        Map<Integer, long[]> payAgg = new LinkedHashMap<>();
        Map<Integer, BigDecimal> payAmt = new LinkedHashMap<>();
        jdbcTemplate.query("SELECT pay_method, COUNT(*) c, COALESCE(SUM(amount),0) amt FROM property_payment WHERE deleted=0 AND pay_time>=? AND pay_time<? GROUP BY pay_method",
                rs -> {
                    int pm = rs.getInt("pay_method");
                    payAgg.put(pm, new long[]{rs.getLong("c")});
                    payAmt.put(pm, rs.getBigDecimal("amt"));
                }, year + "-01-01", (year + 1) + "-01-01");
        long payTotal = payAgg.values().stream().mapToLong(a -> a[0]).sum();
        List<Map<String, Object>> payMethod = new ArrayList<>();
        for (Map.Entry<Integer, long[]> e : payAgg.entrySet()) {
            Map<String, Object> row = new LinkedHashMap<>();
            row.put("method", e.getKey());
            row.put("name", PAY_METHOD.getOrDefault(e.getKey(), "其他"));
            row.put("value", e.getValue()[0]);
            row.put("amount", money(payAmt.getOrDefault(e.getKey(), BigDecimal.ZERO)));
            row.put("pct", payTotal == 0 ? 0.0 : BigDecimal.valueOf(e.getValue()[0] * 100.0 / payTotal).setScale(1, RoundingMode.HALF_UP).doubleValue());
            payMethod.add(row);
        }
        payMethod.sort((a, b) -> Long.compare(((Number) b.get("value")).longValue(), ((Number) a.get("value")).longValue()));
        data.put("payMethod", payMethod);

        /* ---------------- 报修类型分布 ---------------- */
        long repairTotal = num("SELECT COUNT(*) FROM property_repair WHERE deleted=0");
        List<Map<String, Object>> repairType = new ArrayList<>();
        jdbcTemplate.query("SELECT repair_type, COUNT(*) c FROM property_repair WHERE deleted=0 GROUP BY repair_type ORDER BY c DESC, repair_type",
                rs -> {
                    Map<String, Object> row = new LinkedHashMap<>();
                    row.put("name", rs.getString("repair_type"));
                    row.put("value", rs.getLong("c"));
                    row.put("pct", repairTotal == 0 ? 0.0 : BigDecimal.valueOf(rs.getLong("c") * 100.0 / repairTotal).setScale(1, RoundingMode.HALF_UP).doubleValue());
                    repairType.add(row);
                });
        data.put("repairType", repairType);
        data.put("repairTotal", repairTotal);

        /* ---------------- 报修 / 工单 处理状态 ---------------- */
        Map<Integer, Long> repairStatusCount = new LinkedHashMap<>();
        jdbcTemplate.query("SELECT handle_status, COUNT(*) c FROM property_repair WHERE deleted=0 GROUP BY handle_status",
                rs -> {
                    repairStatusCount.put(rs.getInt("handle_status"), rs.getLong("c"));
                });
        long repairAll = repairStatusCount.values().stream().mapToLong(Long::longValue).sum();
        List<Map<String, Object>> repairStatus = new ArrayList<>();
        for (int st = 0; st <= 3; st++) {
            long c = repairStatusCount.getOrDefault(st, 0L);
            Map<String, Object> row = new LinkedHashMap<>();
            row.put("status", st);
            row.put("name", HANDLE_STATUS.get(st));
            row.put("value", c);
            row.put("pct", repairAll == 0 ? 0.0 : BigDecimal.valueOf(c * 100.0 / repairAll).setScale(1, RoundingMode.HALF_UP).doubleValue());
            repairStatus.add(row);
        }
        data.put("repairStatus", repairStatus);

        Map<Integer, Long> ticketStatusCount = new LinkedHashMap<>();
        jdbcTemplate.query("SELECT handle_status, COUNT(*) c FROM property_service_ticket WHERE deleted=0 GROUP BY handle_status",
                rs -> {
                    ticketStatusCount.put(rs.getInt("handle_status"), rs.getLong("c"));
                });
        long ticketAll = ticketStatusCount.values().stream().mapToLong(Long::longValue).sum();
        List<Map<String, Object>> ticketStatus = new ArrayList<>();
        for (int st = 0; st <= 3; st++) {
            long c = ticketStatusCount.getOrDefault(st, 0L);
            Map<String, Object> row = new LinkedHashMap<>();
            row.put("status", st);
            row.put("name", HANDLE_STATUS.get(st));
            row.put("value", c);
            row.put("pct", ticketAll == 0 ? 0.0 : BigDecimal.valueOf(c * 100.0 / ticketAll).setScale(1, RoundingMode.HALF_UP).doubleValue());
            ticketStatus.add(row);
        }
        data.put("ticketStatus", ticketStatus);
        data.put("ticketTotal", ticketAll);

        /* ---------------- 项目收费排行（年度） ---------------- */
        Map<Long, Map<String, Object>> rankMap = new LinkedHashMap<>();
        jdbcTemplate.query("SELECT p.id pid, p.project_name name, COUNT(DISTINCT h.id) houses FROM property_project p "
                        + "LEFT JOIN property_building bd ON bd.project_id=p.id AND bd.deleted=0 "
                        + "LEFT JOIN property_unit u ON u.building_id=bd.id AND u.deleted=0 "
                        + "LEFT JOIN property_house h ON h.unit_id=u.id AND h.deleted=0 "
                        + "WHERE p.deleted=0 GROUP BY p.id, p.project_name",
                rs -> {
                    Map<String, Object> row = new LinkedHashMap<>();
                    row.put("projectId", rs.getLong("pid"));
                    row.put("name", rs.getString("name"));
                    row.put("houseCount", rs.getLong("houses"));
                    row.put("receivable", BigDecimal.ZERO);
                    row.put("received", BigDecimal.ZERO);
                    rankMap.put(rs.getLong("pid"), row);
                });
        String joinPath = " FROM property_fee_bill b "
                + "JOIN property_house h ON b.house_id=h.id "
                + "JOIN property_unit u ON h.unit_id=u.id "
                + "JOIN property_building bd ON u.building_id=bd.id "
                + "WHERE b.deleted=0 AND b.bill_period LIKE ? ";
        jdbcTemplate.query("SELECT bd.project_id pid, COALESCE(SUM(b.amount_due),0) v" + joinPath + "GROUP BY bd.project_id",
                rs -> {
                    Map<String, Object> row = rankMap.get(rs.getLong("pid"));
                    if (row != null) row.put("receivable", rs.getBigDecimal("v"));
                }, yearPrefix + "%");
        jdbcTemplate.query("SELECT bd.project_id pid, COALESCE(SUM(pm.amount),0) v FROM property_payment pm "
                        + "JOIN property_fee_bill b ON pm.bill_id=b.id "
                        + "JOIN property_house h ON b.house_id=h.id "
                        + "JOIN property_unit u ON h.unit_id=u.id "
                        + "JOIN property_building bd ON u.building_id=bd.id "
                        + "WHERE pm.deleted=0 AND pm.pay_time>=? AND pm.pay_time<? GROUP BY bd.project_id",
                rs -> {
                    Map<String, Object> row = rankMap.get(rs.getLong("pid"));
                    if (row != null) row.put("received", rs.getBigDecimal("v"));
                }, year + "-01-01", (year + 1) + "-01-01");
        List<Map<String, Object>> projectRank = new ArrayList<>();
        for (Map<String, Object> row : rankMap.values()) {
            BigDecimal due = (BigDecimal) row.get("receivable");
            BigDecimal recv = (BigDecimal) row.get("received");
            row.put("receivable", money(due));
            row.put("received", money(recv));
            row.put("rate", rate(recv, due));
            projectRank.add(row);
        }
        projectRank.sort((a, b) -> Double.compare(((Number) b.get("rate")).doubleValue(), ((Number) a.get("rate")).doubleValue()));
        data.put("projectRank", projectRank);

        /* ---------------- 最新公告 ---------------- */
        List<Map<String, Object>> notices = new ArrayList<>();
        jdbcTemplate.query("SELECT id, title, type, scope, publish_time FROM property_notice WHERE deleted=0 ORDER BY publish_time DESC, id DESC LIMIT 5",
                rs -> {
                    Map<String, Object> row = new LinkedHashMap<>();
                    row.put("id", rs.getLong("id"));
                    row.put("title", rs.getString("title"));
                    row.put("type", rs.getString("type"));
                    row.put("scope", rs.getString("scope"));
                    row.put("publishTime", rs.getString("publish_time"));
                    notices.add(row);
                });
        data.put("notices", notices);

        return Result.ok(data);
    }

    private long num(String sql, Object... args) {
        Long v = jdbcTemplate.queryForObject(sql, Long.class, args);
        return v == null ? 0L : v;
    }

    private BigDecimal dec(String sql, Object... args) {
        BigDecimal v = jdbcTemplate.queryForObject(sql, BigDecimal.class, args);
        return v == null ? BigDecimal.ZERO : v;
    }

    private double money(BigDecimal v) {
        return (v == null ? BigDecimal.ZERO : v).setScale(2, RoundingMode.HALF_UP).doubleValue();
    }

    private double rate(BigDecimal part, BigDecimal total) {
        if (total == null || total.signum() == 0) {
            return 0.0;
        }
        return (part == null ? BigDecimal.ZERO : part).multiply(BigDecimal.valueOf(100))
                .divide(total, 1, RoundingMode.HALF_UP).doubleValue();
    }
}
