package com.property_management.common.auth;

import org.springframework.stereotype.Component;

import java.util.HashMap;
import java.util.Map;

/**
 * PropertyProject 端点-权限映射（代码生成器随 Controller 同源生成）。
 * perms 值与菜单注册/前端 v-hasPermi 同源（property_management_property_project:*）。
 */
@Component
public class PropertyProjectApiPerms implements ApiPermContributor {

    @Override
    public Map<String, String> endpointPerms() {
        Map<String, String> m = new HashMap<>();
        m.put("POST /property_project/page", "property_management_property_project:list");
        m.put("GET /property_project/tree", "property_management_property_project:list");
        m.put("GET /property_project/options", "property_management_property_project:list");
        m.put("GET /property_project/bind-values", "property_management_property_project:list");
        m.put("GET /property_project/{id}", "property_management_property_project:list");
        m.put("GET /property_project/{id}/with-children", "property_management_property_project:list");
        m.put("POST /property_project/export", "property_management_property_project:list");
        m.put("GET /property_project/import-template", "property_management_property_project:list");
        m.put("GET /property_project/import/failed", "property_management_property_project:list");
        m.put("POST /property_project", "property_management_property_project:add");
        m.put("PUT /property_project", "property_management_property_project:edit");
        m.put("POST /property_project/import", "property_management_property_project:add");
        m.put("POST /property_project/save-with-children", "property_management_property_project:edit");
        m.put("DELETE /property_project/{id}", "property_management_property_project:remove");
        return m;
    }
}
