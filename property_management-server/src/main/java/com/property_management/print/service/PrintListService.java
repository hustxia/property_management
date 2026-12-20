package com.property_management.print.service;

import com.property_management.common.util.MaskUtils;
import com.property_management.print.support.PrintException;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.regex.Pattern;

/**
 * 通用列表打印（P-06）与批量筛选数据源。
 *
 * <p>两类定义：
 * <ul>
 *   <li>精选台账（8 类，带中文列名、中文枚举、金额两位小数）：FEE_BILL / PAYMENT / REPAIR / TICKET / ARREARS / HOUSE / OWNER / NOTICE；</li>
 *   <li>通用兜底：bizType 直接传业务表名（如 property_fee_stat），列定义取 information_schema 的列注释，
 *       供全站 69 个列表页「打印当前列表」零配置接入。</li>
 * </ul>
 * 返回值即前端打印视图的渲染数据：{title, printedAt, operator, filters[], columns[], rows[], total, truncated}。
 */
@Service
public class PrintListService {

    public static final int DEFAULT_LIMIT = 500;
    private static final DateTimeFormatter TS = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");
    private static final Pattern TABLE_NAME = Pattern.compile("^[a-z][a-z0-9_]{2,63}$");

    /** 通用兜底时隐藏的审计/技术列 */
    private static final List<String> HIDDEN_COLUMNS = List.of(
            "deleted", "create_by", "update_by", "sort", "priority", "attachment_count");

    @Autowired
    private JdbcTemplate jdbcTemplate;
    @Autowired
    private PrintSettingService settingService;

    // ------------------------------------------------------------------ 定义结构

    public static final class Col {
        final String expr;
        final String prop;
        final String label;
        final int width;
        final String align;
        final String format;

        Col(String expr, String prop, String label, int width, String align, String format) {
            this.expr = expr;
            this.prop = prop;
            this.label = label;
            this.width = width;
            this.align = align == null ? "left" : align;
            this.format = format;
        }

        public String getProp() {
            return prop;
        }

        public String getLabel() {
            return label;
        }

        public int getWidth() {
            return width;
        }

        public String getAlign() {
            return align;
        }

        public String getFormat() {
            return format;
        }
    }

    private static final class Def {
        String title;
        String from;
        String idExpr;
        String where = " WHERE 1 = 1";
        List<Object> args = new ArrayList<>();
        List<Col> cols = new ArrayList<>();
        String order = "id DESC";
        String batchOrder = "id DESC";
        List<String> filters = new ArrayList<>();
        boolean mask = false;
        boolean genericTable = false;
    }

    // ------------------------------------------------------------------ 对外方法

    /** 列表打印数据 */
    public Map<String, Object> page(String bizType, Map<String, String> params, String operator, int limit) {
        int max = Math.min(DEFAULT_LIMIT, Math.max(1, limit <= 0 ? DEFAULT_LIMIT : limit));
        Def def = resolve(bizType, params == null ? Map.of() : params);
        Integer total = jdbcTemplate.queryForObject("SELECT COUNT(*) FROM " + def.from + def.where, Integer.class, def.args.toArray());
        int totalVal = total == null ? 0 : total;
        List<Object> pageArgs = new ArrayList<>(def.args);
        pageArgs.add(max);
        List<Map<String, Object>> rows;
        if (def.genericTable) {
            // 通用表：id 列可能不存在，用 LIMIT 直接截断（MySQL 允许 LIMIT ?）
            rows = jdbcTemplate.queryForList("SELECT " + selectList(def) + " FROM " + def.from + def.where + " ORDER BY " + def.order + " LIMIT ?",
                    pageArgs.toArray());
        } else {
            rows = jdbcTemplate.queryForList("SELECT " + selectList(def) + " FROM " + def.from + def.where + " ORDER BY " + def.order + " LIMIT ?",
                    pageArgs.toArray());
        }
        if (def.mask && settingService.isMaskEnabled()) {
            for (Map<String, Object> row : rows) {
                maskRow(row);
            }
        }
        List<Map<String, Object>> columns = new ArrayList<>();
        for (Col c : def.cols) {
            Map<String, Object> col = new LinkedHashMap<>();
            col.put("prop", c.prop);
            col.put("label", c.label);
            col.put("width", c.width);
            col.put("align", c.align);
            col.put("format", c.format);
            columns.add(col);
        }
        Map<String, Object> result = new LinkedHashMap<>();
        result.put("title", def.title);
        result.put("printedAt", LocalDateTime.now().format(TS));
        result.put("operator", operator);
        result.put("filters", def.filters);
        result.put("columns", columns);
        result.put("rows", rows);
        result.put("total", totalVal);
        result.put("truncated", totalVal > rows.size());
        result.put("limit", max);
        return result;
    }

