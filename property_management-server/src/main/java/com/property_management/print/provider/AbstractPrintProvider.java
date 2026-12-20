package com.property_management.print.provider;

import com.property_management.common.util.MaskUtils;
import com.property_management.print.support.PrintException;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * 单据数据装载基类：JdbcTemplate 查询、格式化、脱敏、房屋/抬头组装。
 * 每个具体 Provider 只负责「一条 SQL + 字段映射」，不写渲染逻辑。
 */
public abstract class AbstractPrintProvider implements PrintDataProvider {

    @Autowired
    protected JdbcTemplate jdbc;

    @Autowired
    protected com.property_management.print.service.PrintSettingService settings;

    /** 二维码验真地址：{base}/{bizType}/{bizNo} */
    protected String verifyUrl(String bizType, String bizNo) {
        String base = settings.get(com.property_management.print.service.PrintSettingService.KEY_QR_BASE, "https://property.example.com/verify");
        if (base.endsWith("/")) {
            base = base.substring(0, base.length() - 1);
        }
        return base + "/" + bizType + "/" + bizNo;
    }

    protected Map<String, Object> one(String sql, Object... args) {
        List<Map<String, Object>> rows = jdbc.queryForList(sql, args);
        return rows.isEmpty() ? null : rows.get(0);
    }

    protected List<Map<String, Object>> list(String sql, Object... args) {
        return jdbc.queryForList(sql, args);
    }

    protected static String s(Map<String, Object> row, String key) {
        Object v = row.get(key);
        return v == null ? "" : String.valueOf(v).trim();
    }

    protected static BigDecimal dec(Map<String, Object> row, String key) {
        Object v = row.get(key);
        if (v == null) {
            return BigDecimal.ZERO;
        }
        if (v instanceof BigDecimal bd) {
            return bd;
        }
        try {
            return new BigDecimal(String.valueOf(v));
        } catch (Exception e) {
            return BigDecimal.ZERO;
        }
    }

    protected static Integer integer(Map<String, Object> row, String key) {
        Object v = row.get(key);
        if (v == null) {
            return null;
        }
        if (v instanceof Number n) {
            return n.intValue();
        }
        try {
            return Integer.valueOf(String.valueOf(v));
        } catch (Exception e) {
            return null;
        }
    }

    /** 金额两位小数文本：311.4 → 311.40 */
    protected static String money(BigDecimal v) {
        return (v == null ? BigDecimal.ZERO : v).setScale(2, RoundingMode.HALF_UP).toPlainString();
    }

    /** 面积/单价文本：去掉无意义的尾零但至少保留 1 位小数 */
    protected static String areaText(BigDecimal v) {
        if (v == null) {
            return "-";
        }
        BigDecimal scaled = v.setScale(2, RoundingMode.HALF_UP).stripTrailingZeros();
        if (scaled.scale() < 1) {
            scaled = scaled.setScale(1, RoundingMode.HALF_UP);
        }
        return scaled.toPlainString();
    }

    protected static String label(Integer value, String[] labels, String fallback) {
        if (value == null || value < 0 || value >= labels.length) {
            return fallback;
        }
        return labels[value];
    }

    /** 房屋信息（项目/楼栋/单元/房号/面积）从已 join 的行组装 */
    protected static Map<String, Object> house(Map<String, Object> row) {
        Map<String, Object> h = new LinkedHashMap<>();
        String projectName = s(row, "project_name");
        String buildingNo = s(row, "building_no");
        String unitNo = s(row, "unit_no");
        String houseNo = s(row, "house_no");
        h.put("projectName", projectName);
        h.put("buildingNo", buildingNo);
        h.put("unitNo", unitNo);
        h.put("houseNo", houseNo);
        h.put("fullName", (buildingNo + " " + unitNo + " " + houseNo).trim().replaceAll("\\s+", " "));
        h.put("areaText", areaText(dec(row, "area")));
        h.put("layout", s(row, "layout"));
        h.put("projectAddress", s(row, "project_address"));
        return h;
    }

    /** 联系人（业主）姓名/电话，按 print_setting.mask.enabled 脱敏 */
    protected Map<String, Object> owner(Map<String, Object> row, boolean mask) {
        Map<String, Object> o = new LinkedHashMap<>();
        String name = s(row, "owner_name");
        String phone = s(row, "owner_phone");
        if (mask) {
            name = name.isEmpty() ? "" : MaskUtils.name(name);
            phone = phone.isEmpty() ? "" : MaskUtils.phone(phone);
        }
        o.put("name", name.isEmpty() ? "-" : name);
        o.put("phone", phone.isEmpty() ? "-" : phone);
        return o;
    }

    protected PrintException notFound(String what) {
        return PrintException.notFound(what + "不存在或已删除");
    }
}
