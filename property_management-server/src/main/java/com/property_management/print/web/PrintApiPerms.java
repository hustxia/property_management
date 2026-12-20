package com.property_management.print.web;

import com.property_management.common.auth.ApiPermContributor;
import org.springframework.stereotype.Component;

import java.util.LinkedHashMap;
import java.util.Map;

/**
 * 打印中心端点-权限点映射（PrintController 自定义类，不参与生成器回写）。
 * 权限点：print:render / print:batch / print:reprint（二次判定）/ print:sensitive（二次判定）/
 *        print:template:list|add|edit|delete / print:log:list / print:setting
 */
@Component
public class PrintApiPerms implements ApiPermContributor {

    @Override
    public Map<String, String> endpointPerms() {
        Map<String, String> m = new LinkedHashMap<>();
        // 渲染与列表打印
        m.put("GET /print/render/{templateCode}", "print:render");
        m.put("GET /print/list/{bizType}", "print:render");
        // 批量与异步任务
        m.put("POST /print/batch", "print:batch");
        m.put("GET /print/batch/filter", "print:batch");
        m.put("GET /print/task/{id}", "print:batch");
        m.put("GET /print/task/{id}/download", "print:batch");
        // 模板管理
        m.put("GET /print/template/page", "print:template:list");
        m.put("GET /print/template/{id}", "print:template:list");
        m.put("POST /print/template", "print:template:add");
        m.put("PUT /print/template/{id}", "print:template:edit");
        m.put("DELETE /print/template/{id}", "print:template:delete");
        m.put("POST /print/template/{id}/preview", "print:template:edit");
        // 日志与参数
        m.put("GET /print/log/page", "print:log:list");
        m.put("GET /print/setting/list", "print:setting");
        m.put("PUT /print/setting", "print:setting");
        return m;
    }
}