    /** 批量打印筛选：返回命中总数与（按批量输出顺序排列的）业务 ID 列表 */
    public Map<String, Object> findIds(String bizType, Map<String, String> params, int limit) {
        int max = Math.min(DEFAULT_LIMIT, Math.max(1, limit <= 0 ? DEFAULT_LIMIT : limit));
        Def def = resolve(bizType, params == null ? Map.of() : params);
        if (def.genericTable) {
            throw PrintException.badRequest("该列表不支持批量单据打印：" + bizType);
        }
        Integer total = jdbcTemplate.queryForObject("SELECT COUNT(*) FROM " + def.from + def.where, Integer.class, def.args.toArray());
        List<Object> idArgs = new ArrayList<>(def.args);
        idArgs.add(max);
        List<Long> ids = jdbcTemplate.queryForList(
                "SELECT " + def.idExpr + " FROM " + def.from + def.where + " ORDER BY " + def.batchOrder + " LIMIT ?",
                Long.class, idArgs.toArray());
        Map<String, Object> result = new LinkedHashMap<>();
        result.put("total", total == null ? 0 : total);
        result.put("limit", max);
        result.put("bizIds", ids);
        result.put("filters", def.filters);
        return result;
    }

    /** 列表是否已接入（精选台账或存在的业务表） */
    public boolean supports(String bizType) {
        if (!StringUtils.hasText(bizType)) {
            return false;
        }
        String code = bizType.trim();
        if (curatedCode(code) != null) {
            return true;
        }
        return TABLE_NAME.matcher(code).matches() && tableExists(code);
    }

    // ------------------------------------------------------------------ 解析入口

    private Def resolve(String bizType, Map<String, String> p) {
        if (!StringUtils.hasText(bizType)) {
            throw PrintException.badRequest("列表类型不能为空");
        }
        String code = curatedCode(bizType.trim());
        if (code != null) {
            switch (code) {
                case "FEE_BILL":
                    return feeBill(p);
                case "PAYMENT":
                    return payment(p);
                case "REPAIR":
                    return repair(p);
                case "TICKET":
                    return ticket(p);
                case "ARREARS":
                    return arrears(p);
                case "HOUSE":
                    return house(p);
                case "OWNER":
                    return owner(p);
                case "NOTICE":
                    return notice(p);
                default:
                    break;
            }
        }
        return generic(bizType.trim());
    }

    /** 精选编码或业务表名 → 精选编码；未命中返回 null */
    private String curatedCode(String raw) {
        String up = raw.toUpperCase(Locale.ROOT);
        switch (up) {
            case "FEE_BILL": case "PROPERTY_FEE_BILL": return "FEE_BILL";
            case "PAYMENT": case "PROPERTY_PAYMENT": return "PAYMENT";
            case "REPAIR": case "PROPERTY_REPAIR": return "REPAIR";
            case "TICKET": case "PROPERTY_SERVICE_TICKET": return "TICKET";
            case "ARREARS": case "PROPERTY_ARREARS": return "ARREARS";
            case "HOUSE": case "PROPERTY_HOUSE": return "HOUSE";
            case "OWNER": case "PROPERTY_OWNER": return "OWNER";
            case "NOTICE": case "PROPERTY_NOTICE": return "NOTICE";
            default: return null;
        }
    }

    private String selectList(Def def) {
        StringBuilder sb = new StringBuilder();
        for (Col c : def.cols) {
            if (sb.length() > 0) {
                sb.append(", ");
            }
            sb.append(c.expr).append(" AS `").append(c.prop).append("`");
        }
        return sb.toString();
    }

    private void maskRow(Map<String, Object> row) {
        replace(row, "ownerName", true);
        replace(row, "name", true);
        replace(row, "phone", false);
    }

    private void replace(Map<String, Object> row, String key, boolean isName) {
        Object v = row.get(key);
        if (v == null) {
            return;
        }
        String s = String.valueOf(v);
        if (s.isBlank() || s.contains("*")) {
            return;
        }
        row.put(key, isName ? MaskUtils.name(s) : MaskUtils.phone(s));
    }

