package com.property_management.common.auth;

import org.springframework.stereotype.Component;

import java.util.HashMap;
import java.util.Map;

/**
 * PropertyCallback 端点-权限映射（代码生成器随 Controller 同源生成）。
 * perms 值与菜单注册/前端 v-hasPermi 同源（property_management_property_callback:*）。
 */
@Component
public class PropertyCallbackApiPerms implements ApiPermContributor {

    @Override
    public Map<String, String> endpointPerms() {
        Map<String, String> m = new HashMap<>();
        m.put("POST /property_callback/page", "property_management_property_callback:list");
        m.put("GET /property_callback/tree", "property_management_property_callback:list");
        m.put("GET /property_callback/options", "property_management_property_callback:list");
        m.put("GET /property_callback/bind-values", "property_management_property_callback:list");
        m.put("GET /property_callback/{id}", "property_management_property_callback:list");
        m.put("GET /property_callback/{id}/with-children", "property_management_property_callback:list");
        m.put("POST /property_callback/export", "property_management_property_callback:list");
        m.put("GET /property_callback/import-template", "property_management_property_callback:list");
        m.put("GET /property_callback/import/failed", "property_management_property_callback:list");
        m.put("POST /property_callback", "property_management_property_callback:add");
        m.put("PUT /property_callback", "property_management_property_callback:edit");
        m.put("POST /property_callback/import", "property_management_property_callback:add");
        m.put("POST /property_callback/save-with-children", "property_management_property_callback:edit");
        m.put("DELETE /property_callback/{id}", "property_management_property_callback:remove");
        return m;
    }
}
