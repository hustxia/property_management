package com.property_management.print.service;

import com.property_management.common.context.UserContext;
import com.property_management.print.model.PrintTemplate;
import com.property_management.print.support.PrintException;
import com.property_management.print.support.PrintHtmlValidator;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.jdbc.support.GeneratedKeyHolder;
import org.springframework.jdbc.support.KeyHolder;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

import java.sql.PreparedStatement;
import java.sql.Statement;
import java.sql.Timestamp;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.regex.Pattern;

/**
 * 打印模板（print_template）：启用态读取、分页查询、增删改（保存即版本 +1）、默认模板切换。
 * 模板体量小，按 code 单行查询即可（<5ms），不做进程内缓存，改模板即时生效。
 */
@Service
public class PrintTemplateService {

    private static final Pattern CODE_PATTERN = Pattern.compile("^[A-Z][A-Z0-9_]{2,63}$");
    private static final String[] PAPER_SIZES = {"A4", "A5", "A6", "80MM", "58MM", "CUSTOM"};

    @Autowired
    private JdbcTemplate jdbcTemplate;

    public static final RowMapper<PrintTemplate> ROW_MAPPER = (rs, i) -> {
        PrintTemplate t = new PrintTemplate();
        t.setId(rs.getLong("id"));
        t.setTemplateCode(rs.getString("template_code"));
        t.setTemplateName(rs.getString("template_name"));
        t.setBizType(rs.getString("biz_type"));
        t.setPaperSize(rs.getString("paper_size"));
        t.setOrientation(rs.getString("orientation"));
        int w = rs.getInt("width_mm");
        t.setWidthMm(rs.wasNull() ? null : w);
        int h = rs.getInt("height_mm");
        t.setHeightMm(rs.wasNull() ? null : h);
        t.setMarginMm(rs.getString("margin_mm"));
        t.setEngine(rs.getString("engine"));
        t.setHtmlContent(rs.getString("html_content"));
        t.setCssContent(rs.getString("css_content"));
        t.setCopies(rs.getInt("copies"));
        t.setCopyLabels(rs.getString("copy_labels"));
        t.setIsDefault(rs.getInt("is_default"));
        t.setVersion(rs.getInt("version"));
        t.setStatus(rs.getInt("status"));
        t.setRemark(rs.getString("remark"));
        return t;
    };

    /** 渲染用：按编码取启用模板；不存在/已停用给出明确业务提示 */
    public PrintTemplate getEnabledByCode(String templateCode) {
        if (!StringUtils.hasText(templateCode)) {
            throw PrintException.badRequest("模板编码不能为空");
        }
        List<PrintTemplate> rows = jdbcTemplate.query(
                "SELECT * FROM print_template WHERE template_code = ? AND deleted = 0", ROW_MAPPER, templateCode.trim());
        if (rows.isEmpty()) {
            throw PrintException.notFound("打印模板不存在：" + templateCode);
        }
        PrintTemplate t = rows.get(0);
        if (t.getStatus() == null || t.getStatus() != 1) {
            throw PrintException.badRequest("打印模板已停用：" + templateCode);
        }
        return t;
    }

    public PrintTemplate getById(long id) {
        List<PrintTemplate> rows = jdbcTemplate.query(
                "SELECT * FROM print_template WHERE id = ? AND deleted = 0", ROW_MAPPER, id);
        if (rows.isEmpty()) {
            throw PrintException.notFound("打印模板不存在");
        }
        return rows.get(0);
    }

    /** 同 bizType 下默认模板（二期模板管理/其它场景用） */
    public PrintTemplate getDefaultByBizType(String bizType) {
        List<PrintTemplate> rows = jdbcTemplate.query(
                "SELECT * FROM print_template WHERE biz_type = ? AND deleted = 0 AND status = 1 "
                        + "ORDER BY is_default DESC, id ASC LIMIT 1", ROW_MAPPER, bizType);
        if (rows.isEmpty()) {
            throw PrintException.notFound("该业务类型未配置启用的打印模板：" + bizType);
        }
        return rows.get(0);
    }