    private static void eq(Def d, String condition, Object value) {
        d.where += " AND " + condition;
        d.args.add(value);
    }

    private static String kw(String keyword) {
        return "%" + keyword.trim() + "%";
    }

    private String projectName(String projectId) {
        try {
            List<String> names = jdbcTemplate.queryForList("SELECT project_name FROM property_project WHERE id = ?", String.class, Long.parseLong(projectId));
            return names.isEmpty() ? projectId : names.get(0);
        } catch (Exception e) {
            return projectId;
        }
    }

    private static Long parseLong(String v) {
        try {
            return Long.parseLong(v.trim());
        } catch (Exception e) {
            return null;
        }
    }

    // ------------------------------------------------------------------ 8 类精选台账

    private Def feeBill(Map<String, String> p) {
        Def d = new Def();
        d.title = "物业费账单";
        d.idExpr = "b.id";
        d.from = " property_fee_bill b"
                + " JOIN property_house h ON h.id = b.house_id"
                + " LEFT JOIN property_unit u ON u.id = h.unit_id"
                + " LEFT JOIN property_building bd ON bd.id = u.building_id"
                + " LEFT JOIN property_project pr ON pr.id = bd.project_id"
                + " LEFT JOIN property_owner o ON o.id = COALESCE(NULLIF(b.owner_id, 0), h.owner_id)"
                + " LEFT JOIN property_fee_item fi ON fi.id = b.fee_item_id";
        d.cols.add(new Col("b.id", "id", "ID", 70, "right", null));
        d.cols.add(new Col("b.bill_no", "billNo", "账单号", 130, "left", null));
        d.cols.add(new Col("pr.project_name", "projectName", "项目", 110, "left", null));
        d.cols.add(new Col("CONCAT(bd.building_no, ' ', u.unit_no, ' ', h.house_no)", "houseName", "房屋", 130, "left", null));
        d.cols.add(new Col("o.name", "ownerName", "业主", 80, "left", null));
        d.cols.add(new Col("fi.item_name", "itemName", "收费项目", 100, "left", null));
        d.cols.add(new Col("b.bill_period", "billPeriod", "账期", 90, "left", null));
        d.cols.add(new Col("b.amount_due", "amountDue", "应收金额(元)", 100, "right", "money"));
        d.cols.add(new Col("CASE b.bill_status WHEN 0 THEN '未缴费' WHEN 1 THEN '已缴费' WHEN 2 THEN '部分缴费' WHEN 3 THEN '已逾期' ELSE '' END", "billStatusText", "账单状态", 85, "center", null));
        d.where += " AND b.deleted = 0";
        if (StringUtils.hasText(p.get("billPeriod"))) {
            eq(d, "b.bill_period = ?", p.get("billPeriod").trim());
            d.filters.add("账期：" + p.get("billPeriod").trim());
        }
        if (parseLong(p.get("projectId")) != null) {
            eq(d, "pr.id = ?", parseLong(p.get("projectId")));
            d.filters.add("项目：" + projectName(p.get("projectId")));
        }
        if (parseLong(p.get("billStatus")) != null) {
            eq(d, "b.bill_status = ?", parseLong(p.get("billStatus")));
            d.filters.add("账单状态：" + new String[]{"未缴费", "已缴费", "部分缴费", "已逾期"}[(int) Math.min(3, Math.max(0, parseLong(p.get("billStatus"))))]);
        }
        if (StringUtils.hasText(p.get("keyword"))) {
            eq(d, "(b.bill_no LIKE ? OR h.house_no LIKE ? OR o.name LIKE ?)", kw(p.get("keyword")));
            d.args.add(kw(p.get("keyword")));
            d.args.add(kw(p.get("keyword")));
            d.filters.add("关键字：" + p.get("keyword").trim());
        }
        d.mask = true;
        d.order = "b.id DESC";
        d.batchOrder = "pr.id, bd.building_no, u.unit_no, h.house_no, b.bill_period, b.id";
        return d;
    }

