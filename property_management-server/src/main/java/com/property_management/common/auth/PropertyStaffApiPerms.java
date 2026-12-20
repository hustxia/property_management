package com.property_management.common.auth;

import org.springframework.stereotype.Component;

import java.util.HashMap;
import java.util.Map;

/**
 * PropertyStaff 端点-权限映射（代码生成器随 Controller 同源生成）。
 * perms 值与菜单注册/前端 v-hasPermi 同源（property_management_property_staff:*）。
 */
@Component
public class PropertyStaffApiPerms implements ApiPermContributor {

    @Override
    public Map<String, String> endpointPerms() {
        Map<String, String> m = new HashMap<>();
        m.put("POST /property_staff/page", "property_management_property_staff:list");
        m.put("GET /property_staff/tree", "property_management_property_staff:list");
        m.put("GET /property_staff/options", "property_management_property_staff:list");
        m.put("GET /property_staff/bind-values", "property_management_property_staff:list");
        m.put("GET /property_staff/{id}", "property_management_property_staff:list");
        m.put("GET /property_staff/{id}/with-children", "property_management_property_staff:list");
        m.put("POST /property_staff/export", "property_management_property_staff:list");
        m.put("GET /property_staff/import-template", "property_management_property_staff:list");
        m.put("GET /property_staff/import/failed", "property_management_property_staff:list");
        m.put("POST /property_staff", "property_management_property_staff:add");
        m.put("PUT /property_staff", "property_management_property_staff:edit");
        m.put("POST /property_staff/import", "property_management_property_staff:add");
        m.put("POST /property_staff/save-with-children", "property_management_property_staff:edit");
        m.put("DELETE /property_staff/{id}", "property_management_property_staff:remove");
        return m;
    }
}
