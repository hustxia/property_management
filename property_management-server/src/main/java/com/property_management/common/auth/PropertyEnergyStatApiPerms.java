package com.property_management.common.auth;

import org.springframework.stereotype.Component;

import java.util.HashMap;
import java.util.Map;

/**
 * PropertyEnergyStat 端点-权限映射（代码生成器随 Controller 同源生成）。
 * perms 值与菜单注册/前端 v-hasPermi 同源（property_management_property_energy_stat:*）。
 */
@Component
public class PropertyEnergyStatApiPerms implements ApiPermContributor {

    @Override
    public Map<String, String> endpointPerms() {
        Map<String, String> m = new HashMap<>();
        m.put("POST /property_energy_stat/page", "property_management_property_energy_stat:list");
        m.put("GET /property_energy_stat/tree", "property_management_property_energy_stat:list");
        m.put("GET /property_energy_stat/options", "property_management_property_energy_stat:list");
        m.put("GET /property_energy_stat/bind-values", "property_management_property_energy_stat:list");
        m.put("GET /property_energy_stat/{id}", "property_management_property_energy_stat:list");
        m.put("GET /property_energy_stat/{id}/with-children", "property_management_property_energy_stat:list");
        m.put("POST /property_energy_stat/export", "property_management_property_energy_stat:list");
        m.put("GET /property_energy_stat/import-template", "property_management_property_energy_stat:list");
        m.put("GET /property_energy_stat/import/failed", "property_management_property_energy_stat:list");
        m.put("POST /property_energy_stat", "property_management_property_energy_stat:add");
        m.put("PUT /property_energy_stat", "property_management_property_energy_stat:edit");
        m.put("POST /property_energy_stat/import", "property_management_property_energy_stat:add");
        m.put("POST /property_energy_stat/save-with-children", "property_management_property_energy_stat:edit");
        m.put("DELETE /property_energy_stat/{id}", "property_management_property_energy_stat:remove");
        return m;
    }
}
