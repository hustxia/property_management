package com.property_management.common.auth;

import org.springframework.stereotype.Component;

import java.util.HashMap;
import java.util.Map;

/**
 * PropertyVehicleAccess 端点-权限映射（代码生成器随 Controller 同源生成）。
 * perms 值与菜单注册/前端 v-hasPermi 同源（property_management_property_vehicle_access:*）。
 */
@Component
public class PropertyVehicleAccessApiPerms implements ApiPermContributor {

    @Override
    public Map<String, String> endpointPerms() {
        Map<String, String> m = new HashMap<>();
        m.put("POST /property_vehicle_access/page", "property_management_property_vehicle_access:list");
        m.put("GET /property_vehicle_access/tree", "property_management_property_vehicle_access:list");
        m.put("GET /property_vehicle_access/options", "property_management_property_vehicle_access:list");
        m.put("GET /property_vehicle_access/bind-values", "property_management_property_vehicle_access:list");
        m.put("GET /property_vehicle_access/{id}", "property_management_property_vehicle_access:list");
        m.put("GET /property_vehicle_access/{id}/with-children", "property_management_property_vehicle_access:list");
        m.put("POST /property_vehicle_access/export", "property_management_property_vehicle_access:list");
        m.put("GET /property_vehicle_access/import-template", "property_management_property_vehicle_access:list");
        m.put("GET /property_vehicle_access/import/failed", "property_management_property_vehicle_access:list");
        m.put("POST /property_vehicle_access", "property_management_property_vehicle_access:add");
        m.put("PUT /property_vehicle_access", "property_management_property_vehicle_access:edit");
        m.put("POST /property_vehicle_access/import", "property_management_property_vehicle_access:add");
        m.put("POST /property_vehicle_access/save-with-children", "property_management_property_vehicle_access:edit");
        m.put("DELETE /property_vehicle_access/{id}", "property_management_property_vehicle_access:remove");
        return m;
    }
}
