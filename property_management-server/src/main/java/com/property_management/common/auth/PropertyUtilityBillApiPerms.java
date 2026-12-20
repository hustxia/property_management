package com.property_management.common.auth;

import org.springframework.stereotype.Component;

import java.util.HashMap;
import java.util.Map;

/**
 * PropertyUtilityBill 端点-权限映射（代码生成器随 Controller 同源生成）。
 * perms 值与菜单注册/前端 v-hasPermi 同源（property_management_property_utility_bill:*）。
 */
@Component
public class PropertyUtilityBillApiPerms implements ApiPermContributor {

    @Override
    public Map<String, String> endpointPerms() {
        Map<String, String> m = new HashMap<>();
        m.put("POST /property_utility_bill/page", "property_management_property_utility_bill:list");
        m.put("GET /property_utility_bill/tree", "property_management_property_utility_bill:list");
        m.put("GET /property_utility_bill/options", "property_management_property_utility_bill:list");
        m.put("GET /property_utility_bill/bind-values", "property_management_property_utility_bill:list");
        m.put("GET /property_utility_bill/{id}", "property_management_property_utility_bill:list");
        m.put("GET /property_utility_bill/{id}/with-children", "property_management_property_utility_bill:list");
        m.put("POST /property_utility_bill/export", "property_management_property_utility_bill:list");
        m.put("GET /property_utility_bill/import-template", "property_management_property_utility_bill:list");
        m.put("GET /property_utility_bill/import/failed", "property_management_property_utility_bill:list");
        m.put("POST /property_utility_bill", "property_management_property_utility_bill:add");
        m.put("PUT /property_utility_bill", "property_management_property_utility_bill:edit");
        m.put("POST /property_utility_bill/import", "property_management_property_utility_bill:add");
        m.put("POST /property_utility_bill/save-with-children", "property_management_property_utility_bill:edit");
        m.put("DELETE /property_utility_bill/{id}", "property_management_property_utility_bill:remove");
        return m;
    }
}
