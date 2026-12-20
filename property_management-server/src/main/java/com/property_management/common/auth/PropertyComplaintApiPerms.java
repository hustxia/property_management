package com.property_management.common.auth;

import org.springframework.stereotype.Component;

import java.util.HashMap;
import java.util.Map;

/**
 * PropertyComplaint 端点-权限映射（代码生成器随 Controller 同源生成）。
 * perms 值与菜单注册/前端 v-hasPermi 同源（property_management_property_complaint:*）。
 */
@Component
public class PropertyComplaintApiPerms implements ApiPermContributor {

    @Override
    public Map<String, String> endpointPerms() {
        Map<String, String> m = new HashMap<>();
        m.put("POST /property_complaint/page", "property_management_property_complaint:list");
        m.put("GET /property_complaint/tree", "property_management_property_complaint:list");
        m.put("GET /property_complaint/options", "property_management_property_complaint:list");
        m.put("GET /property_complaint/bind-values", "property_management_property_complaint:list");
        m.put("GET /property_complaint/{id}", "property_management_property_complaint:list");
        m.put("GET /property_complaint/{id}/with-children", "property_management_property_complaint:list");
        m.put("POST /property_complaint/export", "property_management_property_complaint:list");
        m.put("GET /property_complaint/import-template", "property_management_property_complaint:list");
        m.put("GET /property_complaint/import/failed", "property_management_property_complaint:list");
        m.put("POST /property_complaint", "property_management_property_complaint:add");
        m.put("PUT /property_complaint", "property_management_property_complaint:edit");
        m.put("POST /property_complaint/import", "property_management_property_complaint:add");
        m.put("POST /property_complaint/save-with-children", "property_management_property_complaint:edit");
        m.put("DELETE /property_complaint/{id}", "property_management_property_complaint:remove");
        return m;
    }
}
