package com.property_management.system;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * 角色管理（V9.12）：角色 CRUD + 角色菜单授权。内置角色 id=1 不可删除。
 */
@RestController
@RequestMapping("/sysRole")
public class SysRoleController {

    @Autowired
    private JdbcTemplate jdbcTemplate;

    private Map<String, Object> ok(Object data) {
        Map<String, Object> m = new HashMap<>();
        m.put("code", 200);
        m.put("msg", "success");
        m.put("data", data);
        return m;
    }

    private Map<String, Object> fail(String msg) {
        Map<String, Object> m = new HashMap<>();
        m.put("code", 500);
        m.put("msg", msg);
        m.put("data", null);
        return m;
    }

    @PostMapping("/page")
    public Map<String, Object> page(@RequestBody(required = false) Map<String, Object> body) {
        int pageNum = body == null || body.get("pageNum") == null ? 1 : ((Number) body.get("pageNum")).intValue();
        int pageSize = body == null || body.get("pageSize") == null ? 10 : ((Number) body.get("pageSize")).intValue();
        pageSize = Math.min(Math.max(pageSize, 1), 100);
        String keyword = body == null || body.get("keyword") == null ? "" : String.valueOf(body.get("keyword")).trim();
        String where = " WHERE deleted = 0";
        java.util.List<Object> args = new java.util.ArrayList<>();
        if (!keyword.isEmpty()) {
            where += " AND (role_name LIKE ? OR role_key LIKE ?)";
            args.add("%" + keyword + "%");
            args.add("%" + keyword + "%");
        }
        Integer total = jdbcTemplate.queryForObject("SELECT COUNT(*) FROM sys_role" + where, Integer.class, args.toArray());
        java.util.List<Object> pageArgs = new java.util.ArrayList<>(args);
        pageArgs.add(pageSize);
        pageArgs.add((pageNum - 1) * pageSize);
        List<Map<String, Object>> records = jdbcTemplate.queryForList(
                "SELECT id, role_name AS roleName, role_key AS roleKey, remark, create_time AS createTime "
                        + "FROM sys_role" + where + " ORDER BY id ASC LIMIT ? OFFSET ?", pageArgs.toArray());
        Map<String, Object> data = new HashMap<>();
        data.put("records", records);
        data.put("total", total == null ? 0 : total);
        data.put("current", pageNum);
        data.put("size", pageSize);
        return ok(data);
    }

    @PostMapping("/list")
    public Map<String, Object> list() {
        return ok(jdbcTemplate.queryForList(
                "SELECT id, role_name AS roleName, role_key AS roleKey FROM sys_role WHERE deleted = 0 ORDER BY id ASC"));
    }

    @PostMapping("/save")
    public Map<String, Object> save(@RequestBody Map<String, Object> body) {
        String roleName = body.get("roleName") == null ? "" : String.valueOf(body.get("roleName")).trim();
        String roleKey = body.get("roleKey") == null ? "" : String.valueOf(body.get("roleKey")).trim();
        if (roleName.isEmpty() || roleKey.isEmpty()) {
            return fail("角色名与角色标识不能为空");
        }
        Integer exists = jdbcTemplate.queryForObject(
                "SELECT COUNT(*) FROM sys_role WHERE role_key = ? AND deleted = 0", Integer.class, roleKey);
        if (exists != null && exists > 0) {
            return fail("角色标识已存在");
        }
        jdbcTemplate.update("INSERT INTO sys_role (role_name, role_key, remark) VALUES (?, ?, ?)",
                roleName, roleKey, body.get("remark") == null ? null : String.valueOf(body.get("remark")));
        Long id = jdbcTemplate.queryForObject("SELECT MAX(id) FROM sys_role", Long.class);
        return ok(id);
    }

    @PostMapping("/update")
    public Map<String, Object> update(@RequestBody Map<String, Object> body) {
        long id = ((Number) body.get("id")).longValue();
        jdbcTemplate.update("UPDATE sys_role SET role_name = ?, remark = ? WHERE id = ?",
                String.valueOf(body.get("roleName")), body.get("remark") == null ? null : String.valueOf(body.get("remark")), id);
        return ok(null);
    }

    @PostMapping("/remove")
    public Map<String, Object> remove(@RequestBody Map<String, Object> body) {
        long id = ((Number) body.get("id")).longValue();
        if (id == 1L) {
            return fail("内置超级管理员角色不可删除");
        }
        jdbcTemplate.update("UPDATE sys_role SET deleted = 1 WHERE id = ?", id);
        jdbcTemplate.update("DELETE FROM sys_role_menu WHERE role_id = ?", id);
        jdbcTemplate.update("DELETE FROM sys_user_role WHERE role_id = ?", id);
        return ok(null);
    }

