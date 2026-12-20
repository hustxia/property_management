package com.property_management.common.auth;

import org.springframework.stereotype.Component;

import java.util.HashMap;
import java.util.Map;

/**
 * PropertyWasteCollection 端点-权限映射（代码生成器随 Controller 同源生成）。
 * perms 值与菜单注册/前端 v-hasPermi 同源（property_management_property_waste_collection:*）。
 */
@Component
public class PropertyWasteCollectionApiPerms implements ApiPermContributor {

    @Override
    public Map<String, String> endpointPerms() {
        Map<String, String> m = new HashMap<>();
        m.put("POST /property_waste_collection/page", "property_management_property_waste_collection:list");
        m.put("GET /property_waste_collection/tree", "property_management_property_waste_collection:list");
        m.put("GET /property_waste_collection/options", "property_management_property_waste_collection:list");
        m.put("GET /property_waste_collection/bind-values", "property_management_property_waste_collection:list");
        m.put("GET /property_waste_collection/{id}", "property_management_property_waste_collection:list");
        m.put("GET /property_waste_collection/{id}/with-children", "property_management_property_waste_collection:list");
        m.put("POST /property_waste_collection/export", "property_management_property_waste_collection:list");
        m.put("GET /property_waste_collection/import-template", "property_management_property_waste_collection:list");
        m.put("GET /property_waste_collection/import/failed", "property_management_property_waste_collection:list");
        m.put("POST /property_waste_collection", "property_management_property_waste_collection:add");
        m.put("PUT /property_waste_collection", "property_management_property_waste_collection:edit");
        m.put("POST /property_waste_collection/import", "property_management_property_waste_collection:add");
        m.put("POST /property_waste_collection/save-with-children", "property_management_property_waste_collection:edit");
        m.put("DELETE /property_waste_collection/{id}", "property_management_property_waste_collection:remove");
        return m;
    }
}