    public Map<String, Object> page(String templateCode, String templateName, String bizType, Integer status, int pageNum, int pageSize) {
        StringBuilder where = new StringBuilder(" WHERE deleted = 0");
        List<Object> args = new ArrayList<>();
        if (StringUtils.hasText(templateCode)) {
            where.append(" AND template_code LIKE ?");
            args.add("%" + templateCode.trim() + "%");
        }
        if (StringUtils.hasText(templateName)) {
            where.append(" AND template_name LIKE ?");
            args.add("%" + templateName.trim() + "%");
        }
        if (StringUtils.hasText(bizType)) {
            where.append(" AND biz_type = ?");
            args.add(bizType.trim());
        }
        if (status != null) {
            where.append(" AND status = ?");
            args.add(status);
        }
        Integer total = jdbcTemplate.queryForObject("SELECT COUNT(*) FROM print_template" + where, Integer.class, args.toArray());
        int pn = Math.max(1, pageNum);
        int ps = Math.min(200, Math.max(1, pageSize));
        List<Object> pageArgs = new ArrayList<>(args);
        pageArgs.add(ps);
        pageArgs.add((pn - 1) * ps);
        List<Map<String, Object>> list = jdbcTemplate.queryForList(
                "SELECT id, template_code AS templateCode, template_name AS templateName, biz_type AS bizType, "
                        + "paper_size AS paperSize, orientation, margin_mm AS marginMm, copies, copy_labels AS copyLabels, "
                        + "is_default AS isDefault, version, status, remark, "
                        + "DATE_FORMAT(update_time, '%Y-%m-%d %H:%i:%s') AS updateTime "
                        + "FROM print_template" + where + " ORDER BY biz_type ASC, is_default DESC, id ASC LIMIT ? OFFSET ?",
                pageArgs.toArray());
        Map<String, Object> result = new LinkedHashMap<>();
        result.put("list", list);
        result.put("total", total == null ? 0 : total);
        return result;
    }

    public long create(PrintTemplate t) {
        validateForSave(t);
        Integer exists = jdbcTemplate.queryForObject(
                "SELECT COUNT(*) FROM print_template WHERE template_code = ? AND deleted = 0", Integer.class, t.getTemplateCode());
        if (exists != null && exists > 0) {
            throw PrintException.badRequest("模板编码已存在：" + t.getTemplateCode());
        }
        normalizeDefaults(t);
        clearOtherDefaults(t.getBizType(), t.getIsDefault());
        Long userId = UserContext.getUserId();
        KeyHolder keyHolder = new GeneratedKeyHolder();
        jdbcTemplate.update(con -> {
            PreparedStatement ps = con.prepareStatement(
                    "INSERT INTO print_template (template_code, template_name, biz_type, paper_size, orientation, width_mm, height_mm, "
                            + "margin_mm, engine, html_content, css_content, copies, copy_labels, is_default, version, status, remark, "
                            + "create_by, create_time, update_by, update_time) VALUES (?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?)",
                    Statement.RETURN_GENERATED_KEYS);
            ps.setString(1, t.getTemplateCode());
            ps.setString(2, t.getTemplateName());
            ps.setString(3, t.getBizType());
            ps.setString(4, t.getPaperSize());
            ps.setString(5, t.getOrientation());
            if (t.getWidthMm() == null) {
                ps.setNull(6, java.sql.Types.INTEGER);
            } else {
                ps.setInt(6, t.getWidthMm());
            }
            if (t.getHeightMm() == null) {
                ps.setNull(7, java.sql.Types.INTEGER);
            } else {
                ps.setInt(7, t.getHeightMm());
            }
            ps.setString(8, t.getMarginMm());
            ps.setString(9, "HTML");
            ps.setString(10, t.getHtmlContent());
            ps.setString(11, t.getCssContent() == null ? "" : t.getCssContent());
            ps.setInt(12, t.getCopies() == null ? 1 : t.getCopies());
            ps.setString(13, t.getCopyLabels());
            ps.setInt(14, t.getIsDefault() == null ? 0 : t.getIsDefault());
            ps.setInt(15, 1);
            ps.setInt(16, t.getStatus() == null ? 1 : t.getStatus());
            ps.setString(17, t.getRemark());
            if (userId == null) {
                ps.setNull(18, java.sql.Types.BIGINT);
            } else {
                ps.setLong(18, userId);
            }
            ps.setTimestamp(19, Timestamp.valueOf(LocalDateTime.now()));
            if (userId == null) {
                ps.setNull(20, java.sql.Types.BIGINT);
            } else {
                ps.setLong(20, userId);
            }
            ps.setTimestamp(21, Timestamp.valueOf(LocalDateTime.now()));
            return ps;
        }, keyHolder);
        Number key = keyHolder.getKey();
        return key == null ? 0L : key.longValue();
    }

    public void update(long id, PrintTemplate t) {
        PrintTemplate old = getById(id);
        t.setTemplateCode(old.getTemplateCode());
        if (!StringUtils.hasText(t.getBizType())) {
            t.setBizType(old.getBizType());
        }
        validateForSave(t);
        normalizeDefaults(t);
        if (t.getIsDefault() != null && t.getIsDefault() == 1) {
            clearOtherDefaults(t.getBizType(), 1);
        }
        Long userId = UserContext.getUserId();
        jdbcTemplate.update(
                "UPDATE print_template SET template_name=?, biz_type=?, paper_size=?, orientation=?, width_mm=?, height_mm=?, "
                        + "margin_mm=?, html_content=?, css_content=?, copies=?, copy_labels=?, is_default=?, status=?, remark=?, "
                        + "version = version + 1, update_by=?, update_time=? WHERE id = ? AND deleted = 0",
                t.getTemplateName(), t.getBizType(), t.getPaperSize(), t.getOrientation(), t.getWidthMm(), t.getHeightMm(),
                t.getMarginMm(), t.getHtmlContent(), t.getCssContent() == null ? "" : t.getCssContent(),
                t.getCopies() == null ? 1 : t.getCopies(), t.getCopyLabels(), t.getIsDefault() == null ? 0 : t.getIsDefault(),
                t.getStatus() == null ? 1 : t.getStatus(), t.getRemark(), userId, Timestamp.valueOf(LocalDateTime.now()), id);
    }

