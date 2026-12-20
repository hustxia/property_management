package com.property_management.common.auth;

import org.springframework.stereotype.Component;

import java.util.HashMap;
import java.util.Map;

/**
 * PropertyGreening 端点-权限映射（代码生成器随 Controller 同源生成）。
 * perms 值与菜单注册/前端 v-hasPermi 同源（property_management_property_greening:*）。
 */
@Component
public class PropertyGreeningApiPerms implements ApiPermContributor {

    @Override
    public Map<String, String> endpointPerms() {
        Map<String, String> m = new HashMap<>();
        m.put("POST /property_greening/page", "property_management_property_greening:list");
        m.put("GET /property_greening/tree", "property_management_property_greening:list");
        m.put("GET /property_greening/options", "property_management_property_greening:list");
        m.put("GET /property_greening/bind-values", "property_management_property_greening:list");
        m.put("GET /property_greening/{id}", "property_management_property_greening:list");
        m.put("GET /property_greening/{id}/with-children", "property_management_property_greening:list");
        m.put("POST /property_greening/export", "property_management_property_greening:list");
        m.put("GET /property_greening/import-template", "property_management_property_greening:list");
        m.put("GET /property_greening/import/failed", "property_management_property_greening:list");
        m.put("POST /property_greening", "property_management_property_greening:add");
        m.put("PUT /property_greening", "property_management_property_greening:edit");
        m.put("POST /property_greening/import", "property_management_property_greening:add");
        m.put("POST /property_greening/save-with-children", "property_management_property_greening:edit");
        m.put("DELETE /property_greening/{id}", "property_management_property_greening:remove");
        return m;
    }
}
