package com.property_management.common.auth;

import org.springframework.stereotype.Component;

import java.util.HashMap;
import java.util.Map;

/**
 * PropertyDecorationViolation 端点-权限映射（代码生成器随 Controller 同源生成）。
 * perms 值与菜单注册/前端 v-hasPermi 同源（property_management_property_decoration_violation:*）。
 */
@Component
public class PropertyDecorationViolationApiPerms implements ApiPermContributor {

    @Override
    public Map<String, String> endpointPerms() {
        Map<String, String> m = new HashMap<>();
        m.put("POST /property_decoration_violation/page", "property_management_property_decoration_violation:list");
        m.put("GET /property_decoration_violation/tree", "property_management_property_decoration_violation:list");
        m.put("GET /property_decoration_violation/options", "property_management_property_decoration_violation:list");
        m.put("GET /property_decoration_violation/bind-values", "property_management_property_decoration_violation:list");
        m.put("GET /property_decoration_violation/{id}", "property_management_property_decoration_violation:list");
        m.put("GET /property_decoration_violation/{id}/with-children", "property_management_property_decoration_violation:list");
        m.put("POST /property_decoration_violation/export", "property_management_property_decoration_violation:list");
        m.put("GET /property_decoration_violation/import-template", "property_management_property_decoration_violation:list");
        m.put("GET /property_decoration_violation/import/failed", "property_management_property_decoration_violation:list");
        m.put("POST /property_decoration_violation", "property_management_property_decoration_violation:add");
        m.put("PUT /property_decoration_violation", "property_management_property_decoration_violation:edit");
        m.put("POST /property_decoration_violation/import", "property_management_property_decoration_violation:add");
        m.put("POST /property_decoration_violation/save-with-children", "property_management_property_decoration_violation:edit");
        m.put("DELETE /property_decoration_violation/{id}", "property_management_property_decoration_violation:remove");
        return m;
    }
}