    private Def payment(Map<String, String> p) {
        Def d = new Def();
        d.title = "收款记录";
        d.idExpr = "pay.id";
        d.from = " property_payment pay"
                + " LEFT JOIN property_fee_bill b ON b.id = pay.bill_id"
                + " LEFT JOIN property_house h ON h.id = b.house_id"
                + " LEFT JOIN property_unit u ON u.id = h.unit_id"
                + " LEFT JOIN property_building bd ON bd.id = u.building_id"
                + " LEFT JOIN property_project pr ON pr.id = bd.project_id"
                + " LEFT JOIN property_owner o ON o.id = COALESCE(NULLIF(pay.owner_id, 0), b.owner_id, h.owner_id)";
        d.cols.add(new Col("pay.id", "id", "ID", 70, "right", null));
        d.cols.add(new Col("pay.serial_no", "serialNo", "收据号/流水号", 130, "left", null));
        d.cols.add(new Col("pr.project_name", "projectName", "项目", 110, "left", null));
        d.cols.add(new Col("CONCAT(bd.building_no, ' ', u.unit_no, ' ', h.house_no)", "houseName", "房屋", 130, "left", null));
        d.cols.add(new Col("o.name", "ownerName", "交款人", 80, "left", null));
        d.cols.add(new Col("b.bill_period", "billPeriod", "账期", 90, "left", null));
        d.cols.add(new Col("CASE pay.pay_method WHEN 0 THEN '现金' WHEN 1 THEN '微信' WHEN 2 THEN '支付宝' WHEN 3 THEN '银行转账' ELSE '' END", "payMethodText", "收款方式", 85, "center", null));
        d.cols.add(new Col("pay.amount", "amount", "收款金额(元)", 100, "right", "money"));
        d.cols.add(new Col("DATE_FORMAT(pay.pay_time, '%Y-%m-%d %H:%i')", "payTime", "收款时间", 135, "center", null));
        d.where += " AND pay.deleted = 0";
        if (parseLong(p.get("payMethod")) != null) {
            eq(d, "pay.pay_method = ?", parseLong(p.get("payMethod")));
            d.filters.add("收款方式：" + new String[]{"现金", "微信", "支付宝", "银行转账"}[(int) Math.min(3, Math.max(0, parseLong(p.get("payMethod"))))]);
        }
        if (StringUtils.hasText(p.get("billPeriod"))) {
            eq(d, "b.bill_period = ?", p.get("billPeriod").trim());
            d.filters.add("账期：" + p.get("billPeriod").trim());
        }
        if (StringUtils.hasText(p.get("keyword"))) {
            eq(d, "(pay.serial_no LIKE ? OR b.bill_no LIKE ?)", kw(p.get("keyword")));
            d.args.add(kw(p.get("keyword")));
            d.filters.add("关键字：" + p.get("keyword").trim());
        }
        d.mask = true;
        d.order = "pay.id DESC";
        d.batchOrder = "pr.id, bd.building_no, u.unit_no, h.house_no, pay.pay_time, pay.id";
        return d;
    }

