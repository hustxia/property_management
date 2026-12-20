package com.property_management.common.auth;

import org.springframework.stereotype.Component;

import java.util.HashMap;
import java.util.Map;

/**
 * PropertyMaintenancePlan 端点-权限映射（代码生成器随 Controller 同源生成）。
 * perms 值与菜单注册/前端 v-hasPermi 同源（property_management_property_maintenance_plan:*）。
 */
@Component
public class PropertyMaintenancePlanApiPerms implements ApiPermContributor {

    @Override
    public Map<String, String> endpointPerms() {
        Map<String, String> m = new HashMap<>();
        m.put("POST /property_maintenance_plan/page", "property_management_property_maintenance_plan:list");
        m.put("GET /property_maintenance_plan/tree", "property_management_property_maintenance_plan:list");
        m.put("GET /property_maintenance_plan/options", "property_management_property_maintenance_plan:list");
        m.put("GET /property_maintenance_plan/bind-values", "property_management_property_maintenance_plan:list");
        m.put("GET /property_maintenance_plan/{id}", "property_management_property_maintenance_plan:list");
        m.put("GET /property_maintenance_plan/{id}/with-children", "property_management_property_maintenance_plan:list");
        m.put("POST /property_maintenance_plan/export", "property_management_property_maintenance_plan:list");
        m.put("GET /property_maintenance_plan/import-template", "property_management_property_maintenance_plan:list");
        m.put("GET /property_maintenance_plan/import/failed", "property_management_property_maintenance_plan:list");
        m.put("POST /property_maintenance_plan", "property_management_property_maintenance_plan:add");
        m.put("PUT /property_maintenance_plan", "property_management_property_maintenance_plan:edit");
        m.put("POST /property_maintenance_plan/import", "property_management_property_maintenance_plan:add");
        m.put("POST /property_maintenance_plan/save-with-children", "property_management_property_maintenance_plan:edit");
        m.put("DELETE /property_maintenance_plan/{id}", "property_management_property_maintenance_plan:remove");
        return m;
    }
}
