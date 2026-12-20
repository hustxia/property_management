package com.property_management.common.auth;

import org.springframework.stereotype.Component;

import java.util.HashMap;
import java.util.Map;

/**
 * PropertyHouseLedger 端点-权限映射（代码生成器随 Controller 同源生成）。
 * perms 值与菜单注册/前端 v-hasPermi 同源（property_management_property_house_ledger:*）。
 */
@Component
public class PropertyHouseLedgerApiPerms implements ApiPermContributor {

    @Override
    public Map<String, String> endpointPerms() {
        Map<String, String> m = new HashMap<>();
        m.put("POST /property_house_ledger/page", "property_management_property_house_ledger:list");
        m.put("GET /property_house_ledger/tree", "property_management_property_house_ledger:list");
        m.put("GET /property_house_ledger/options", "property_management_property_house_ledger:list");
        m.put("GET /property_house_ledger/bind-values", "property_management_property_house_ledger:list");
        m.put("GET /property_house_ledger/{id}", "property_management_property_house_ledger:list");
        m.put("GET /property_house_ledger/{id}/with-children", "property_management_property_house_ledger:list");
        m.put("POST /property_house_ledger/export", "property_management_property_house_ledger:list");
        m.put("GET /property_house_ledger/import-template", "property_management_property_house_ledger:list");
        m.put("GET /property_house_ledger/import/failed", "property_management_property_house_ledger:list");
        m.put("POST /property_house_ledger", "property_management_property_house_ledger:add");
        m.put("PUT /property_house_ledger", "property_management_property_house_ledger:edit");
        m.put("POST /property_house_ledger/import", "property_management_property_house_ledger:add");
        m.put("POST /property_house_ledger/save-with-children", "property_management_property_house_ledger:edit");
        m.put("DELETE /property_house_ledger/{id}", "property_management_property_house_ledger:remove");
        return m;
    }
}