    private Def repair(Map<String, String> p) {
        Def d = new Def();
        d.title = "报修记录";
        d.idExpr = "r.id";
        d.from = " property_repair r"
                + " JOIN property_house h ON h.id = r.house_id"
                + " LEFT JOIN property_unit u ON u.id = h.unit_id"
                + " LEFT JOIN property_building bd ON bd.id = u.building_id"
                + " LEFT JOIN property_project pr ON pr.id = bd.project_id"
                + " LEFT JOIN property_owner o ON o.id = COALESCE(NULLIF(r.owner_id, 0), h.owner_id)";
        d.cols.add(new Col("r.id", "id", "ID", 70, "right", null));
        d.cols.add(new Col("r.repair_no", "repairNo", "报修单号", 125, "left", null));
        d.cols.add(new Col("pr.project_name", "projectName", "项目", 105, "left", null));
        d.cols.add(new Col("CONCAT(bd.building_no, ' ', u.unit_no, ' ', h.house_no)", "houseName", "房屋", 125, "left", null));
        d.cols.add(new Col("o.name", "ownerName", "报修人", 75, "left", null));
        d.cols.add(new Col("r.repair_type", "repairType", "报修类型", 85, "left", null));
        d.cols.add(new Col("r.description", "description", "报修描述", 190, "left", null));
        d.cols.add(new Col("CASE r.urgency WHEN 0 THEN '普通' WHEN 1 THEN '较急' WHEN 2 THEN '紧急' ELSE '' END", "urgencyText", "紧急程度", 80, "center", null));
        d.cols.add(new Col("CASE r.handle_status WHEN 0 THEN '待受理' WHEN 1 THEN '处理中' WHEN 2 THEN '待复核' WHEN 3 THEN '已完成' ELSE '' END", "handleStatusText", "处理状态", 80, "center", null));
        d.cols.add(new Col("DATE_FORMAT(r.create_time, '%Y-%m-%d %H:%i')", "createTime", "报修时间", 135, "center", null));
        d.where += " AND r.deleted = 0";
        if (parseLong(p.get("handleStatus")) != null) {
            eq(d, "r.handle_status = ?", parseLong(p.get("handleStatus")));
            d.filters.add("处理状态：" + new String[]{"待受理", "处理中", "待复核", "已完成"}[(int) Math.min(3, Math.max(0, parseLong(p.get("handleStatus"))))]);
        }
        if (StringUtils.hasText(p.get("repairType"))) {
            eq(d, "r.repair_type = ?", p.get("repairType").trim());
            d.filters.add("报修类型：" + p.get("repairType").trim());
        }
        if (parseLong(p.get("projectId")) != null) {
            eq(d, "pr.id = ?", parseLong(p.get("projectId")));
            d.filters.add("项目：" + projectName(p.get("projectId")));
        }
        if (StringUtils.hasText(p.get("keyword"))) {
            eq(d, "(r.repair_no LIKE ? OR r.description LIKE ?)", kw(p.get("keyword")));
            d.args.add(kw(p.get("keyword")));
            d.filters.add("关键字：" + p.get("keyword").trim());
        }
        d.mask = true;
        d.order = "r.id DESC";
        d.batchOrder = "pr.id, bd.building_no, u.unit_no, h.house_no, r.id";
        return d;
    }

    private Def ticket(Map<String, String> p) {
        Def d = new Def();
        d.title = "服务工单";
        d.idExpr = "t.id";
        d.from = " property_service_ticket t";
        d.cols.add(new Col("t.id", "id", "ID", 70, "right", null));
        d.cols.add(new Col("t.ticket_no", "ticketNo", "工单号", 125, "left", null));
        d.cols.add(new Col("CASE t.source WHEN 0 THEN '电话' WHEN 1 THEN '网络' WHEN 2 THEN '现场' ELSE '' END", "sourceText", "来源", 70, "center", null));
        d.cols.add(new Col("t.type", "type", "工单类型", 85, "left", null));
        d.cols.add(new Col("t.content", "content", "工单内容", 240, "left", null));
        d.cols.add(new Col("CASE t.handle_status WHEN 0 THEN '待受理' WHEN 1 THEN '处理中' WHEN 2 THEN '待复核' WHEN 3 THEN '已完成' ELSE '' END", "handleStatusText", "处理状态", 80, "center", null));
        d.cols.add(new Col("DATE_FORMAT(t.deadline, '%Y-%m-%d %H:%i')", "deadline", "处理时限", 135, "center", null));
        d.cols.add(new Col("DATE_FORMAT(t.create_time, '%Y-%m-%d %H:%i')", "createTime", "受理时间", 135, "center", null));
        d.where += " AND t.deleted = 0";
        if (parseLong(p.get("handleStatus")) != null) {
            eq(d, "t.handle_status = ?", parseLong(p.get("handleStatus")));
            d.filters.add("处理状态：" + new String[]{"待受理", "处理中", "待复核", "已完成"}[(int) Math.min(3, Math.max(0, parseLong(p.get("handleStatus"))))]);
        }
        if (StringUtils.hasText(p.get("type"))) {
            eq(d, "t.type = ?", p.get("type").trim());
            d.filters.add("工单类型：" + p.get("type").trim());
        }
        if (StringUtils.hasText(p.get("keyword"))) {
            eq(d, "(t.ticket_no LIKE ? OR t.content LIKE ?)", kw(p.get("keyword")));
            d.args.add(kw(p.get("keyword")));
            d.filters.add("关键字：" + p.get("keyword").trim());
        }
        d.order = "t.id DESC";
        d.batchOrder = "t.id";
        return d;
    }

