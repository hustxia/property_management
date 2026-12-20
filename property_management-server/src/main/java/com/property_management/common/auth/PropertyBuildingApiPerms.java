package com.property_management.common.auth;

import org.springframework.stereotype.Component;

import java.util.HashMap;
import java.util.Map;

/**
 * PropertyBuilding 端点-权限映射（代码生成器随 Controller 同源生成）。
 * perms 值与菜单注册/前端 v-hasPermi 同源（property_management_property_building:*）。
 */
@Component
public class PropertyBuildingApiPerms implements ApiPermContributor {

    @Override
    public Map<String, String> endpointPerms() {
        Map<String, String> m = new HashMap<>();
        m.put("POST /property_building/page", "property_management_property_building:list");
        m.put("GET /property_building/tree", "property_management_property_building:list");
        m.put("GET /property_building/options", "property_management_property_building:list");
        m.put("GET /property_building/bind-values", "property_management_property_building:list");
        m.put("GET /property_building/{id}", "property_management_property_building:list");
        m.put("GET /property_building/{id}/with-children", "property_management_property_building:list");
        m.put("POST /property_building/export", "property_management_property_building:list");
        m.put("GET /property_building/import-template", "property_management_property_building:list");
        m.put("GET /property_building/import/failed", "property_management_property_building:list");
        m.put("POST /property_building", "property_management_property_building:add");
        m.put("PUT /property_building", "property_management_property_building:edit");
        m.put("POST /property_building/import", "property_management_property_building:add");
        m.put("POST /property_building/save-with-children", "property_management_property_building:edit");
        m.put("DELETE /property_building/{id}", "property_management_property_building:remove");
        return m;
    }
}
