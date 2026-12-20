package com.property_management.common.flow;

import com.property_management.common.context.UserContext;
import com.property_management.common.exception.BusinessException;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.regex.Pattern;

/**
 * 内置简易流实现（V2.2 语义 + V6.1 待办扩展）。
 * 安全：table_name/status_col 走白名单正则——流程定义被改出注入串也进不了 SQL。
 */
@Service
public class BuiltinFlowService implements FlowService {

    private static final Pattern IDENT = Pattern.compile("^[A-Za-z0-9_]{1,64}$");
    private static final String DRAFT = "0";
    private static final String PENDING = "1";

    @Autowired
    private JdbcTemplate jdbcTemplate;

    @Autowired
    private ObjectMapper objectMapper;

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void submit(String flowCode, Long bizId, String comment) {
        Def def = loadDef(flowCode);
        String current = currentStatus(def, bizId);
        if (!DRAFT.equals(current)) {
            throw new BusinessException(400, "只有草稿状态可以提交，当前状态：" + current);
        }
        String to = resolveSubmitTarget(def);
        move(def, bizId, current, to, "SUBMIT", comment);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void approve(String flowCode, Long bizId, String comment) {
        Def def = loadDef(flowCode);
        String current = currentStatus(def, bizId);
        Map<String, Object> node = findNode(def, current);
        if (node == null) {
            throw new BusinessException(400, "当前状态没有配置审批节点：" + current);
        }
        checkRole(node);
        String to = str(node.get("to"));
        if (!StringUtils.hasText(to)) {
            throw new BusinessException(400, "流程节点缺少目标状态，请检查流程定义");
        }
        move(def, bizId, current, to, "APPROVE", comment);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void reject(String flowCode, Long bizId, String comment) {
        Def def = loadDef(flowCode);
        String current = currentStatus(def, bizId);
        Map<String, Object> node = findNode(def, current);
        if (node == null) {
            throw new BusinessException(400, "当前状态没有配置审批节点：" + current);
        }
        checkRole(node);
        String to = str(node.get("rejectTo"));
        if (!StringUtils.hasText(to)) {
            to = DRAFT;
        }
        move(def, bizId, current, to, "REJECT", comment);
    }

    @Override
    public List<FlowRecord> records(String flowCode, Long bizId) {
        if (!StringUtils.hasText(flowCode) || bizId == null) {
            return List.of();
        }
        return jdbcTemplate.query(
                "SELECT id, flow_code, biz_table, biz_id, from_status, to_status, action, comment, "
                        + "oper_user_id, oper_name, oper_time FROM sys_flow_task "
                        + "WHERE flow_code = ? AND biz_id = ? ORDER BY oper_time, id",
                (rs, i) -> {
                    FlowRecord vo = new FlowRecord();
                    vo.setId(rs.getLong("id"));
                    vo.setFlowCode(rs.getString("flow_code"));
                    vo.setBizTable(rs.getString("biz_table"));
                    vo.setBizId(rs.getLong("biz_id"));
                    vo.setFromStatus(rs.getString("from_status"));
                    vo.setToStatus(rs.getString("to_status"));
                    vo.setAction(rs.getString("action"));
                    vo.setComment(rs.getString("comment"));
                    long uid = rs.getLong("oper_user_id");
                    vo.setOperUserId(rs.wasNull() ? null : uid);
                    vo.setOperName(rs.getString("oper_name"));
                    if (rs.getTimestamp("oper_time") != null) {
                        vo.setOperTime(rs.getTimestamp("oper_time").toLocalDateTime());
                    }
                    return vo;
                }, flowCode, bizId);
    }

    @Override
    public Map<String, Object> state(String flowCode, Long bizId) {
        Def def = loadDef(flowCode);
        Map<String, Object> data = new LinkedHashMap<>();
        data.put("flowCode", def.code);
        data.put("flowName", def.name);
        String current = bizId == null ? DRAFT : currentStatus(def, bizId);
        data.put("status", current);
        data.put("nodes", def.nodes);
        List<String> actions = new ArrayList<>();
        if (DRAFT.equals(current)) {
            actions.add("SUBMIT");
        } else {
            Map<String, Object> node = findNode(def, current);
            if (node != null && StringUtils.hasText(str(node.get("to"))) && roleMatched(node)) {
                actions.add("APPROVE");
                actions.add("REJECT");
            }
        }
        data.put("nodeStatuses", nodeStatuses(def, current, bizId));
        data.put("actions", actions);
        return data;
    }

    /** 我的待办：当前状态停在审批节点的单据（审批动作已按角色校验，此处为便利列表，不做角色过滤） */
    @Override
    public List<Map<String, Object>> todo() {
        List<Map<String, Object>> result = new ArrayList<>();
        for (Def def : allDefs()) {
            for (Map<String, Object> node : def.nodes) {
                String from = str(node.get("from"));
                if (!StringUtils.hasText(str(node.get("roleCode"))) || !StringUtils.hasText(from)) {
                    continue;
                }
                result.addAll(jdbcTemplate.queryForList(
                        "SELECT id AS bizId, '" + def.code + "' AS flowCode, '" + def.name
                                + "' AS flowName, '" + from + "' AS nodeName FROM " + def.tableName
                                + " WHERE " + def.statusCol + " = ? ORDER BY id DESC LIMIT 200", from));
            }
        }
        return result;
    }

    /** 我的已办：sys_flow_task 里我操作过的流水 */
    @Override
    public List<Map<String, Object>> done() {
        return jdbcTemplate.queryForList(
                "SELECT flow_code AS flowCode, biz_table AS bizTable, biz_id AS bizId, "
                        + "action, comment, oper_time AS operTime FROM sys_flow_task "
                        + "WHERE oper_user_id = ? ORDER BY oper_time DESC LIMIT 200",
                UserContext.getUserId());
    }

    @Override
    public Map<String, Object> taskDetail(String taskId) {
        // 内置流没有独立任务域：taskId 约定为 flowCode:bizId（前端从待办行拼出来）
        int idx = taskId == null ? -1 : taskId.indexOf(':');
        if (idx <= 0) {
            throw new BusinessException(400, "任务标识非法，期待 flowCode:bizId");
        }
        String flowCode = taskId.substring(0, idx);
        Long bizId = Long.valueOf(taskId.substring(idx + 1));
        Def def = loadDef(flowCode);
        Map<String, Object> data = new LinkedHashMap<>();
        data.put("flowCode", flowCode);
        data.put("bizId", bizId);
        data.put("bizTable", def.tableName);
        data.put("state", state(flowCode, bizId));
        data.put("records", records(flowCode, bizId));
        return data;
    }

    private void move(Def def, Long bizId, String from, String to, String action, String comment) {
        int n = jdbcTemplate.update("UPDATE " + def.tableName + " SET " + def.statusCol
                + " = ? WHERE id = ?", to, bizId);
        if (n == 0) {
            throw new BusinessException(404, "单据不存在：" + bizId);
        }
        String operName = UserContext.getUsername();
        jdbcTemplate.update(
                "INSERT INTO sys_flow_task(flow_code, biz_table, biz_id, from_status, to_status, action, "
                        + "comment, oper_user_id, oper_name) VALUES(?, ?, ?, ?, ?, ?, ?, ?, ?)",
                def.code, def.tableName, bizId, from, to, action, comment,
                UserContext.getUserId(), StringUtils.hasText(operName) ? operName : "system");
    }

    private String resolveSubmitTarget(Def def) {
        Map<String, Object> node = findNode(def, DRAFT);
        if (node != null && StringUtils.hasText(str(node.get("to")))) {
            return str(node.get("to"));
        }
        return PENDING;
    }

    private Map<String, Object> findNode(Def def, String from) {
        for (Map<String, Object> node : def.nodes) {
            if (from.equals(str(node.get("from")))) {
                return node;
            }
        }
        return null;
    }

    // V9.2 修正（核心风险 #4）：原实现空方法 + roleMatched 恒 true，节点配了 roleCode 也不校验，
    // 审批角色等于「恒放行」。基座已生成完整角色体系（sys_role / sys_user_role），此处按 roleCode 实查当前用户角色。
    private void checkRole(Map<String, Object> node) {
        if (!roleMatched(node)) {
            throw new BusinessException(403, "当前用户无该节点的审批角色：" + str(node.get("roleCode")));
        }
    }

    private boolean roleMatched(Map<String, Object> node) {
        String roleCode = str(node.get("roleCode"));
        if (!StringUtils.hasText(roleCode)) {
            return true; // 节点未配角色 → 不限
        }
        Long userId = UserContext.getUserId();
        if (userId == null) {
            return false; // 未登录（过滤器已拦截，防御性）
        }
        if (isSuperUser(userId)) {
            return true; // 超管直通
        }
        Integer cnt = jdbcTemplate.queryForObject(
                "SELECT COUNT(*) FROM sys_user_role ur JOIN sys_role r ON r.id = ur.role_id "
                        + "WHERE ur.user_id = ? AND r.role_key = ? AND r.deleted = 0",
                Integer.class, userId, roleCode);
        return cnt != null && cnt > 0;
    }

    /** 当前用户是否超管（基座内置角色 role_key：admin / super_admin） */
    private boolean isSuperUser(Long userId) {
        Integer cnt = jdbcTemplate.queryForObject(
                "SELECT COUNT(*) FROM sys_user_role ur JOIN sys_role r ON r.id = ur.role_id "
                        + "WHERE ur.user_id = ? AND r.role_key IN ('admin', 'super_admin') "
                        + "AND r.deleted = 0",
                Integer.class, userId);
        return cnt != null && cnt > 0;
    }

    private String currentStatus(Def def, Long bizId) {
        List<String> list = jdbcTemplate.queryForList(
                "SELECT " + def.statusCol + " FROM " + def.tableName + " WHERE id = ?",
                String.class, bizId);
        if (list.isEmpty()) {
            throw new BusinessException(404, "单据不存在：" + bizId);
        }
        return list.get(0) == null ? DRAFT : list.get(0);
    }

    private List<Def> allDefs() {
        List<Map<String, Object>> rows = jdbcTemplate.queryForList(
                "SELECT flow_code, flow_name, table_name, status_col, nodes FROM sys_flow_def "
                        + "WHERE deleted = 0 AND enabled = 1");
        List<Def> defs = new ArrayList<>();
        for (Map<String, Object> r : rows) {
            try {
                defs.add(toDef(r));
            } catch (Exception ignore) {
                // 单条定义坏了不拖垮整个待办列表
            }
        }
        return defs;
    }

    private Def loadDef(String flowCode) {
        if (!StringUtils.hasText(flowCode)) {
            throw new BusinessException(400, "流程编码不能为空");
        }
        List<Map<String, Object>> rows = jdbcTemplate.queryForList(
                "SELECT flow_code, flow_name, table_name, status_col, nodes, enabled "
                        + "FROM sys_flow_def WHERE flow_code = ? AND deleted = 0", flowCode.trim());
        if (rows.isEmpty()) {
            throw new BusinessException(404, "流程不存在：" + flowCode);
        }
        Def def = toDef(rows.get(0));
        Object enabled = rows.get(0).get("enabled");
        if (enabled != null && ((Number) enabled).intValue() != 1) {
            throw new BusinessException(400, "流程已停用：" + flowCode);
        }
        return def;
    }

    private Def toDef(Map<String, Object> r) {
        Def def = new Def();
        def.code = str(r.get("flow_code"));
        def.name = str(r.get("flow_name"));
        def.tableName = str(r.get("table_name"));
        def.statusCol = str(r.get("status_col"));
        if (!IDENT.matcher(def.tableName).matches()) {
            throw new BusinessException(400, "流程绑定的表名非法：" + def.tableName);
        }
        if (!IDENT.matcher(def.statusCol).matches()) {
            throw new BusinessException(400, "流程绑定的状态列非法：" + def.statusCol);
        }
        def.nodes = parseNodes(str(r.get("nodes")));
        return def;
    }

    private List<Map<String, Object>> parseNodes(String json) {
        if (!StringUtils.hasText(json)) {
            return List.of();
        }
        try {
            List<Map<String, Object>> list = objectMapper.readValue(json, new TypeReference<>() {
            });
            return list == null ? List.of() : list;
        } catch (Exception e) {
            throw new BusinessException(400, "流程节点 JSON 解析失败：" + e.getMessage());
        }
    }

    private static String str(Object o) {
        return o == null ? "" : String.valueOf(o).trim();
    }

    private static final class Def {
        String code;
        String name;
        String tableName;
        String statusCol;
        List<Map<String, Object>> nodes = List.of();
    }
    /** V9.17 节点进度：DONE/CURRENT/DELEGATED/REJECTED/PENDING，供前端 SVG 进度图消费 */
    private List<Map<String, Object>> nodeStatuses(Def def, String current, Long bizId) {
        List<Map<String, Object>> result = new ArrayList<>();
        if (bizId == null) {
            return result;
        }
        int idx = 0;
        for (Map<String, Object> node : def.nodes) {
            idx++;
            String from = str(node.get("from"));
            String to = str(node.get("to"));
            if (!StringUtils.hasText(from) && !StringUtils.hasText(to)) {
                continue;
            }
            Map<String, Object> row = new LinkedHashMap<>();
            row.put("nodeKey", from + "_" + to);
            String nodeName = str(node.get("nodeName"));
            row.put("nodeName", StringUtils.hasText(nodeName) ? nodeName : from + "->" + to);
            row.put("order", idx);
            String status = "PENDING";
            Integer done = jdbcTemplate.queryForObject(
                    "SELECT COUNT(1) FROM sys_flow_task WHERE flow_code=? AND biz_id=? AND to_status=? "
                            + "AND action IN ('SUBMIT','APPROVE','COUNTERSIGN_RESULT')",
                    Integer.class, def.code, bizId, from);
            Integer rejected = jdbcTemplate.queryForObject(
                    "SELECT COUNT(1) FROM sys_flow_task WHERE flow_code=? AND biz_id=? AND from_status=? AND action='REJECT'",
                    Integer.class, def.code, bizId, from);
            Integer delegated = jdbcTemplate.queryForObject(
                    "SELECT COUNT(1) FROM sys_flow_task WHERE flow_code=? AND biz_id=? AND from_status=? AND action='DELEGATE'",
                    Integer.class, def.code, bizId, from);
            if (from.equals(current)) {
                status = "CURRENT";
            } else if (rejected != null && rejected > 0) {
                status = "REJECTED";
            } else if (delegated != null && delegated > 0) {
                status = "DELEGATED";
            } else if (done != null && done > 0) {
                status = "DONE";
            }
            row.put("status", status);
            List<Map<String, Object>> last = jdbcTemplate.queryForList(
                    "SELECT oper_name, oper_time FROM sys_flow_task WHERE flow_code=? AND biz_id=? AND from_status=? "
                            + "ORDER BY oper_time DESC, id DESC LIMIT 1", def.code, bizId, from);
            if (!last.isEmpty()) {
                row.put("assigneeName", last.get(0).get("oper_name"));
                Object time = last.get(0).get("oper_time");
                row.put("finishTime", time == null ? null : String.valueOf(time));
            }
            result.add(row);
        }
        return result;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void countersign(String flowCode, Long bizId, List<Map<String, Object>> approvers,
                            String mode, String comment, boolean approved) {
        Def def = loadDef(flowCode);
        String current = currentStatus(def, bizId);
        Map<String, Object> node = findNode(def, current);
        if (node == null) {
            throw new BusinessException(400, "当前状态没有可会签的节点：" + current);
        }
        String modeNorm = StringUtils.hasText(mode) ? mode.trim().toUpperCase() : "ALL";
        if (!List.of("ALL", "ANY", "VETO").contains(modeNorm)) {
            throw new BusinessException(400, "会签模式非法：" + modeNorm);
        }
        List<Map<String, Object>> voters = approvers;
        if (voters == null || voters.isEmpty()) {
            Map<String, Object> self = new LinkedHashMap<>();
            self.put("userId", UserContext.getUserId());
            self.put("userName", UserContext.getUsername());
            voters = List.of(self);
        }
        for (Map<String, Object> voter : voters) {
            Object uidObj = voter == null ? null : voter.get("userId");
            Long uid = uidObj == null ? UserContext.getUserId() : Long.valueOf(String.valueOf(uidObj));
            String uname = voter == null ? "" : str(voter.get("userName"));
            jdbcTemplate.update(
                    "INSERT INTO sys_flow_task(flow_code, biz_table, biz_id, from_status, to_status, action, "
                            + "comment, oper_user_id, oper_name) VALUES(?,?,?,?,?,?,?,?,?)",
                    def.code, def.tableName, bizId, current, current,
                    approved ? "COUNTERSIGN_AGREE" : "COUNTERSIGN_REJECT",
                    "会签" + (approved ? "同意" : "反对") + (StringUtils.hasText(comment) ? "：" + comment : ""),
                    uid, StringUtils.hasText(uname) ? uname
                            : (UserContext.getUsername() == null ? "system" : UserContext.getUsername()));
        }
        Integer agree = jdbcTemplate.queryForObject(
                "SELECT COUNT(1) FROM sys_flow_task WHERE flow_code=? AND biz_id=? AND from_status=? AND action='COUNTERSIGN_AGREE'",
                Integer.class, def.code, bizId, current);
        Integer reject = jdbcTemplate.queryForObject(
                "SELECT COUNT(1) FROM sys_flow_task WHERE flow_code=? AND biz_id=? AND from_status=? AND action='COUNTERSIGN_REJECT'",
                Integer.class, def.code, bizId, current);
        int agreeN = agree == null ? 0 : agree;
        int rejectN = reject == null ? 0 : reject;
        int expected = voters.size();
        Object configured = node.get("approvers");
        if (configured instanceof List<?> cfg && !cfg.isEmpty()) {
            expected = cfg.size();
        }
        boolean pass;
        if ("ANY".equals(modeNorm)) {
            pass = agreeN >= 1;
            if (!pass) {
                return;
            }
        } else {
            pass = rejectN == 0 && agreeN >= expected;
        }
        if (pass) {
            String to = str(node.get("to"));
            move(def, bizId, current, StringUtils.hasText(to) ? to : PENDING, "COUNTERSIGN_RESULT", comment);
        } else {
            String back = StringUtils.hasText(str(node.get("rejectTo"))) ? str(node.get("rejectTo")) : DRAFT;
            move(def, bizId, current, back, "COUNTERSIGN_RESULT", comment);
        }
    }

    @Override
    public List<Map<String, Object>> countersignOpinions(String flowCode, Long bizId, String nodeName) {
        if (!StringUtils.hasText(flowCode) || bizId == null) {
            return List.of();
        }
        String sql = "SELECT oper_user_id, oper_name, action, comment, oper_time FROM sys_flow_task "
                + "WHERE flow_code=? AND biz_id=? AND action LIKE 'COUNTERSIGN%'";
        Object[] args;
        if (StringUtils.hasText(nodeName)) {
            sql += " AND from_status=?";
            args = new Object[]{flowCode, bizId, nodeName};
        } else {
            args = new Object[]{flowCode, bizId};
        }
        sql += " ORDER BY oper_time, id";
        List<Map<String, Object>> rows = jdbcTemplate.queryForList(sql, args);
        List<Map<String, Object>> result = new ArrayList<>();
        for (Map<String, Object> row : rows) {
            Map<String, Object> vo = new LinkedHashMap<>();
            vo.put("assigneeId", row.get("oper_user_id"));
            vo.put("assigneeName", row.get("oper_name"));
            vo.put("result", "COUNTERSIGN_REJECT".equals(row.get("action")) ? "反对" : "同意");
            vo.put("comment", row.get("comment"));
            vo.put("handleTime", String.valueOf(row.get("oper_time")));
            result.add(vo);
        }
        return result;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void delegate(String flowCode, Long bizId, Long toUserId, String toUserName, String reason) {
        if (toUserId == null || toUserId <= 0) {
            throw new BusinessException(400, "目标审批人ID不能为空");
        }
        Def def = loadDef(flowCode);
        String current = currentStatus(def, bizId);
        if (DRAFT.equals(current)) {
            throw new BusinessException(400, "草稿状态无需委派");
        }
        String operName = UserContext.getUsername();
        String note = "委派给 " + toUserId + (StringUtils.hasText(toUserName) ? "(" + toUserName + ")" : "")
                + (StringUtils.hasText(reason) ? "；原因：" + reason : "");
        jdbcTemplate.update(
                "INSERT INTO sys_flow_task(flow_code, biz_table, biz_id, from_status, to_status, action, "
                        + "comment, oper_user_id, oper_name) VALUES(?,?,?,?,?,?,?,?,?)",
                def.code, def.tableName, bizId, current, String.valueOf(toUserId), "DELEGATE", note,
                UserContext.getUserId(), StringUtils.hasText(operName) ? operName : "system");
        jdbcTemplate.update(
                "INSERT INTO sys_flow_task(flow_code, biz_table, biz_id, from_status, to_status, action, "
                        + "comment, oper_user_id, oper_name) VALUES(?,?,?,?,?,?,?,?,?)",
                def.code, def.tableName, bizId, current, current, "DELEGATE_ASSIGN", "接收委派：" + note,
                toUserId, StringUtils.hasText(toUserName) ? toUserName : String.valueOf(toUserId));
    }

    @Override
    public Map<String, Object> validateDef(String defJson) {
        Map<String, Object> result = new LinkedHashMap<>();
        List<String> errors = new ArrayList<>();
        List<Map<String, Object>> normalized = new ArrayList<>();
        try {
            Map<String, Object> def = objectMapper.readValue(defJson, new TypeReference<>() {});
            String flowCode = str(def.get("flowCode"));
            if (!flowCode.matches("[A-Za-z0-9_]{1,64}")) {
                errors.add("flowCode 只能含字母数字下划线，长度 1-64");
            }
            String tableName = str(def.get("tableName"));
            if (!IDENT.matcher(tableName).matches()) {
                errors.add("tableName 非法（白名单 [A-Za-z0-9_]）");
            }
            String statusCol = str(def.get("statusCol"));
            if (StringUtils.hasText(statusCol) && !IDENT.matcher(statusCol).matches()) {
                errors.add("statusCol 非法（白名单 [A-Za-z0-9_]）");
            }
            Object nodesObj = def.get("nodes");
            if (!(nodesObj instanceof List<?> nodes)) {
                errors.add("nodes 必须是数组");
            } else {
                int i = 0;
                for (Object o : nodes) {
                    i++;
                    if (!(o instanceof Map<?, ?> raw)) {
                        errors.add("第 " + i + " 个节点不是对象");
                        continue;
                    }
                    Map<String, Object> node = new LinkedHashMap<>();
                    for (Map.Entry<?, ?> e : raw.entrySet()) {
                        node.put(String.valueOf(e.getKey()), e.getValue());
                    }
                    String from = str(node.get("from"));
                    String to = str(node.get("to"));
                    if (!StringUtils.hasText(from) || !StringUtils.hasText(to)) {
                        errors.add("第 " + i + " 个节点缺少 from/to");
                    }
                    String mode = str(node.get("countersignMode"));
                    if (StringUtils.hasText(mode) && !List.of("SINGLE", "ALL", "ANY", "VETO").contains(mode)) {
                        errors.add("第 " + i + " 个节点会签模式非法：" + mode);
                    }
                    Object approversObj = node.get("approvers");
                    if (approversObj instanceof List<?> list) {
                        for (Object a : list) {
                            if (!(a instanceof Number)) {
                                errors.add("第 " + i + " 个节点 approvers 必须是数字ID数组");
                                break;
                            }
                        }
                    }
                    node.put("from", from);
                    node.put("to", to);
                    normalized.add(node);
                }
            }
        } catch (Exception e) {
            errors.add("流程定义 JSON 解析失败：" + e.getMessage());
        }
        result.put("valid", errors.isEmpty());
        result.put("errors", errors);
        result.put("normalized", normalized);
        return result;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void saveDef(String defJson) {
        Map<String, Object> check = validateDef(defJson);
        if (!Boolean.TRUE.equals(check.get("valid"))) {
            List<?> errors = (List<?>) check.get("errors");
            throw new BusinessException(400, "流程定义非法：" + (errors.isEmpty() ? "未知错误" : errors.get(0)));
        }
        Map<String, Object> def;
        String nodesJson;
        try {
            def = objectMapper.readValue(defJson, new TypeReference<>() {});
            nodesJson = objectMapper.writeValueAsString(check.get("normalized"));
        } catch (Exception e) {
            throw new BusinessException(400, "流程定义序列化失败：" + e.getMessage());
        }
        String flowCode = str(def.get("flowCode"));
        String flowName = StringUtils.hasText(str(def.get("flowName"))) ? str(def.get("flowName")) : flowCode;
        String tableName = str(def.get("tableName"));
        String statusCol = StringUtils.hasText(str(def.get("statusCol"))) ? str(def.get("statusCol")) : "status";
        int updated = jdbcTemplate.update(
                "UPDATE sys_flow_def SET flow_name=?, table_name=?, status_col=?, nodes=?, update_time=NOW() "
                        + "WHERE flow_code=? AND deleted=0", flowName, tableName, statusCol, nodesJson, flowCode);
        if (updated == 0) {
            jdbcTemplate.update(
                    "INSERT INTO sys_flow_def(id, flow_code, flow_name, table_name, status_col, nodes, enabled) "
                            + "VALUES(?,?,?,?,?,?,1)",
                    System.currentTimeMillis() * 1000 % 1_000_000_000_000L, flowCode, flowName,
                    tableName, statusCol, nodesJson);
        }
    }
}