    private Def arrears(Map<String, String> p) {
        Def d = new Def();
        d.title = "欠费台账";
        d.idExpr = "a.id";
        d.from = " property_arrears a"
                + " JOIN property_house h ON h.id = a.house_id"
                + " LEFT JOIN property_unit u ON u.id = h.unit_id"
                + " LEFT JOIN property_building bd ON bd.id = u.building_id"
                + " LEFT JOIN property_project pr ON pr.id = bd.project_id"
                + " LEFT JOIN property_owner o ON o.id = COALESCE(NULLIF(a.owner_id, 0), h.owner_id)";
        d.cols.add(new Col("a.id", "id", "ID", 70, "right", null));
        d.cols.add(new Col("pr.project_name", "projectName", "项目", 110, "left", null));
        d.cols.add(new Col("CONCAT(bd.building_no, ' ', u.unit_no, ' ', h.house_no)", "houseName", "房屋", 135, "left", null));
        d.cols.add(new Col("o.name", "ownerName", "业主", 80, "left", null));
        d.cols.add(new Col("a.arrears_amount", "arrearsAmount", "欠费金额(元)", 105, "right", "money"));
        d.cols.add(new Col("a.overdue_days", "overdueDays", "逾期天数", 80, "right", "int"));
        d.cols.add(new Col("a.dun_count", "dunCount", "催缴次数", 80, "right", "int"));
        d.cols.add(new Col("CASE a.dun_status WHEN 0 THEN '未催缴' WHEN 1 THEN '已催缴' WHEN 2 THEN '已缴清' ELSE '' END", "dunStatusText", "催缴状态", 85, "center", null));
        d.cols.add(new Col("a.remark", "remark", "备注", 150, "left", null));
        d.where += " AND a.deleted = 0";
        if (parseLong(p.get("dunStatus")) != null) {
            eq(d, "a.dun_status = ?", parseLong(p.get("dunStatus")));
            d.filters.add("催缴状态：" + new String[]{"未催缴", "已催缴", "已缴清"}[(int) Math.min(2, Math.max(0, parseLong(p.get("dunStatus"))))]);
        }
        if (parseLong(p.get("projectId")) != null) {
            eq(d, "pr.id = ?", parseLong(p.get("projectId")));
            d.filters.add("项目：" + projectName(p.get("projectId")));
        }
        if (StringUtils.hasText(p.get("keyword"))) {
            eq(d, "(h.house_no LIKE ? OR o.name LIKE ? OR pr.project_name LIKE ?)", kw(p.get("keyword")));
            d.args.add(kw(p.get("keyword")));
            d.args.add(kw(p.get("keyword")));
            d.filters.add("关键字：" + p.get("keyword").trim());
        }
        d.mask = true;
        d.order = "a.id DESC";
        d.batchOrder = "pr.id, bd.building_no, u.unit_no, h.house_no, a.id";
        return d;
    }

    private Def house(Map<String, String> p) {
        Def d = new Def();
        d.title = "房屋档案";
        d.idExpr = "h.id";
        d.from = " property_house h"
                + " LEFT JOIN property_unit u ON u.id = h.unit_id"
                + " LEFT JOIN property_building bd ON bd.id = u.building_id"
                + " LEFT JOIN property_project pr ON pr.id = bd.project_id"
                + " LEFT JOIN property_owner o ON o.house_id = h.id AND o.deleted = 0";
        d.cols.add(new Col("h.id", "id", "ID", 70, "right", null));
        d.cols.add(new Col("pr.project_name", "projectName", "项目", 115, "left", null));
        d.cols.add(new Col("bd.building_no", "buildingNo", "楼栋", 70, "left", null));
        d.cols.add(new Col("u.unit_no", "unitNo", "单元", 70, "left", null));
        d.cols.add(new Col("h.house_no", "houseNo", "房号", 70, "left", null));
        d.cols.add(new Col("h.area", "area", "建筑面积(㎡)", 100, "right", "area"));
        d.cols.add(new Col("h.layout", "layout", "户型", 100, "left", null));
        d.cols.add(new Col("o.name", "ownerName", "业主", 80, "left", null));
        d.cols.add(new Col("CASE h.property_status WHEN 0 THEN '未售' WHEN 1 THEN '已售' WHEN 2 THEN '已出租' ELSE '' END", "propertyStatusText", "产权状态", 80, "center", null));
        d.where += " AND h.deleted = 0";
        if (parseLong(p.get("projectId")) != null) {
            eq(d, "pr.id = ?", parseLong(p.get("projectId")));
            d.filters.add("项目：" + projectName(p.get("projectId")));
        }
        if (parseLong(p.get("propertyStatus")) != null) {
            eq(d, "h.property_status = ?", parseLong(p.get("propertyStatus")));
            d.filters.add("产权状态：" + new String[]{"未售", "已售", "已出租"}[(int) Math.min(2, Math.max(0, parseLong(p.get("propertyStatus"))))]);
        }
        if (StringUtils.hasText(p.get("keyword"))) {
            eq(d, "(h.house_no LIKE ? OR o.name LIKE ? OR pr.project_name LIKE ?)", kw(p.get("keyword")));
            d.args.add(kw(p.get("keyword")));
            d.args.add(kw(p.get("keyword")));
            d.filters.add("关键字：" + p.get("keyword").trim());
        }
        d.mask = true;
        d.order = "h.id DESC";
        d.batchOrder = "pr.id, bd.building_no, u.unit_no, h.house_no";
        return d;
    }

