package com.property_management.common.auth;

import org.springframework.stereotype.Component;

import java.util.HashMap;
import java.util.Map;

/**
 * PropertyFeeBill 端点-权限映射（代码生成器随 Controller 同源生成）。
 * perms 值与菜单注册/前端 v-hasPermi 同源（property_management_property_fee_bill:*）。
 */
@Component
public class PropertyFeeBillApiPerms implements ApiPermContributor {

    @Override
    public Map<String, String> endpointPerms() {
        Map<String, String> m = new HashMap<>();
        m.put("POST /property_fee_bill/page", "property_management_property_fee_bill:list");
        m.put("GET /property_fee_bill/tree", "property_management_property_fee_bill:list");
        m.put("GET /property_fee_bill/options", "property_management_property_fee_bill:list");
        m.put("GET /property_fee_bill/bind-values", "property_management_property_fee_bill:list");
        m.put("GET /property_fee_bill/{id}", "property_management_property_fee_bill:list");
        m.put("GET /property_fee_bill/{id}/with-children", "property_management_property_fee_bill:list");
        m.put("POST /property_fee_bill/export", "property_management_property_fee_bill:list");
        m.put("GET /property_fee_bill/import-template", "property_management_property_fee_bill:list");
        m.put("GET /property_fee_bill/import/failed", "property_management_property_fee_bill:list");
        m.put("POST /property_fee_bill", "property_management_property_fee_bill:add");
        m.put("PUT /property_fee_bill", "property_management_property_fee_bill:edit");
        m.put("POST /property_fee_bill/import", "property_management_property_fee_bill:add");
        m.put("POST /property_fee_bill/save-with-children", "property_management_property_fee_bill:edit");
        m.put("DELETE /property_fee_bill/{id}", "property_management_property_fee_bill:remove");
        return m;
    }
}
