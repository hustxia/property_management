package com.property_management.system;

import com.property_management.common.context.UserContext;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * 用户管理（V9.12）：口令统一 BCrypt；内置 admin 不可删除、不可改登录名。
 */
@RestController
@RequestMapping("/sysUser")
public class SysUserController {

    @Autowired
    private JdbcTemplate jdbcTemplate;

    private final BCryptPasswordEncoder bcrypt = new BCryptPasswordEncoder();

    // V6.4 安全加固：密码强度策略（新增用户/重置密码时校验；默认保守，不改配置不破坏既有流程）
    @Value("${auth.password-policy.min-length:6}")
    private int pwdMinLength;
    @Value("${auth.password-policy.require-letter-and-digit:false}")
    private boolean pwdRequireLetterDigit;
    @Value("${auth.password-policy.require-uppercase:false}")
    private boolean pwdRequireUppercase;
    @Value("${auth.password-policy.require-lowercase:false}")
    private boolean pwdRequireLowercase;
    @Value("${auth.password-policy.require-digit:false}")
    private boolean pwdRequireDigit;
    @Value("${auth.password-policy.require-special:false}")
    private boolean pwdRequireSpecial;
    @Value("${auth.password-policy.pattern:}")
    private String pwdPattern;

    /** 密码强度校验：返回违规提示，null=通过（默认 min-length=6，字母+数字与正则默认关闭） */
    private String pwdViolation(String password) {
        if (password == null || password.length() < pwdMinLength) {
            return "密码长度不能少于 " + pwdMinLength + " 位";
        }
        if (pwdRequireLetterDigit
                && (!password.matches(".*[A-Za-z].*") || !password.matches(".*[0-9].*"))) {
            return "密码必须同时包含字母和数字";
        }
        // V9.17 字符类型策略：各开关默认 false，全部关闭时行为与基线一致
        if (pwdRequireUppercase && !password.matches(".*[A-Z].*")) {
            return "密码必须包含大写字母";
        }
        if (pwdRequireLowercase && !password.matches(".*[a-z].*")) {
            return "密码必须包含小写字母";
        }
        if (pwdRequireDigit && !password.matches(".*[0-9].*")) {
            return "密码必须包含数字";
        }
        if (pwdRequireSpecial && !password.matches(".*[^A-Za-z0-9].*")) {
            return "密码必须包含特殊字符";
        }
        if (pwdPattern != null && !pwdPattern.isBlank() && !password.matches(pwdPattern)) {
            return "密码不符合安全策略要求";
        }
        return null;
    }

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
        StringBuilder where = new StringBuilder(" WHERE u.deleted = 0");
        List<Object> args = new ArrayList<>();
        if (body != null && body.get("keyword") != null && !String.valueOf(body.get("keyword")).isBlank()) {
            where.append(" AND (u.username LIKE ? OR u.nickname LIKE ?)");
            args.add("%" + body.get("keyword") + "%");
            args.add("%" + body.get("keyword") + "%");
        }
        Integer total = jdbcTemplate.queryForObject("SELECT COUNT(*) FROM sys_user u" + where,
                Integer.class, args.toArray());
        List<Object> pageArgs = new ArrayList<>(args);
        pageArgs.add(pageSize);
        pageArgs.add((pageNum - 1) * pageSize);
        List<Map<String, Object>> records = jdbcTemplate.queryForList(
                "SELECT u.id, u.username, u.nickname, u.lock_until AS lockUntil, u.create_time AS createTime, "
                        + "(SELECT GROUP_CONCAT(r.role_name) FROM sys_user_role ur JOIN sys_role r ON r.id = ur.role_id "
                        + "WHERE ur.user_id = u.id) AS roleNames "
                        + "FROM sys_user u" + where + " ORDER BY u.id ASC LIMIT ? OFFSET ?",
                pageArgs.toArray());
        Map<String, Object> data = new HashMap<>();
        data.put("records", records);
        data.put("total", total == null ? 0 : total);
        data.put("current", pageNum);
        data.put("size", pageSize);
        return ok(data);
    }

    @PostMapping("/save")
    public Map<String, Object> save(@RequestBody Map<String, Object> body) {
        String username = body.get("username") == null ? "" : String.valueOf(body.get("username")).trim();
        if (username.isEmpty()) {
            return fail("登录名不能为空");
        }
        Integer exists = jdbcTemplate.queryForObject(
                "SELECT COUNT(*) FROM sys_user WHERE username = ? AND deleted = 0", Integer.class, username);
        if (exists != null && exists > 0) {
            return fail("登录名已存在");
        }
        String password = body.get("password") == null || String.valueOf(body.get("password")).isBlank()
                ? "123456" : String.valueOf(body.get("password"));
        String pwdViolation = pwdViolation(password);
        if (pwdViolation != null) {
            return fail(pwdViolation);
        }
        String nickname = body.get("nickname") == null ? username : String.valueOf(body.get("nickname"));
        jdbcTemplate.update("INSERT INTO sys_user (username, password, password_algo, nickname) VALUES (?, ?, 'bcrypt', ?)",
                username, bcrypt.encode(password), nickname);
        Long id = jdbcTemplate.queryForObject("SELECT id FROM sys_user WHERE username = ? AND deleted = 0", Long.class, username);
        return ok(id);
    }

    @PostMapping("/update")
    public Map<String, Object> update(@RequestBody Map<String, Object> body) {
        long id = ((Number) body.get("id")).longValue();
        String nickname = body.get("nickname") == null ? null : String.valueOf(body.get("nickname"));
        jdbcTemplate.update("UPDATE sys_user SET nickname = ? WHERE id = ?", nickname, id);
        return ok(null);
    }

    @PostMapping("/remove")
    public Map<String, Object> remove(@RequestBody Map<String, Object> body) {
        long id = ((Number) body.get("id")).longValue();
        List<String> names = jdbcTemplate.queryForList("SELECT username FROM sys_user WHERE id = ?", String.class, id);
        if (!names.isEmpty() && "admin".equalsIgnoreCase(names.get(0))) {
            return fail("内置管理员不可删除");
        }
        jdbcTemplate.update("UPDATE sys_user SET deleted = 1 WHERE id = ?", id);
        jdbcTemplate.update("DELETE FROM sys_user_role WHERE user_id = ?", id);
        return ok(null);
    }

    @PostMapping("/resetPwd")
    public Map<String, Object> resetPwd(@RequestBody Map<String, Object> body) {
        long id = ((Number) body.get("id")).longValue();
        String password = body.get("password") == null || String.valueOf(body.get("password")).isBlank()
                ? "123456" : String.valueOf(body.get("password"));
        String pwdViolation = pwdViolation(password);
        if (pwdViolation != null) {
            return fail(pwdViolation);
        }
        jdbcTemplate.update("UPDATE sys_user SET password = ?, password_algo = 'bcrypt', fail_count = 0, lock_until = NULL WHERE id = ?",
                bcrypt.encode(password), id);
        return ok(null);
    }

    /** V9.17 改密：当前登录用户修改自己的密码，走同一套强度策略并校验旧密码 */
    @PostMapping("/changePwd")
    public Map<String, Object> changePwd(@RequestBody Map<String, Object> body) {
        String username = UserContext.getUsername();
        if (username == null || username.isBlank()) {
            return fail("未登录");
        }
        String oldPwd = body.get("oldPassword") == null ? "" : String.valueOf(body.get("oldPassword"));
        String newPwd = body.get("newPassword") == null ? "" : String.valueOf(body.get("newPassword"));
        String violation = pwdViolation(newPwd);
        if (violation != null) {
            return fail(violation);
        }
        List<Map<String, Object>> users = jdbcTemplate.queryForList(
                "SELECT id, password, password_algo FROM sys_user WHERE username = ? AND deleted = 0", username);
        if (users.isEmpty()) {
            return fail("用户不存在");
        }
        Map<String, Object> u = users.get(0);
        String stored = String.valueOf(u.get("password"));
        String algo = String.valueOf(u.getOrDefault("password_algo", "bcrypt"));
        boolean okOld = "bcrypt".equalsIgnoreCase(algo) ? bcrypt.matches(oldPwd, stored) : sha256(oldPwd).equalsIgnoreCase(stored);
        if (!okOld) {
            return fail("原密码不正确");
        }
        jdbcTemplate.update("UPDATE sys_user SET password = ?, password_algo = 'bcrypt' WHERE username = ?",
                bcrypt.encode(newPwd), username);
        return ok(null);
    }

    private String sha256(String text) {
        try {
            java.security.MessageDigest md = java.security.MessageDigest.getInstance("SHA-256");
            byte[] hash = md.digest(text.getBytes(java.nio.charset.StandardCharsets.UTF_8));
            StringBuilder sb = new StringBuilder();
            for (byte b : hash) { sb.append(String.format("%02x", b)); }
            return sb.toString();
        } catch (Exception e) { throw new IllegalStateException("SHA-256 不可用", e); }
    }

    @PostMapping("/roles")
    public Map<String, Object> roles(@RequestBody Map<String, Object> body) {
        long userId = ((Number) body.get("userId")).longValue();
        List<Long> roleIds = jdbcTemplate.queryForList(
                "SELECT role_id FROM sys_user_role WHERE user_id = ?", Long.class, userId);
        return ok(roleIds);
    }

    @PostMapping("/assignRoles")
    public Map<String, Object> assignRoles(@RequestBody Map<String, Object> body) {
        long userId = ((Number) body.get("userId")).longValue();
        jdbcTemplate.update("DELETE FROM sys_user_role WHERE user_id = ?", userId);
        Object raw = body.get("roleIds");
        if (raw instanceof List<?> list) {
            for (Object rid : list) {
                if (rid != null) {
                    jdbcTemplate.update("INSERT INTO sys_user_role (user_id, role_id) VALUES (?, ?)",
                            userId, ((Number) rid).longValue());
                }
            }
        }
        return ok(null);
    }
}
