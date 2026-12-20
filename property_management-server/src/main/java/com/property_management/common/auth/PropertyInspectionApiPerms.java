package com.property_management.common.auth;

import org.springframework.stereotype.Component;

import java.util.HashMap;
import java.util.Map;

/**
 * PropertyInspection 端点-权限映射（代码生成器随 Controller 同源生成）。
 * perms 值与菜单注册/前端 v-hasPermi 同源（property_management_property_inspection:*）。
 */
@Component
public class PropertyInspectionApiPerms implements ApiPermContributor {

    @Override
    public Map<String, String> endpointPerms() {
        Map<String, String> m = new HashMap<>();
        m.put("POST /property_inspection/page", "property_management_property_inspection:list");
        m.put("GET /property_inspection/tree", "property_management_property_inspection:list");
        m.put("GET /property_inspection/options", "property_management_property_inspection:list");
        m.put("GET /property_inspection/bind-values", "property_management_property_inspection:list");
        m.put("GET /property_inspection/{id}", "property_management_property_inspection:list");
        m.put("GET /property_inspection/{id}/with-children", "property_management_property_inspection:list");
        m.put("POST /property_inspection/export", "property_management_property_inspection:list");
        m.put("GET /property_inspection/import-template", "property_management_property_inspection:list");
        m.put("GET /property_inspection/import/failed", "property_management_property_inspection:list");
        m.put("POST /property_inspection", "property_management_property_inspection:add");
        m.put("PUT /property_inspection", "property_management_property_inspection:edit");
        m.put("POST /property_inspection/import", "property_management_property_inspection:add");
        m.put("POST /property_inspection/save-with-children", "property_management_property_inspection:edit");
        m.put("DELETE /property_inspection/{id}", "property_management_property_inspection:remove");
        return m;
    }
}