    @PostMapping("/menus")
    public Map<String, Object> menus(@RequestBody Map<String, Object> body) {
        long roleId = ((Number) body.get("roleId")).longValue();
        return ok(jdbcTemplate.queryForList(
                "SELECT menu_id FROM sys_role_menu WHERE role_id = ?", Long.class, roleId));
    }

    @PostMapping("/assignMenus")
    public Map<String, Object> assignMenus(@RequestBody Map<String, Object> body) {
        long roleId = ((Number) body.get("roleId")).longValue();
        if (roleId == 1L) {
            return fail("超级管理员默认拥有全部权限，无需授权");
        }
        jdbcTemplate.update("DELETE FROM sys_role_menu WHERE role_id = ?", roleId);
        Object raw = body.get("menuIds");
        if (raw instanceof List<?> list) {
            for (Object mid : list) {
                if (mid != null) {
                    jdbcTemplate.update("INSERT INTO sys_role_menu (role_id, menu_id) VALUES (?, ?)",
                            roleId, ((Number) mid).longValue());
                }
            }
        }
        return ok(null);
    }

    // ===== V9.17 数据权限配置（列缺失时返回安全默认，不破坏既有角色管理） =====
    /** 读角色数据范围：{roleId} -> {dataScope, deptIds}；无 data_scope 列时默认 self */
    @PostMapping("/dataScope")
    public Map<String, Object> dataScope(@RequestBody Map<String, Object> body) {
        long roleId = ((Number) body.get("roleId")).longValue();
        String scope = "self";
        java.util.List<Long> deptIds = new java.util.ArrayList<>();
        try {
            java.util.List<String> rows = jdbcTemplate.queryForList(
                    "SELECT data_scope FROM sys_role WHERE id = ?", String.class, roleId);
            if (!rows.isEmpty() && rows.get(0) != null) { scope = rows.get(0); }
        } catch (Exception ignore) { /* 基线表无 data_scope 列 */ }
        try {
            deptIds = jdbcTemplate.queryForList(
                    "SELECT dept_id FROM sys_role_dept WHERE role_id = ?", Long.class, roleId);
        } catch (Exception ignore) { /* 基线库无 sys_role_dept 表 */ }
        Map<String, Object> d = new HashMap<>();
        d.put("dataScope", scope);
        d.put("deptIds", deptIds);
        return ok(d);
    }

    /** 写角色数据范围：先校验枚举，再写库；列/表缺失时返回明确提示而非 500 */
    @PostMapping("/assignDataScope")
    public Map<String, Object> assignDataScope(@RequestBody Map<String, Object> body) {
        long roleId = ((Number) body.get("roleId")).longValue();
        String scope = body.get("dataScope") == null ? "self" : String.valueOf(body.get("dataScope"));
        if (!java.util.Set.of("all", "dept", "self", "custom").contains(scope)) {
            return fail("数据范围只能是 all/dept/self/custom");
        }
        try {
            jdbcTemplate.update("UPDATE sys_role SET data_scope = ? WHERE id = ?", scope, roleId);
        } catch (Exception e) {
            return fail("当前库未配置 data_scope 列，请先执行设计文档中的 ALTER 语句");
        }
        try {
            jdbcTemplate.update("DELETE FROM sys_role_dept WHERE role_id = ?", roleId);
            Object raw = body.get("deptIds");
            if (("dept".equals(scope) || "custom".equals(scope)) && raw instanceof List<?> list) {
                for (Object did : list) {
                    if (did != null) {
                        jdbcTemplate.update("INSERT INTO sys_role_dept (role_id, dept_id) VALUES (?, ?)",
                                roleId, ((Number) did).longValue());
                    }
                }
            }
        } catch (Exception ignore) { /* sys_role_dept 表缺失时只保存范围，不阻断 */ }
        return ok(null);
    }

    /** 部门树下拉数据：有 sys_dept 表则读，没有则返回空列表（前端可退化为手输 ID） */
    @PostMapping("/dept/list")
    public Map<String, Object> deptList() {
        java.util.List<Map<String, Object>> rows = new java.util.ArrayList<>();
        try {
            rows = jdbcTemplate.queryForList(
                    "SELECT id, parent_id AS parentId, name FROM sys_dept WHERE deleted = 0 ORDER BY sort, id");
        } catch (Exception ignore) { /* 基线库无 sys_dept 表 */ }
        return ok(rows);
    }
}
