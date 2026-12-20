package com.property_management.common.auth;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Component;

import java.sql.Timestamp;
import java.time.Instant;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

/**
 * 登录令牌存储：/auth/login 签发，AuthContextFilter 校验。
 * V6.4：签发写 sys_session 落盘，校验先查内存缓存（TTL 60s）miss 回源查库——
 * 内存加速、重启不丢；校验命中即滑动续期。登出删行删缓存。
 * V9.17 安全加固：单用户互踢（auth.kick-enabled，yml 下发默认开启，可配 false 关闭）——
 * 开启后登录顶掉先登录，旧会话标记 deleted=1 并清内存缓存，旧 token 立即失效（401 + 业务码 4011）。
 */
@Component
public class TokenStore {

    private static final long CACHE_TTL_SECONDS = 60;

    @Autowired
    private JdbcTemplate jdbcTemplate;

    /** 会话时长（小时），yml auth.session-hours 可配 */
    @Value("${auth.session-hours:24}")
    private int sessionHours;

    /** V6.4 单用户互踢开关：后登录顶掉先登录。互踢会改变行为（多端→单端），可配 auth.kick-enabled=false 关闭 */
    @Value("${auth.kick-enabled:true}")
    private boolean kickEnabled;

    private final Map<String, Entry> cache = new ConcurrentHashMap<>();
    private volatile long lastCleanupAt = 0;

    public String create(String username, String loginIp) {
        return issue(username, loginIp).token();
    }

    /** V9.17：签发会话并返回被互踢的旧会话数，登录响应用它给出「其他设备已下线」提示 */
    public TokenIssue issue(String username, String loginIp) {
        String token = UUID.randomUUID().toString().replace("-", "");
        LocalDateTime expire = LocalDateTime.now().plusHours(sessionHours);
        jdbcTemplate.update("INSERT INTO sys_session (token, username, login_ip, expire_time) VALUES (?, ?, ?, ?)",
                token, username, loginIp, Timestamp.valueOf(expire));
        cache.put(token, new Entry(username, Instant.now().plusSeconds(CACHE_TTL_SECONDS)));
        int kicked = kickPreviousSessions(username, token);
        cleanupExpiredIfDue();
        return new TokenIssue(token, kicked);
    }

    /**
     * 校验 token：返回用户名与是否被互踢顶下线。
     * kicked=true 时 username 为 null，AuthContextFilter 据此返回 401 + 业务码 4011。
     */
    public AuthState stateOf(String token) {
        Entry cached = cache.get(token);
        Instant now = Instant.now();
        if (cached != null && now.isBefore(cached.cachedUntil())) {
            return new AuthState(cached.username(), false);
        }
        // 缓存过期/未命中 → 回源查库；库里有则滑动续期并回填缓存
        var rows = jdbcTemplate.queryForList(
                "SELECT username, expire_time FROM sys_session WHERE token = ? AND deleted = 0",
                token);
        if (rows.isEmpty()) {
            cache.remove(token);
            // 被顶下线的会话保留 deleted=1 痕迹，用于区分「被踢」与「自然失效/不存在」
            Integer kicked = jdbcTemplate.queryForObject(
                    "SELECT COUNT(*) FROM sys_session WHERE token = ? AND deleted = 1", Integer.class, token);
            if (kicked != null && kicked > 0) {
                return new AuthState(null, true);
            }
            return null;
        }
        Object expireRaw = rows.get(0).get("expire_time");
        LocalDateTime expire = expireRaw instanceof java.time.LocalDateTime ldt
                ? ldt : ((Timestamp) expireRaw).toLocalDateTime();
        if (LocalDateTime.now().isAfter(expire)) {
            remove(token);
            return null;
        }
        String username = String.valueOf(rows.get(0).get("username"));
        LocalDateTime newExpire = LocalDateTime.now().plusHours(sessionHours);
        jdbcTemplate.update("UPDATE sys_session SET expire_time = ? WHERE token = ?",
                Timestamp.valueOf(newExpire), token);
        cache.put(token, new Entry(username, now.plusSeconds(CACHE_TTL_SECONDS)));
        return new AuthState(username, false);
    }

    public String usernameOf(String token) {
        AuthState state = stateOf(token);
        return state == null ? null : state.username();
    }

    /** V9.17 单用户互踢：同账号旧会话标记失效并清内存缓存；返回被踢的旧会话数 */
    private int kickPreviousSessions(String username, String newToken) {
        if (!kickEnabled) {
            return 0;
        }
        List<String> olds = jdbcTemplate.queryForList(
                "SELECT token FROM sys_session WHERE username = ? AND token <> ? AND deleted = 0",
                String.class, username, newToken);
        for (String old : olds) {
            cache.remove(old);
        }
        jdbcTemplate.update("UPDATE sys_session SET deleted = 1 WHERE username = ? AND token <> ? AND deleted = 0",
                username, newToken);
        return olds.size();
    }

    public void remove(String token) {
        cache.remove(token);
        jdbcTemplate.update("DELETE FROM sys_session WHERE token = ?", token);
    }

    /** 惰性清理过期会话：距上次清理超 1 小时才扫一次，不依赖调度器 */
    private void cleanupExpiredIfDue() {
        long now = System.currentTimeMillis();
        if (now - lastCleanupAt < 3600_000L) {
            return;
        }
        lastCleanupAt = now;
        try {
            jdbcTemplate.update("DELETE FROM sys_session WHERE expire_time < NOW()");
        } catch (Exception ignored) {
            // 清理失败不影响登录主链路，下次再试
        }
    }

    private record Entry(String username, Instant cachedUntil) {
    }

    /** 校验结果：username + 是否被互踢顶下线（401 细分错误码依据） */
    public record AuthState(String username, boolean kicked) {
    }

    /** V9.17 登录签发结果：token + 本次互踢的旧会话数 */
    public record TokenIssue(String token, int kickedSessions) {
    }
}
