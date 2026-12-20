package com.property_management.print.service;

import com.property_management.print.support.PrintException;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * 打印全局参数（print_setting）：抬头、页脚、水印开关、脱敏开关等。
 * 量小（<20 行），逐次查库即可，无需缓存。
 */
@Service
public class PrintSettingService {

    public static final String KEY_ORG_NAME = "org.name";
    public static final String KEY_ORG_LOGO = "org.logo";
    public static final String KEY_ORG_PHONE = "org.phone";
    public static final String KEY_ORG_ADDRESS = "org.address";
    public static final String KEY_FOOTER_NOTE = "footer.note";
    public static final String KEY_WATERMARK_ENABLED = "watermark.enabled";
    public static final String KEY_MASK_ENABLED = "mask.enabled";
    public static final String KEY_QR_BASE = "qr.verify-base";

    @Autowired
    private JdbcTemplate jdbcTemplate;

    public Map<String, String> all() {
        Map<String, String> map = new LinkedHashMap<>();
        List<Map<String, Object>> rows = jdbcTemplate.queryForList("SELECT setting_key, setting_value FROM print_setting");
        for (Map<String, Object> row : rows) {
            Object v = row.get("setting_value");
            map.put(String.valueOf(row.get("setting_key")), v == null ? "" : String.valueOf(v));
        }
        return map;
    }

    public String get(String key, String defaultValue) {
        List<String> rows = jdbcTemplate.queryForList(
                "SELECT setting_value FROM print_setting WHERE setting_key = ?", String.class, key);
        if (rows.isEmpty() || rows.get(0) == null) {
            return defaultValue;
        }
        return rows.get(0);
    }

    public boolean enabled(String key, boolean defaultValue) {
        String v = get(key, null);
        if (v == null || v.isBlank()) {
            return defaultValue;
        }
        return "1".equals(v.trim()) || "true".equalsIgnoreCase(v.trim());
    }

    public List<Map<String, Object>> listRows() {
        return jdbcTemplate.queryForList(
                "SELECT setting_key AS settingKey, setting_value AS settingValue, remark, "
                        + "DATE_FORMAT(update_time, '%Y-%m-%d %H:%i:%s') AS updateTime "
                        + "FROM print_setting ORDER BY id");
    }

    public void save(Map<String, String> values) {
        if (values == null || values.isEmpty()) {
            throw PrintException.badRequest("参数不能为空");
        }
        String allowed = "org.name,org.logo,org.phone,org.address,footer.note,watermark.enabled,mask.enabled,qr.verify-base";
        for (Map.Entry<String, String> e : values.entrySet()) {
            String key = e.getKey();
            if (key == null || !List.of(allowed.split(",")).contains(key)) {
                throw PrintException.badRequest("不支持的打印参数：" + key);
            }
            String value = e.getValue() == null ? "" : e.getValue().trim();
            if (value.length() > 1024) {
                throw PrintException.badRequest("参数 " + key + " 超过 1024 字符");
            }
            if ((KEY_WATERMARK_ENABLED.equals(key) || KEY_MASK_ENABLED.equals(key))
                    && !("0".equals(value) || "1".equals(value))) {
                throw PrintException.badRequest("参数 " + key + " 只能是 0 或 1");
            }
            jdbcTemplate.update("INSERT INTO print_setting (setting_key, setting_value) VALUES (?, ?) "
                    + "ON DUPLICATE KEY UPDATE setting_value = VALUES(setting_value)", key, value);
        }
    }

    public boolean isMaskEnabled() {
        return enabled(KEY_MASK_ENABLED, true);
    }

    public boolean isWatermarkEnabled() {
        return enabled(KEY_WATERMARK_ENABLED, true);
    }

    /** 值是否为空占位（null/空串） */
    public static boolean blank(String s) {
        return !StringUtils.hasText(s);
    }
}
