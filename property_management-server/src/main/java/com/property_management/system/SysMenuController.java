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
 * 菜单与权限点管理（V9.12）：type 1目录 2菜单 3按钮；perms 为接口权限标识。
 */
@RestController
@RequestMapping("/sysMenu")
public class SysMenuController {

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

    @PostMapping("/list")
    public Map<String, Object> list() {
        List<Map<String, Object>> rows = jdbcTemplate.queryForList(
                "SELECT id, parent_id AS parentId, name, path, component, perms, type, sort, status "
                        + "FROM sys_menu WHERE deleted = 0 ORDER BY parent_id ASC, sort ASC, id ASC");
        return ok(rows);
    }

    @PostMapping("/save")
    public Map<String, Object> save(@RequestBody Map<String, Object> body) {
        if (body.get("name") == null || String.valueOf(body.get("name")).isBlank()) {
            return fail("菜单名称不能为空");
        }
        jdbcTemplate.update(
                "INSERT INTO sys_menu (parent_id, name, path, component, perms, type, sort, status, deleted) "
                        + "VALUES (?, ?, ?, ?, ?, ?, ?, ?, 0)",
                num(body, "parentId", 0), String.valueOf(body.get("name")),
                str(body, "path"), str(body, "component"), str(body, "perms"),
                num(body, "type", 2), num(body, "sort", 0), num(body, "status", 1));
        Long id = jdbcTemplate.queryForObject("SELECT MAX(id) FROM sys_menu", Long.class);
        return ok(id);
    }

    @PostMapping("/update")
    public Map<String, Object> update(@RequestBody Map<String, Object> body) {
        long id = ((Number) body.get("id")).longValue();
        jdbcTemplate.update(
                "UPDATE sys_menu SET parent_id = ?, name = ?, path = ?, component = ?, perms = ?, "
                        + "type = ?, sort = ?, status = ? WHERE id = ?",
                num(body, "parentId", 0), String.valueOf(body.get("name")),
                str(body, "path"), str(body, "component"), str(body, "perms"),
                num(body, "type", 2), num(body, "sort", 0), num(body, "status", 1), id);
        return ok(null);
    }

    @PostMapping("/remove")
    public Map<String, Object> remove(@RequestBody Map<String, Object> body) {
        long id = ((Number) body.get("id")).longValue();
        Integer children = jdbcTemplate.queryForObject(
                "SELECT COUNT(*) FROM sys_menu WHERE parent_id = ? AND deleted = 0", Integer.class, id);
        if (children != null && children > 0) {
            return fail("请先删除子菜单");
        }
        jdbcTemplate.update("UPDATE sys_menu SET deleted = 1 WHERE id = ?", id);
        jdbcTemplate.update("DELETE FROM sys_role_menu WHERE menu_id = ?", id);
        return ok(null);
    }

    private long num(Map<String, Object> body, String key, long def) {
        Object v = body.get(key);
        return v instanceof Number n ? n.longValue() : def;
    }

    private String str(Map<String, Object> body, String key) {
        Object v = body.get(key);
        return v == null || String.valueOf(v).isBlank() ? null : String.valueOf(v);
    }
}
