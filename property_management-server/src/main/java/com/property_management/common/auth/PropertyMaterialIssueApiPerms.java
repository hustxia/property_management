package com.property_management.common.auth;

import org.springframework.stereotype.Component;

import java.util.HashMap;
import java.util.Map;

/**
 * PropertyMaterialIssue 端点-权限映射（代码生成器随 Controller 同源生成）。
 * perms 值与菜单注册/前端 v-hasPermi 同源（property_management_property_material_issue:*）。
 */
@Component
public class PropertyMaterialIssueApiPerms implements ApiPermContributor {

    @Override
    public Map<String, String> endpointPerms() {
        Map<String, String> m = new HashMap<>();
        m.put("POST /property_material_issue/page", "property_management_property_material_issue:list");
        m.put("GET /property_material_issue/tree", "property_management_property_material_issue:list");
        m.put("GET /property_material_issue/options", "property_management_property_material_issue:list");
        m.put("GET /property_material_issue/bind-values", "property_management_property_material_issue:list");
        m.put("GET /property_material_issue/{id}", "property_management_property_material_issue:list");
        m.put("GET /property_material_issue/{id}/with-children", "property_management_property_material_issue:list");
        m.put("POST /property_material_issue/export", "property_management_property_material_issue:list");
        m.put("GET /property_material_issue/import-template", "property_management_property_material_issue:list");
        m.put("GET /property_material_issue/import/failed", "property_management_property_material_issue:list");
        m.put("POST /property_material_issue", "property_management_property_material_issue:add");
        m.put("PUT /property_material_issue", "property_management_property_material_issue:edit");
        m.put("POST /property_material_issue/import", "property_management_property_material_issue:add");
        m.put("POST /property_material_issue/save-with-children", "property_management_property_material_issue:edit");
        m.put("DELETE /property_material_issue/{id}", "property_management_property_material_issue:remove");
        return m;
    }
}
