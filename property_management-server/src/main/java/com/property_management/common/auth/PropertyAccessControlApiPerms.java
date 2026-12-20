package com.property_management.common.auth;

import org.springframework.stereotype.Component;

import java.util.HashMap;
import java.util.Map;

/**
 * PropertyAccessControl 端点-权限映射（代码生成器随 Controller 同源生成）。
 * perms 值与菜单注册/前端 v-hasPermi 同源（property_management_property_access_control:*）。
 */
@Component
public class PropertyAccessControlApiPerms implements ApiPermContributor {

    @Override
    public Map<String, String> endpointPerms() {
        Map<String, String> m = new HashMap<>();
        m.put("POST /property_access_control/page", "property_management_property_access_control:list");
        m.put("GET /property_access_control/tree", "property_management_property_access_control:list");
        m.put("GET /property_access_control/options", "property_management_property_access_control:list");
        m.put("GET /property_access_control/bind-values", "property_management_property_access_control:list");
        m.put("GET /property_access_control/{id}", "property_management_property_access_control:list");
        m.put("GET /property_access_control/{id}/with-children", "property_management_property_access_control:list");
        m.put("POST /property_access_control/export", "property_management_property_access_control:list");
        m.put("GET /property_access_control/import-template", "property_management_property_access_control:list");
        m.put("GET /property_access_control/import/failed", "property_management_property_access_control:list");
        m.put("POST /property_access_control", "property_management_property_access_control:add");
        m.put("PUT /property_access_control", "property_management_property_access_control:edit");
        m.put("POST /property_access_control/import", "property_management_property_access_control:add");
        m.put("POST /property_access_control/save-with-children", "property_management_property_access_control:edit");
        m.put("DELETE /property_access_control/{id}", "property_management_property_access_control:remove");
        return m;
    }
}
