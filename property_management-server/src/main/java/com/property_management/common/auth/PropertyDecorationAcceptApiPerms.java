package com.property_management.common.auth;

import org.springframework.stereotype.Component;

import java.util.HashMap;
import java.util.Map;

/**
 * PropertyDecorationAccept 端点-权限映射（代码生成器随 Controller 同源生成）。
 * perms 值与菜单注册/前端 v-hasPermi 同源（property_management_property_decoration_accept:*）。
 */
@Component
public class PropertyDecorationAcceptApiPerms implements ApiPermContributor {

    @Override
    public Map<String, String> endpointPerms() {
        Map<String, String> m = new HashMap<>();
        m.put("POST /property_decoration_accept/page", "property_management_property_decoration_accept:list");
        m.put("GET /property_decoration_accept/tree", "property_management_property_decoration_accept:list");
        m.put("GET /property_decoration_accept/options", "property_management_property_decoration_accept:list");
        m.put("GET /property_decoration_accept/bind-values", "property_management_property_decoration_accept:list");
        m.put("GET /property_decoration_accept/{id}", "property_management_property_decoration_accept:list");
        m.put("GET /property_decoration_accept/{id}/with-children", "property_management_property_decoration_accept:list");
        m.put("POST /property_decoration_accept/export", "property_management_property_decoration_accept:list");
        m.put("GET /property_decoration_accept/import-template", "property_management_property_decoration_accept:list");
        m.put("GET /property_decoration_accept/import/failed", "property_management_property_decoration_accept:list");
        m.put("POST /property_decoration_accept", "property_management_property_decoration_accept:add");
        m.put("PUT /property_decoration_accept", "property_management_property_decoration_accept:edit");
        m.put("POST /property_decoration_accept/import", "property_management_property_decoration_accept:add");
        m.put("POST /property_decoration_accept/save-with-children", "property_management_property_decoration_accept:edit");
        m.put("DELETE /property_decoration_accept/{id}", "property_management_property_decoration_accept:remove");
        return m;
    }
}
