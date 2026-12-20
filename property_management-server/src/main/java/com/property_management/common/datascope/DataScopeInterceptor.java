package com.property_management.common.datascope;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.toolkit.PluginUtils;
import com.baomidou.mybatisplus.core.toolkit.support.SFunction;
import com.baomidou.mybatisplus.extension.plugins.inner.InnerInterceptor;
import net.sf.jsqlparser.expression.Expression;
import net.sf.jsqlparser.expression.LongValue;
import net.sf.jsqlparser.expression.operators.conditional.AndExpression;
import net.sf.jsqlparser.expression.operators.relational.EqualsTo;
import net.sf.jsqlparser.expression.operators.relational.ExpressionList;
import net.sf.jsqlparser.expression.operators.relational.InExpression;
import net.sf.jsqlparser.parser.CCJSqlParserUtil;
import net.sf.jsqlparser.schema.Column;
import net.sf.jsqlparser.schema.Table;
import net.sf.jsqlparser.statement.Statement;
import net.sf.jsqlparser.statement.delete.Delete;
import net.sf.jsqlparser.statement.select.PlainSelect;
import net.sf.jsqlparser.statement.select.Select;
import net.sf.jsqlparser.statement.update.Update;
import com.property_management.common.context.UserContext;
import org.apache.ibatis.executor.Executor;
import org.apache.ibatis.executor.statement.StatementHandler;
import org.apache.ibatis.mapping.BoundSql;
import org.apache.ibatis.mapping.MappedStatement;
import org.apache.ibatis.session.ResultHandler;
import org.apache.ibatis.session.RowBounds;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.sql.Connection;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

/**
 * 数据权限拦截器：对已登记的表自动追加过滤条件。
 *
 * <p>规则由 {@link DataScopeRegistry} 在启动时登记，不在这里查库——
 * 拦截器里查库会再次触发拦截器，形成死循环。
 */
public class DataScopeInterceptor implements InnerInterceptor {

    private static final Logger log = LoggerFactory.getLogger(DataScopeInterceptor.class);

    private static final Map<String, Rule> RULES = new ConcurrentHashMap<>();

    public record Rule(String column, String scope) {
    }

    /**
     * 登记一张表的数据权限列。scope 取 self（按本人）或 dept（按本部门）；
     * 当用户范围为 custom 时，dept 列会自动追加多部门 IN 过滤（空列表回落 self）。
     */
    public static void register(String tableName, String column, String scope) {
        if (tableName == null || column == null || scope == null) {
            return;
        }
        RULES.put(tableName.replace("`", "").toLowerCase(), new Rule(column, scope.toLowerCase()));
    }

    @Override
    public void beforeQuery(Executor executor, MappedStatement ms, Object parameter,
                            RowBounds rowBounds, ResultHandler resultHandler, BoundSql boundSql) {
        rewrite(boundSql);
    }

    @Override
    public void beforePrepare(StatementHandler sh, Connection connection, Integer timeout) {
        rewrite(sh.getBoundSql());
    }

    private void rewrite(BoundSql boundSql) {
        if (RULES.isEmpty()) {
            return;
        }
        if ("all".equals(UserContext.getDataScope())) {
            return;
        }
        Long userId = UserContext.getUserId();
        if (userId == null) {
            // 无登录态（定时任务、内部调用）不过滤，否则会静默查不到任何数据
            return;
        }
        String sql = boundSql.getSql();
        if (sql == null || sql.isBlank()) {
            return;
        }
        try {
            Statement stmt = CCJSqlParserUtil.parse(sql);
            boolean changed = false;
            if (stmt instanceof Select select && select.getSelectBody() instanceof PlainSelect ps
                    && ps.getFromItem() instanceof Table table) {
                Expression cond = condition(table);
                if (cond != null) {
                    ps.setWhere(and(ps.getWhere(), cond));
                    changed = true;
                }
            } else if (stmt instanceof Update update) {
                Expression cond = condition(update.getTable());
                if (cond != null) {
                    update.setWhere(and(update.getWhere(), cond));
                    changed = true;
                }
            } else if (stmt instanceof Delete delete) {
                Expression cond = condition(delete.getTable());
                if (cond != null) {
                    delete.setWhere(and(delete.getWhere(), cond));
                    changed = true;
                }
            }
            if (changed) {
                PluginUtils.mpBoundSql(boundSql).sql(stmt.toString());
            }
        } catch (Exception e) {
            // 解析失败不能阻断业务：放行原 SQL 并告警，避免一条怪 SQL 让整个接口 500
            log.warn("数据权限改写失败，已放行原 SQL：{}", e.getMessage());
        }
    }

    private Expression condition(Table table) {
        if (table == null || table.getName() == null) {
            return null;
        }
        Rule rule = RULES.get(table.getName().replace("`", "").toLowerCase());
        if (rule == null) {
            return null;
        }
        // V9.17 custom：仅对按 dept 列登记的表生效；部门 ID 做成带类型的 IN 节点，
        // 运行期只绑定数字值，绝不把用户输入拼进 SQL 文本；空列表回落 self
        boolean customEmpty = false;
        if ("custom".equals(UserContext.getDataScope()) && "dept".equals(rule.scope())) {
            java.util.List<Long> deptIds = safeDeptIds(UserContext.getDeptIds());
            if (!deptIds.isEmpty()) {
                ExpressionList inList = new ExpressionList();
                for (Long id : deptIds) {
                    inList.addExpressions(new LongValue(id));
                }
                return new InExpression(new Column(table, rule.column()), inList);
            }
            customEmpty = true;
        }
        Long value = "dept".equals(rule.scope()) ? UserContext.getDeptId() : UserContext.getUserId();
        if (customEmpty) {
            // custom 配了但无有效部门 → 按本人过滤（比按单部门更严）
            value = UserContext.getUserId();
        }
        if (value == null) {
            // 部门信息缺失时降级按本人过滤，宁严不松
            value = UserContext.getUserId();
        }
        if (value == null) {
            return null;
        }
        EqualsTo eq = new EqualsTo();
        eq.setLeftExpression(new Column(table, rule.column()));
        eq.setRightExpression(new LongValue(value));
        return eq;
    }

    /** 数字白名单：只放行正整数部门 ID，去空去重；类型化的 Long 节点杜绝 SQL 注入面 */
    private static java.util.List<Long> safeDeptIds(java.util.List<Long> raw) {
        java.util.List<Long> out = new java.util.ArrayList<>();
        if (raw == null) {
            return out;
        }
        for (Long id : raw) {
            if (id != null && id > 0 && !out.contains(id)) {
                out.add(id);
            }
        }
        return out;
    }

    /**
     * 服务层显式接线（可选）：自定义查询用 MyBatis-Plus 的 LambdaQueryWrapper.in()
     * 套用同一套 custom 范围。列由方法引用在生成期固化，运行期只把部门 ID 作为
     * 绑定参数传入，不拼接任何 SQL 片段。标准 CRUD 已被上面的拦截器自动覆盖，
     * 仅当查询绕过 MyBatis-Plus 拦截器时才需手动调用本方法。
     */
    public static <T> LambdaQueryWrapper<T> applyCustom(LambdaQueryWrapper<T> wrapper,
                                                          SFunction<T, ?> deptColumn) {
        if ("custom".equals(UserContext.getDataScope())) {
            java.util.List<Long> ids = safeDeptIds(UserContext.getDeptIds());
            if (!ids.isEmpty()) {
                wrapper.in(deptColumn, ids);
            }
        }
        return wrapper;
    }

    private Expression and(Expression where, Expression cond) {
        return where == null ? cond : new AndExpression(where, cond);
    }
}
