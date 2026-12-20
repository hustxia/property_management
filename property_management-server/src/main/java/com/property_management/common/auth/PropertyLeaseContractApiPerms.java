package com.property_management.common.auth;

import org.springframework.stereotype.Component;

import java.util.HashMap;
import java.util.Map;

/**
 * PropertyLeaseContract 端点-权限映射（代码生成器随 Controller 同源生成）。
 * perms 值与菜单注册/前端 v-hasPermi 同源（property_management_property_lease_contract:*）。
 */
@Component
public class PropertyLeaseContractApiPerms implements ApiPermContributor {

    @Override
    public Map<String, String> endpointPerms() {
        Map<String, String> m = new HashMap<>();
        m.put("POST /property_lease_contract/page", "property_management_property_lease_contract:list");
        m.put("GET /property_lease_contract/tree", "property_management_property_lease_contract:list");
        m.put("GET /property_lease_contract/options", "property_management_property_lease_contract:list");
        m.put("GET /property_lease_contract/bind-values", "property_management_property_lease_contract:list");
        m.put("GET /property_lease_contract/{id}", "property_management_property_lease_contract:list");
        m.put("GET /property_lease_contract/{id}/with-children", "property_management_property_lease_contract:list");
        m.put("POST /property_lease_contract/export", "property_management_property_lease_contract:list");
        m.put("GET /property_lease_contract/import-template", "property_management_property_lease_contract:list");
        m.put("GET /property_lease_contract/import/failed", "property_management_property_lease_contract:list");
        m.put("POST /property_lease_contract", "property_management_property_lease_contract:add");
        m.put("PUT /property_lease_contract", "property_management_property_lease_contract:edit");
        m.put("POST /property_lease_contract/import", "property_management_property_lease_contract:add");
        m.put("POST /property_lease_contract/save-with-children", "property_management_property_lease_contract:edit");
        m.put("DELETE /property_lease_contract/{id}", "property_management_property_lease_contract:remove");
        return m;
    }
}
