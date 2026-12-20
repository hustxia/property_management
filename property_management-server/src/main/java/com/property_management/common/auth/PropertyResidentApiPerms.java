package com.property_management.common.auth;

import org.springframework.stereotype.Component;

import java.util.HashMap;
import java.util.Map;

/**
 * PropertyResident 端点-权限映射（代码生成器随 Controller 同源生成）。
 * perms 值与菜单注册/前端 v-hasPermi 同源（property_management_property_resident:*）。
 */
@Component
public class PropertyResidentApiPerms implements ApiPermContributor {

    @Override
    public Map<String, String> endpointPerms() {
        Map<String, String> m = new HashMap<>();
        m.put("POST /property_resident/page", "property_management_property_resident:list");
        m.put("GET /property_resident/tree", "property_management_property_resident:list");
        m.put("GET /property_resident/options", "property_management_property_resident:list");
        m.put("GET /property_resident/bind-values", "property_management_property_resident:list");
        m.put("GET /property_resident/{id}", "property_management_property_resident:list");
        m.put("GET /property_resident/{id}/with-children", "property_management_property_resident:list");
        m.put("POST /property_resident/export", "property_management_property_resident:list");
        m.put("GET /property_resident/import-template", "property_management_property_resident:list");
        m.put("GET /property_resident/import/failed", "property_management_property_resident:list");
        m.put("POST /property_resident", "property_management_property_resident:add");
        m.put("PUT /property_resident", "property_management_property_resident:edit");
        m.put("POST /property_resident/import", "property_management_property_resident:add");
        m.put("POST /property_resident/save-with-children", "property_management_property_resident:edit");
        m.put("DELETE /property_resident/{id}", "property_management_property_resident:remove");
        return m;
    }
}
