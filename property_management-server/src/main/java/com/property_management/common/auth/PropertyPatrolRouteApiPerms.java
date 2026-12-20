package com.property_management.common.auth;

import org.springframework.stereotype.Component;

import java.util.HashMap;
import java.util.Map;

/**
 * PropertyPatrolRoute 端点-权限映射（代码生成器随 Controller 同源生成）。
 * perms 值与菜单注册/前端 v-hasPermi 同源（property_management_property_patrol_route:*）。
 */
@Component
public class PropertyPatrolRouteApiPerms implements ApiPermContributor {

    @Override
    public Map<String, String> endpointPerms() {
        Map<String, String> m = new HashMap<>();
        m.put("POST /property_patrol_route/page", "property_management_property_patrol_route:list");
        m.put("GET /property_patrol_route/tree", "property_management_property_patrol_route:list");
        m.put("GET /property_patrol_route/options", "property_management_property_patrol_route:list");
        m.put("GET /property_patrol_route/bind-values", "property_management_property_patrol_route:list");
        m.put("GET /property_patrol_route/{id}", "property_management_property_patrol_route:list");
        m.put("GET /property_patrol_route/{id}/with-children", "property_management_property_patrol_route:list");
        m.put("POST /property_patrol_route/export", "property_management_property_patrol_route:list");
        m.put("GET /property_patrol_route/import-template", "property_management_property_patrol_route:list");
        m.put("GET /property_patrol_route/import/failed", "property_management_property_patrol_route:list");
        m.put("POST /property_patrol_route", "property_management_property_patrol_route:add");
        m.put("PUT /property_patrol_route", "property_management_property_patrol_route:edit");
        m.put("POST /property_patrol_route/import", "property_management_property_patrol_route:add");
        m.put("POST /property_patrol_route/save-with-children", "property_management_property_patrol_route:edit");
        m.put("DELETE /property_patrol_route/{id}", "property_management_property_patrol_route:remove");
        return m;
    }
}
