package com.property_management.common.auth;

import org.springframework.stereotype.Component;

import java.util.HashMap;
import java.util.Map;

/**
 * PropertyPerformance 端点-权限映射（代码生成器随 Controller 同源生成）。
 * perms 值与菜单注册/前端 v-hasPermi 同源（property_management_property_performance:*）。
 */
@Component
public class PropertyPerformanceApiPerms implements ApiPermContributor {

    @Override
    public Map<String, String> endpointPerms() {
        Map<String, String> m = new HashMap<>();
        m.put("POST /property_performance/page", "property_management_property_performance:list");
        m.put("GET /property_performance/tree", "property_management_property_performance:list");
        m.put("GET /property_performance/options", "property_management_property_performance:list");
        m.put("GET /property_performance/bind-values", "property_management_property_performance:list");
        m.put("GET /property_performance/{id}", "property_management_property_performance:list");
        m.put("GET /property_performance/{id}/with-children", "property_management_property_performance:list");
        m.put("POST /property_performance/export", "property_management_property_performance:list");
        m.put("GET /property_performance/import-template", "property_management_property_performance:list");
        m.put("GET /property_performance/import/failed", "property_management_property_performance:list");
        m.put("POST /property_performance", "property_management_property_performance:add");
        m.put("PUT /property_performance", "property_management_property_performance:edit");
        m.put("POST /property_performance/import", "property_management_property_performance:add");
        m.put("POST /property_performance/save-with-children", "property_management_property_performance:edit");
        m.put("DELETE /property_performance/{id}", "property_management_property_performance:remove");
        return m;
    }
}
