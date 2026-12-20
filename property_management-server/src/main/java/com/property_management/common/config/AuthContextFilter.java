package com.property_management.common.config;

import com.property_management.common.auth.PermissionChecker;
import com.property_management.common.auth.TokenStore;
import com.property_management.common.context.UserContext;
import com.property_management.common.result.Result;
import com.property_management.common.result.ResultCode;
import com.fasterxml.jackson.databind.ObjectMapper;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.Ordered;
import org.springframework.core.annotation.Order;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Component;
import org.springframework.util.StringUtils;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

/**
 * 登录上下文填充 + 两级鉴权拦截。
 *
 * <p>V6.4 权限闭环：第一级登录校验（token 有效性，401）；
 * 第二级接口权限点校验（{@link PermissionChecker}，无权 403）——
 * 结束「前端 v-hasPermi 藏按钮、后端裸奔」的历史。
 */
@Component
@Order(Ordered.HIGHEST_PRECEDENCE + 10)
public class AuthContextFilter extends OncePerRequestFilter {

    private static final String BEARER_PREFIX = "Bearer ";

    @Autowired
    private TokenStore tokenStore;

    @Autowired
    private PermissionChecker permissionChecker;

    @Autowired
    private org.springframework.jdbc.core.JdbcTemplate jdbcTemplate;

    /** 无需 token 即可访问的路径前缀 */
    private static final List<String> WHITE_LIST = List.of(
            "/auth/login",
            "/auth/demo-login",
            "/auth/captcha",
            "/health",
            "/actuator",
            "/v3/api-docs",
            "/swagger-ui",
            "/swagger-resources",
            "/error",
            "/img",
            "/system/dict",
            "/shop"
    );

    private final ObjectMapper objectMapper = new ObjectMapper();

    // V9.17 接口限流：按 IP+接口路径的固定窗口计数，默认关闭；零第三方依赖
    @Value("${auth.api-rate-limit.enabled:false}")
    private boolean apiRateLimitEnabled;
    @Value("${auth.api-rate-limit.max-requests:120}")
    private int apiRateMaxRequests;
    @Value("${auth.api-rate-limit.window-seconds:60}")
    private long apiRateWindowSeconds;
    // 外部化扩展点：业务方提供 RateLimitCounter bean（如 Redis 后端）即自动接管；缺省内存实现
    @Autowired(required = false)
    private RateLimitCounter rateLimitCounter;
    private final RateLimitCounter defaultCounter = new InMemoryRateLimitCounter();