    private Def owner(Map<String, String> p) {
        Def d = new Def();
        d.title = "业主档案";
        d.idExpr = "o.id";
        d.from = " property_owner o"
                + " LEFT JOIN property_house h ON h.id = o.house_id"
                + " LEFT JOIN property_unit u ON u.id = h.unit_id"
                + " LEFT JOIN property_building bd ON bd.id = u.building_id"
                + " LEFT JOIN property_project pr ON pr.id = bd.project_id";
        d.cols.add(new Col("o.id", "id", "ID", 70, "right", null));
        d.cols.add(new Col("o.owner_no", "ownerNo", "业主编号", 110, "left", null));
        d.cols.add(new Col("o.name", "name", "姓名", 80, "left", null));
        d.cols.add(new Col("o.phone", "phone", "联系方式", 110, "left", null));
        d.cols.add(new Col("CASE o.owner_type WHEN 0 THEN '个人' WHEN 1 THEN '企业' ELSE '' END", "ownerTypeText", "业主类型", 80, "center", null));
        d.cols.add(new Col("pr.project_name", "projectName", "项目", 115, "left", null));
        d.cols.add(new Col("CONCAT(bd.building_no, ' ', u.unit_no, ' ', h.house_no)", "houseName", "房屋", 135, "left", null));
        d.cols.add(new Col("DATE_FORMAT(o.create_time, '%Y-%m-%d')", "createTime", "建档日期", 95, "center", null));
        d.where += " AND o.deleted = 0";
        if (parseLong(p.get("ownerType")) != null) {
            eq(d, "o.owner_type = ?", parseLong(p.get("ownerType")));
            d.filters.add("业主类型：" + new String[]{"个人", "企业"}[(int) Math.min(1, Math.max(0, parseLong(p.get("ownerType"))))]);
        }
        if (StringUtils.hasText(p.get("keyword"))) {
            eq(d, "(o.name LIKE ? OR o.phone LIKE ? OR o.owner_no LIKE ?)", kw(p.get("keyword")));
            d.args.add(kw(p.get("keyword")));
            d.args.add(kw(p.get("keyword")));
            d.filters.add("关键字：" + p.get("keyword").trim());
        }
        d.mask = true;
        d.order = "o.id DESC";
        d.batchOrder = "o.id";
        return d;
    }

    private Def notice(Map<String, String> p) {
        Def d = new Def();
        d.title = "通知公告";
        d.idExpr = "n.id";
        d.from = " property_notice n";
        d.cols.add(new Col("n.id", "id", "ID", 70, "right", null));
        d.cols.add(new Col("n.title", "title", "标题", 230, "left", null));
        d.cols.add(new Col("n.type", "type", "公告类型", 80, "center", null));
        d.cols.add(new Col("n.scope", "scope", "发布范围", 130, "left", null));
        d.cols.add(new Col("n.content", "content", "正文", 280, "left", null));
        d.cols.add(new Col("DATE_FORMAT(n.publish_time, '%Y-%m-%d %H:%i')", "publishTime", "发布时间", 135, "center", null));
        d.where += " AND n.deleted = 0";
        if (StringUtils.hasText(p.get("type"))) {
            eq(d, "n.type = ?", p.get("type").trim());
            d.filters.add("公告类型：" + p.get("type").trim());
        }
        if (StringUtils.hasText(p.get("keyword"))) {
            eq(d, "(n.title LIKE ? OR n.content LIKE ?)", kw(p.get("keyword")));
            d.args.add(kw(p.get("keyword")));
            d.filters.add("关键字：" + p.get("keyword").trim());
        }
        d.order = "n.publish_time DESC, n.id DESC";
        d.batchOrder = "n.id";
        return d;
    }

