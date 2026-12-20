package com.property_management.common.auth;

import org.springframework.stereotype.Component;

import java.util.HashMap;
import java.util.Map;

/**
 * PropertyUnit 端点-权限映射（代码生成器随 Controller 同源生成）。
 * perms 值与菜单注册/前端 v-hasPermi 同源（property_management_property_unit:*）。
 */
@Component
public class PropertyUnitApiPerms implements ApiPermContributor {

    @Override
    public Map<String, String> endpointPerms() {
        Map<String, String> m = new HashMap<>();
        m.put("POST /property_unit/page", "property_management_property_unit:list");
        m.put("GET /property_unit/tree", "property_management_property_unit:list");
        m.put("GET /property_unit/options", "property_management_property_unit:list");
        m.put("GET /property_unit/bind-values", "property_management_property_unit:list");
        m.put("GET /property_unit/{id}", "property_management_property_unit:list");
        m.put("GET /property_unit/{id}/with-children", "property_management_property_unit:list");
        m.put("POST /property_unit/export", "property_management_property_unit:list");
        m.put("GET /property_unit/import-template", "property_management_property_unit:list");
        m.put("GET /property_unit/import/failed", "property_management_property_unit:list");
        m.put("POST /property_unit", "property_management_property_unit:add");
        m.put("PUT /property_unit", "property_management_property_unit:edit");
        m.put("POST /property_unit/import", "property_management_property_unit:add");
        m.put("POST /property_unit/save-with-children", "property_management_property_unit:edit");
        m.put("DELETE /property_unit/{id}", "property_management_property_unit:remove");
        return m;
    }
}
