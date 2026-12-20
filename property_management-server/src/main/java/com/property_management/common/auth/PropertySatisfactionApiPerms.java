package com.property_management.common.auth;

import org.springframework.stereotype.Component;

import java.util.HashMap;
import java.util.Map;

/**
 * PropertySatisfaction 端点-权限映射（代码生成器随 Controller 同源生成）。
 * perms 值与菜单注册/前端 v-hasPermi 同源（property_management_property_satisfaction:*）。
 */
@Component
public class PropertySatisfactionApiPerms implements ApiPermContributor {

    @Override
    public Map<String, String> endpointPerms() {
        Map<String, String> m = new HashMap<>();
        m.put("POST /property_satisfaction/page", "property_management_property_satisfaction:list");
        m.put("GET /property_satisfaction/tree", "property_management_property_satisfaction:list");
        m.put("GET /property_satisfaction/options", "property_management_property_satisfaction:list");
        m.put("GET /property_satisfaction/bind-values", "property_management_property_satisfaction:list");
        m.put("GET /property_satisfaction/{id}", "property_management_property_satisfaction:list");
        m.put("GET /property_satisfaction/{id}/with-children", "property_management_property_satisfaction:list");
        m.put("POST /property_satisfaction/export", "property_management_property_satisfaction:list");
        m.put("GET /property_satisfaction/import-template", "property_management_property_satisfaction:list");
        m.put("GET /property_satisfaction/import/failed", "property_management_property_satisfaction:list");
        m.put("POST /property_satisfaction", "property_management_property_satisfaction:add");
        m.put("PUT /property_satisfaction", "property_management_property_satisfaction:edit");
        m.put("POST /property_satisfaction/import", "property_management_property_satisfaction:add");
        m.put("POST /property_satisfaction/save-with-children", "property_management_property_satisfaction:edit");
        m.put("DELETE /property_satisfaction/{id}", "property_management_property_satisfaction:remove");
        return m;
    }
}
