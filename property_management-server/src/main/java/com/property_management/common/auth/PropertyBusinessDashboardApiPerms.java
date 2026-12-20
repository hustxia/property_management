package com.property_management.common.auth;

import org.springframework.stereotype.Component;

import java.util.HashMap;
import java.util.Map;

/**
 * PropertyBusinessDashboard 端点-权限映射（代码生成器随 Controller 同源生成）。
 * perms 值与菜单注册/前端 v-hasPermi 同源（property_management_property_business_dashboard:*）。
 */
@Component
public class PropertyBusinessDashboardApiPerms implements ApiPermContributor {

    @Override
    public Map<String, String> endpointPerms() {
        Map<String, String> m = new HashMap<>();
        m.put("POST /property_business_dashboard/page", "property_management_property_business_dashboard:list");
        m.put("GET /property_business_dashboard/tree", "property_management_property_business_dashboard:list");
        m.put("GET /property_business_dashboard/options", "property_management_property_business_dashboard:list");
        m.put("GET /property_business_dashboard/bind-values", "property_management_property_business_dashboard:list");
        m.put("GET /property_business_dashboard/{id}", "property_management_property_business_dashboard:list");
        m.put("GET /property_business_dashboard/{id}/with-children", "property_management_property_business_dashboard:list");
        m.put("POST /property_business_dashboard/export", "property_management_property_business_dashboard:list");
        m.put("GET /property_business_dashboard/import-template", "property_management_property_business_dashboard:list");
        m.put("GET /property_business_dashboard/import/failed", "property_management_property_business_dashboard:list");
        m.put("POST /property_business_dashboard", "property_management_property_business_dashboard:add");
        m.put("PUT /property_business_dashboard", "property_management_property_business_dashboard:edit");
        m.put("POST /property_business_dashboard/import", "property_management_property_business_dashboard:add");
        m.put("POST /property_business_dashboard/save-with-children", "property_management_property_business_dashboard:edit");
        m.put("DELETE /property_business_dashboard/{id}", "property_management_property_business_dashboard:remove");
        return m;
    }
}
