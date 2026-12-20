package com.property_management.print.service;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

import java.sql.Timestamp;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * 打印日志（print_log）：每次打印/补打/下载/批量均落一条，支持按单号反查打印历史。
 * 失败也记录（result=0 + error_msg），便于排查「为什么没出票」。
 */
@Service
public class PrintLogService {

    @Autowired
    private JdbcTemplate jdbcTemplate;

    public void record(String templateCode, String bizType, Long bizId, String bizNo, String action, int copies,
                       Long batchId, String operator, String clientIp, boolean success, String errorMsg, long costMs) {
        try {
            jdbcTemplate.update(
                    "INSERT INTO print_log (template_code, biz_type, biz_id, biz_no, action, copies, batch_id, operator, client_ip, "
                            + "result, error_msg, cost_ms, create_time) VALUES (?,?,?,?,?,?,?,?,?,?,?,?,?)",
                    safe(templateCode, 64), safe(bizType, 64), bizId, safe(bizNo, 64), safe(action, 16), copies, batchId,
                    safe(operator, 64), safe(clientIp, 64), success ? 1 : 0,
                    errorMsg == null ? null : (errorMsg.length() > 500 ? errorMsg.substring(0, 500) : errorMsg),
                    (int) Math.min(Integer.MAX_VALUE, costMs), Timestamp.valueOf(LocalDateTime.now()));
        } catch (Exception e) {
            // 日志失败不影响出票
            org.slf4j.LoggerFactory.getLogger(PrintLogService.class).warn("写打印日志失败: {}", e.getMessage());
        }
    }

    /** 收据补打判定：同一业务记录已有成功打印/补打记录 */
    public boolean hasPrinted(String bizType, long bizId) {
        Integer n = jdbcTemplate.queryForObject(
                "SELECT COUNT(*) FROM print_log WHERE biz_type = ? AND biz_id = ? AND action IN ('PRINT','REPRINT','BATCH') AND result = 1",
                Integer.class, bizType, bizId);
        return n != null && n > 0;
    }

    public Map<String, Object> page(String bizNo, String templateCode, String action, String operator, String bizType,
                                    String startTime, String endTime, int pageNum, int pageSize) {
        StringBuilder where = new StringBuilder(" WHERE 1 = 1");
        List<Object> args = new ArrayList<>();
        if (StringUtils.hasText(bizNo)) {
            where.append(" AND biz_no LIKE ?");
            args.add("%" + bizNo.trim() + "%");
        }
        if (StringUtils.hasText(templateCode)) {
            where.append(" AND template_code = ?");
            args.add(templateCode.trim());
        }
        if (StringUtils.hasText(action)) {
            where.append(" AND action = ?");
            args.add(action.trim().toUpperCase());
        }
        if (StringUtils.hasText(operator)) {
            where.append(" AND operator LIKE ?");
            args.add("%" + operator.trim() + "%");
        }
        if (StringUtils.hasText(bizType)) {
            where.append(" AND biz_type = ?");
            args.add(bizType.trim().toUpperCase());
        }
        if (StringUtils.hasText(startTime)) {
            where.append(" AND create_time >= ?");
            args.add(startTime.trim());
        }
        if (StringUtils.hasText(endTime)) {
            where.append(" AND create_time <= ?");
            args.add(endTime.trim());
        }
        Integer total = jdbcTemplate.queryForObject("SELECT COUNT(*) FROM print_log" + where, Integer.class, args.toArray());
        int pn = Math.max(1, pageNum);
        int ps = Math.min(200, Math.max(1, pageSize));
        List<Object> pageArgs = new ArrayList<>(args);
        pageArgs.add(ps);
        pageArgs.add((pn - 1) * ps);
        List<Map<String, Object>> list = jdbcTemplate.queryForList(
                "SELECT id, template_code AS templateCode, biz_type AS bizType, biz_id AS bizId, biz_no AS bizNo, action, copies, "
                        + "batch_id AS batchId, operator, client_ip AS clientIp, result, error_msg AS errorMsg, cost_ms AS costMs, "
                        + "DATE_FORMAT(create_time, '%Y-%m-%d %H:%i:%s') AS createTime "
                        + "FROM print_log" + where + " ORDER BY id DESC LIMIT ? OFFSET ?", pageArgs.toArray());
        Map<String, Object> result = new LinkedHashMap<>();
        result.put("list", list);
        result.put("total", total == null ? 0 : total);
        return result;
    }

    private static String safe(String s, int max) {
        if (s == null) {
            return "";
        }
        return s.length() > max ? s.substring(0, max) : s;
    }
}
