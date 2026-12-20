package com.property_management.common.auth;

import org.springframework.stereotype.Component;

import java.util.HashMap;
import java.util.Map;

/**
 * PropertyTitleDocument 端点-权限映射（代码生成器随 Controller 同源生成）。
 * perms 值与菜单注册/前端 v-hasPermi 同源（property_management_property_title_document:*）。
 */
@Component
public class PropertyTitleDocumentApiPerms implements ApiPermContributor {

    @Override
    public Map<String, String> endpointPerms() {
        Map<String, String> m = new HashMap<>();
        m.put("POST /property_title_document/page", "property_management_property_title_document:list");
        m.put("GET /property_title_document/tree", "property_management_property_title_document:list");
        m.put("GET /property_title_document/options", "property_management_property_title_document:list");
        m.put("GET /property_title_document/bind-values", "property_management_property_title_document:list");
        m.put("GET /property_title_document/{id}", "property_management_property_title_document:list");
        m.put("GET /property_title_document/{id}/with-children", "property_management_property_title_document:list");
        m.put("POST /property_title_document/export", "property_management_property_title_document:list");
        m.put("GET /property_title_document/import-template", "property_management_property_title_document:list");
        m.put("GET /property_title_document/import/failed", "property_management_property_title_document:list");
        m.put("POST /property_title_document", "property_management_property_title_document:add");
        m.put("PUT /property_title_document", "property_management_property_title_document:edit");
        m.put("POST /property_title_document/import", "property_management_property_title_document:add");
        m.put("POST /property_title_document/save-with-children", "property_management_property_title_document:edit");
        m.put("DELETE /property_title_document/{id}", "property_management_property_title_document:remove");
        return m;
    }
}