    public void delete(long id) {
        PrintTemplate old = getById(id);
        if (old.getIsDefault() != null && old.getIsDefault() == 1) {
            throw PrintException.badRequest("默认模板不可删除，请先指定同业务类型的其他默认模板");
        }
        // 释放唯一键：逻辑删除后把 code 改成 id 后缀，保证同 code 可重新创建
        String newCode = old.getTemplateCode() + "_DEL_" + id;
        if (newCode.length() > 64) {
            newCode = newCode.substring(newCode.length() - 64);
        }
        Long userId = UserContext.getUserId();
        jdbcTemplate.update("UPDATE print_template SET deleted = 1, template_code = ?, update_by = ?, update_time = ? WHERE id = ?",
                newCode, userId, Timestamp.valueOf(LocalDateTime.now()), id);
    }

    private void clearOtherDefaults(String bizType, Integer isDefault) {
        if (isDefault != null && isDefault == 1 && StringUtils.hasText(bizType)) {
            jdbcTemplate.update("UPDATE print_template SET is_default = 0 WHERE biz_type = ? AND deleted = 0", bizType);
        }
    }

    private void normalizeDefaults(PrintTemplate t) {
        if (!StringUtils.hasText(t.getTemplateName())) {
            t.setTemplateName(t.getTemplateCode());
        }
        if (t.getBizType() != null) {
            t.setBizType(t.getBizType().trim().toUpperCase());
        }
        if (!StringUtils.hasText(t.getBizType())) {
            throw PrintException.badRequest("业务类型不能为空");
        }
        if (t.getPaperSize() == null || !List.of(PAPER_SIZES).contains(t.getPaperSize())) {
            throw PrintException.badRequest("纸张类型仅支持：" + String.join("/", PAPER_SIZES));
        }
        if (t.getOrientation() == null || !(t.getOrientation().equals("portrait") || t.getOrientation().equals("landscape"))) {
            throw PrintException.badRequest("纸张方向仅支持 portrait / landscape");
        }
        if ("CUSTOM".equals(t.getPaperSize())) {
            if (t.getWidthMm() == null || t.getHeightMm() == null || t.getWidthMm() < 20 || t.getHeightMm() < 20
                    || t.getWidthMm() > 1200 || t.getHeightMm() > 1200) {
                throw PrintException.badRequest("自定义纸张宽高需在 20~1200mm 之间");
            }
        }
        if (t.getMarginMm() == null || !t.getMarginMm().matches("^\\d{1,3}(,\\d{1,3}){3}$")) {
            throw PrintException.badRequest("页边距格式应为「上,右,下,左」，如 10,10,12,10");
        }
        if (t.getCopies() == null || t.getCopies() < 1 || t.getCopies() > 5) {
            throw PrintException.badRequest("默认联数需在 1~5 之间");
        }
        if (t.getCopyLabels() != null && t.getCopyLabels().length() > 128) {
            throw PrintException.badRequest("联次名称不能超过 128 字符");
        }
        if (t.getRemark() != null && t.getRemark().length() > 512) {
            throw PrintException.badRequest("备注不能超过 512 字符");
        }
        if (t.getIsDefault() == null) {
            t.setIsDefault(0);
        }
        if (t.getStatus() == null) {
            t.setStatus(1);
        }
    }

    private void validateForSave(PrintTemplate t) {
        if (t.getTemplateCode() == null || !CODE_PATTERN.matcher(t.getTemplateCode()).matches()) {
            throw PrintException.badRequest("模板编码需为大写字母开头的 3~64 位大写字母/数字/下划线，如 FEE_BILL_A5");
        }
        if (t.getTemplateName() != null && t.getTemplateName().length() > 128) {
            throw PrintException.badRequest("模板名称不能超过 128 字符");
        }
        PrintHtmlValidator.validate(t.getHtmlContent());
        if (t.getCssContent() != null && t.getCssContent().getBytes(java.nio.charset.StandardCharsets.UTF_8).length > PrintHtmlValidator.MAX_HTML_BYTES) {
            throw PrintException.badRequest("模板 CSS 超过 256KB 上限");
        }
    }
}