    // ------------------------------------------------------------------ 通用兜底（任意业务表）

    private boolean tableExists(String table) {
        Integer n = jdbcTemplate.queryForObject(
                "SELECT COUNT(*) FROM information_schema.TABLES WHERE TABLE_SCHEMA = DATABASE() AND TABLE_NAME = ?", Integer.class, table);
        return n != null && n > 0;
    }

    private Def generic(String table) {
        if (!TABLE_NAME.matcher(table).matches() || table.startsWith("print_") || table.startsWith("sys_")
                || table.startsWith("gen_") || !tableExists(table)) {
            throw PrintException.badRequest("该列表暂不支持打印：" + table);
        }
        Def d = new Def();
        d.genericTable = true;
        List<Map<String, Object>> cols = jdbcTemplate.queryForList(
                "SELECT COLUMN_NAME, DATA_TYPE, COLUMN_COMMENT, COLUMN_KEY FROM information_schema.COLUMNS "
                        + "WHERE TABLE_SCHEMA = DATABASE() AND TABLE_NAME = ? ORDER BY ORDINAL_POSITION", table);
        boolean hasDeleted = false;
        boolean hasId = false;
        d.from = " `" + table + "` t";
        for (Map<String, Object> c : cols) {
            String name = String.valueOf(c.get("COLUMN_NAME"));
            String type = String.valueOf(c.get("DATA_TYPE")).toLowerCase(Locale.ROOT);
            String comment = c.get("COLUMN_COMMENT") == null ? "" : String.valueOf(c.get("COLUMN_COMMENT"));
            if ("deleted".equals(name)) {
                hasDeleted = true;
                continue;
            }
            if ("id".equals(name)) {
                hasId = true;
            }
            if (HIDDEN_COLUMNS.contains(name)) {
                continue;
            }
            String label = comment.isBlank() ? name : comment.split("[（(]")[0].trim();
            String prop = camel(name);
            String expr;
            int width;
            String align = "left";
            String format = null;
            if (type.contains("datetime") || type.contains("timestamp")) {
                expr = "DATE_FORMAT(t.`" + name + "`, '%Y-%m-%d %H:%i')";
                width = 130;
                align = "center";
            } else if (type.equals("date")) {
                expr = "DATE_FORMAT(t.`" + name + "`, '%Y-%m-%d')";
                width = 95;
                align = "center";
            } else if (type.contains("decimal") || type.equals("double") || type.equals("float")) {
                expr = "t.`" + name + "`";
                width = 100;
                align = "right";
                format = "money";
            } else if (type.contains("int")) {
                expr = "t.`" + name + "`";
                width = 80;
                align = "right";
            } else if (type.contains("text")) {
                expr = "t.`" + name + "`";
                width = 240;
            } else {
                expr = "t.`" + name + "`";
                width = 120;
            }
            if ("id".equals(name)) {
                width = 70;
                align = "right";
            }
            d.cols.add(new Col(expr, prop, label, width, align, format));
        }
        if (hasDeleted) {
            d.where += " AND t.`deleted` = 0";
        }
        String tableComment = "";
        try {
            List<String> tcs = jdbcTemplate.queryForList(
                    "SELECT TABLE_COMMENT FROM information_schema.TABLES WHERE TABLE_SCHEMA = DATABASE() AND TABLE_NAME = ?", String.class, table);
            if (!tcs.isEmpty() && tcs.get(0) != null) {
                tableComment = tcs.get(0);
            }
        } catch (Exception ignore) {
            // 表注释缺失时退回表名
        }
        d.title = tableComment.isBlank() ? table : tableComment;
        d.idExpr = "t.id";
        d.order = hasId ? "t.`id` DESC" : "1";
        d.batchOrder = d.order;
        return d;
    }

    private static String camel(String snake) {
        StringBuilder sb = new StringBuilder();
        boolean up = false;
        for (char ch : snake.toCharArray()) {
            if (ch == '_') {
                up = true;
            } else if (up) {
                sb.append(Character.toUpperCase(ch));
                up = false;
            } else {
                sb.append(ch);
            }
        }
        return sb.toString();
    }
}
