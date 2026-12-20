package com.property_management.common.auth;

import org.springframework.stereotype.Component;

import java.util.HashMap;
import java.util.Map;

/**
 * PropertyVisitor 端点-权限映射（代码生成器随 Controller 同源生成）。
 * perms 值与菜单注册/前端 v-hasPermi 同源（property_management_property_visitor:*）。
 */
@Component
public class PropertyVisitorApiPerms implements ApiPermContributor {

    @Override
    public Map<String, String> endpointPerms() {
        Map<String, String> m = new HashMap<>();
        m.put("POST /property_visitor/page", "property_management_property_visitor:list");
        m.put("GET /property_visitor/tree", "property_management_property_visitor:list");
        m.put("GET /property_visitor/options", "property_management_property_visitor:list");
        m.put("GET /property_visitor/bind-values", "property_management_property_visitor:list");
        m.put("GET /property_visitor/{id}", "property_management_property_visitor:list");
        m.put("GET /property_visitor/{id}/with-children", "property_management_property_visitor:list");
        m.put("POST /property_visitor/export", "property_management_property_visitor:list");
        m.put("GET /property_visitor/import-template", "property_management_property_visitor:list");
        m.put("GET /property_visitor/import/failed", "property_management_property_visitor:list");
        m.put("POST /property_visitor", "property_management_property_visitor:add");
        m.put("PUT /property_visitor", "property_management_property_visitor:edit");
        m.put("POST /property_visitor/import", "property_management_property_visitor:add");
        m.put("POST /property_visitor/save-with-children", "property_management_property_visitor:edit");
        m.put("DELETE /property_visitor/{id}", "property_management_property_visitor:remove");
        return m;
    }
}
