package com.property_management.common.auth;

import org.springframework.stereotype.Component;

import java.util.HashMap;
import java.util.Map;

/**
 * PropertyParking 端点-权限映射（代码生成器随 Controller 同源生成）。
 * perms 值与菜单注册/前端 v-hasPermi 同源（property_management_property_parking:*）。
 */
@Component
public class PropertyParkingApiPerms implements ApiPermContributor {

    @Override
    public Map<String, String> endpointPerms() {
        Map<String, String> m = new HashMap<>();
        m.put("POST /property_parking/page", "property_management_property_parking:list");
        m.put("GET /property_parking/tree", "property_management_property_parking:list");
        m.put("GET /property_parking/options", "property_management_property_parking:list");
        m.put("GET /property_parking/bind-values", "property_management_property_parking:list");
        m.put("GET /property_parking/{id}", "property_management_property_parking:list");
        m.put("GET /property_parking/{id}/with-children", "property_management_property_parking:list");
        m.put("POST /property_parking/export", "property_management_property_parking:list");
        m.put("GET /property_parking/import-template", "property_management_property_parking:list");
        m.put("GET /property_parking/import/failed", "property_management_property_parking:list");
        m.put("POST /property_parking", "property_management_property_parking:add");
        m.put("PUT /property_parking", "property_management_property_parking:edit");
        m.put("POST /property_parking/import", "property_management_property_parking:add");
        m.put("POST /property_parking/save-with-children", "property_management_property_parking:edit");
        m.put("DELETE /property_parking/{id}", "property_management_property_parking:remove");
        return m;
    }
}