    @Override
    protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response,
                                    FilterChain filterChain) throws ServletException, IOException {
        // CORS 预检不带 Authorization，必须放行
        if ("OPTIONS".equalsIgnoreCase(request.getMethod())) {
            filterChain.doFilter(request, response);
            return;
        }

        // V9.17 接口限流（默认关闭）：按 IP+接口路径计数，超限返回 429 + Retry-After
        if (apiRateLimitEnabled) {
            String rateKey = clientIp(request) + "|" + request.getMethod() + " " + request.getRequestURI();
            long wait = tryAcquire(rateKey);
            if (wait > 0) {
                writeTooManyRequests(response, wait);
                return;
            }
        }

        String authorization = request.getHeader("Authorization");
        boolean hasToken = StringUtils.hasText(authorization) && authorization.startsWith(BEARER_PREFIX);

        if (hasToken) {
            String token = authorization.substring(BEARER_PREFIX.length());
            // 第一级：登录校验（过期/登出即 401；被互踢顶下线返回业务码 4011）
            TokenStore.AuthState state = tokenStore.stateOf(token);
            if (state == null) {
                writeUnauthorized(response, "登录状态已失效，请重新登录");
                return;
            }
            if (state.kicked()) {
                writeKicked(response);
                return;
            }
            String username = state.username();
            // 第二级：接口权限点校验（V6.4 fail-closed：映射缺失读放行写拒绝）
            if (!permissionChecker.check(request, username)) {
                writeForbidden(response, "无该操作权限");
                return;
            }
            UserContext.setUsername(username);
            // 注入 user id：流程审批角色校验、审计 create_by 依赖它；查不到不阻断登录
            try {
                java.util.List<Long> ids = jdbcTemplate.queryForList(
                        "SELECT id FROM sys_user WHERE username = ? AND deleted = 0", Long.class, username);
                if (!ids.isEmpty()) {
                    UserContext.setUserId(ids.get(0));
                    // V9.17 数据权限：加载用户的数据范围与部门（表/列缺失时降级 self，不阻断登录）
                    loadDataScope(ids.get(0));
                }
            } catch (Exception ignore) { /* 用户表未就绪时不阻断 */ }
            try {
                filterChain.doFilter(request, response);
            } finally {
                UserContext.clear();
            }
            return;
        }

        if (isWhiteListed(request)) {
            filterChain.doFilter(request, response);
            return;
        }
        writeUnauthorized(response, "未登录或缺少访问令牌");
    }

    private boolean isWhiteListed(HttpServletRequest request) {
        String path = request.getRequestURI();
        String contextPath = request.getContextPath();
        if (StringUtils.hasText(contextPath) && path.startsWith(contextPath)) {
            path = path.substring(contextPath.length());
        }
        for (String prefix : WHITE_LIST) {
            if (path.equals(prefix) || path.startsWith(prefix + "/")) {
                return true;
            }
        }
        return false;
    }

    private void writeUnauthorized(HttpServletResponse response, String msg) throws IOException {
        response.setStatus(HttpServletResponse.SC_UNAUTHORIZED);
        response.setCharacterEncoding(StandardCharsets.UTF_8.name());
        response.setContentType(MediaType.APPLICATION_JSON_VALUE);
        Result<Void> body = Result.fail(ResultCode.UNAUTHORIZED.getCode(), msg);
        response.getWriter().write(objectMapper.writeValueAsString(body));
    }

    /**
     * V6.4 单用户互踢：旧 token 被后登录顶下线。
     * HTTP 401 + 业务码 4011（区别于普通失效 401），前端据此提示「账号已在其他设备登录」。
     */
    private void writeKicked(HttpServletResponse response) throws IOException {
        response.setStatus(HttpServletResponse.SC_UNAUTHORIZED);
        response.setCharacterEncoding(StandardCharsets.UTF_8.name());
        response.setContentType(MediaType.APPLICATION_JSON_VALUE);
        Result<Void> body = Result.fail(4011, "账号已在其他设备登录，当前会话已下线");
        response.getWriter().write(objectMapper.writeValueAsString(body));
    }

    private void writeForbidden(HttpServletResponse response, String msg) throws IOException {
        response.setStatus(HttpServletResponse.SC_FORBIDDEN);
        response.setCharacterEncoding(StandardCharsets.UTF_8.name());
        response.setContentType(MediaType.APPLICATION_JSON_VALUE);
        Result<Void> body = Result.fail(ResultCode.FORBIDDEN.getCode(), msg);
        response.getWriter().write(objectMapper.writeValueAsString(body));
    }

    /** V9.17 限流：委托计数器（默认内存，可被外部化实现覆盖）；放行 0，超限返回剩余秒数 */
    private long tryAcquire(String key) {
        RateLimitCounter counter = rateLimitCounter == null ? defaultCounter : rateLimitCounter;
        return counter.tryAcquire(key, apiRateMaxRequests, apiRateWindowSeconds);
    }

    private void writeTooManyRequests(HttpServletResponse response, long retryAfterSeconds) throws IOException {
        response.setStatus(429);
        response.setHeader("Retry-After", String.valueOf(retryAfterSeconds));
        response.setCharacterEncoding(StandardCharsets.UTF_8.name());
        response.setContentType(MediaType.APPLICATION_JSON_VALUE);
        Result<Void> body = Result.fail(429, "请求过于频繁，请 " + retryAfterSeconds + " 秒后再试");
        response.getWriter().write(objectMapper.writeValueAsString(body));
    }

    private String clientIp(HttpServletRequest request) {
        String forwarded = request.getHeader("X-Forwarded-For");
        if (forwarded != null && !forwarded.isBlank()) {
            return forwarded.split(",")[0].trim();
        }
        return request.getRemoteAddr();
    }

    /**
     * V9.17 数据权限加载：角色 data_scope（多角色取最宽 all>dept>custom>self）+ 用户 dept_id。
     * custom 时再读 sys_role_dept 的多部门 ID 写入 UserContext；缺表/空列表降级 self。
     * 产物基线表无这两列，查询失败即降级 self（最小权限、不破坏既有行为）；
     * 业务方按设计文档 ALTER 加列后自动生效。
     */
    private void loadDataScope(long userId) {
        try {
            java.util.List<String> scopes = jdbcTemplate.queryForList(
                    "SELECT r.data_scope FROM sys_role r JOIN sys_user_role ur ON ur.role_id = r.id "
                            + "WHERE ur.user_id = ? AND r.deleted = 0", String.class, userId);
            UserContext.setDataScope(widest(scopes));
        } catch (Exception e) {
            UserContext.setDataScope("self");
        }
        try {
            java.util.List<Long> depts = jdbcTemplate.queryForList(
                    "SELECT dept_id FROM sys_user WHERE id = ?", Long.class, userId);
            if (!depts.isEmpty()) {
                UserContext.setDeptId(depts.get(0));
            }
        } catch (Exception ignore) { /* 无 dept_id 列时按本人过滤，已在 self 范围内 */ }
        // V9.17 custom：加载角色配置的多部门 ID；缺表/空列表一律回落 self（最小权限）
        if ("custom".equals(UserContext.getDataScope())) {
            try {
                java.util.List<Long> ids = jdbcTemplate.queryForList(
                        "SELECT rd.dept_id FROM sys_role_dept rd "
                        + "JOIN sys_role r ON r.id = rd.role_id AND r.data_scope = 'custom' AND r.deleted = 0 "
                        + "JOIN sys_user_role ur ON ur.role_id = r.id WHERE ur.user_id = ?",
                        Long.class, userId);
                java.util.List<Long> safe = new java.util.ArrayList<>();
                for (Long id : ids) {
                    if (id != null && id > 0 && !safe.contains(id)) {
                        safe.add(id);
                    }
                }
                if (safe.isEmpty()) {
                    UserContext.setDataScope("self");
                } else {
                    UserContext.setDeptIds(safe);
                }
            } catch (Exception e) {
                UserContext.setDataScope("self");
            }
        }
    }

    private String widest(java.util.List<String> scopes) {
        if (scopes.contains("all")) {
            return "all";
        }
        if (scopes.contains("dept")) {
            return "dept";
        }
        if (scopes.contains("custom")) {
            return "custom";
        }
        return "self";
    }

    /**
     * 限流计数器扩展点。生成器产物零第三方依赖：默认实现是单实例内存固定窗口；
     * 多实例部署时业务方可提供实现本接口的 bean（如基于 RedisTemplate 的后端）自动接管。
     * 具体 Redis 接入方式见生成物 application.yml 中 auth.api-rate-limit 段的注释。
     */
    public interface RateLimitCounter {
        /** 放行返回 0；超限返回距窗口重置的秒数（>=1） */
        long tryAcquire(String key, int maxRequests, long windowSeconds);
    }

    /** 默认内存实现：固定窗口；单实例可用，多实例需外部化 */
    public static class InMemoryRateLimitCounter implements RateLimitCounter {
        private final Map<String, RateWindow> apiRateWindows = new ConcurrentHashMap<>();

        @Override
        public long tryAcquire(String key, int maxRequests, long windowSeconds) {
            long now = System.currentTimeMillis();
            long windowMs = Math.max(1, windowSeconds) * 1000L;
            // 顺带回收过期窗口，防止 map 无界增长
            if (apiRateWindows.size() > 10_000) {
                apiRateWindows.entrySet().removeIf(e -> now - e.getValue().start >= windowMs);
            }
            RateWindow w = apiRateWindows.compute(key, (k, old) -> {
                if (old == null || now - old.start >= windowMs) {
                    return new RateWindow(now, 1);
                }
                return new RateWindow(old.start, old.count + 1);
            });
            if (w.count <= maxRequests) {
                return 0;
            }
            return Math.max(1, (w.start + windowMs - now) / 1000 + 1);
        }
    }

    private record RateWindow(long start, int count) {
    }
}
