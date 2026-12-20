package com.property_management.common.auth;

import org.springframework.stereotype.Component;

import java.util.HashMap;
import java.util.Map;

/**
 * PropertyFeeStandard 端点-权限映射（代码生成器随 Controller 同源生成）。
 * perms 值与菜单注册/前端 v-hasPermi 同源（property_management_property_fee_standard:*）。
 */
@Component
public class PropertyFeeStandardApiPerms implements ApiPermContributor {

    @Override
    public Map<String, String> endpointPerms() {
        Map<String, String> m = new HashMap<>();
        m.put("POST /property_fee_standard/page", "property_management_property_fee_standard:list");
        m.put("GET /property_fee_standard/tree", "property_management_property_fee_standard:list");
        m.put("GET /property_fee_standard/options", "property_management_property_fee_standard:list");
        m.put("GET /property_fee_standard/bind-values", "property_management_property_fee_standard:list");
        m.put("GET /property_fee_standard/{id}", "property_management_property_fee_standard:list");
        m.put("GET /property_fee_standard/{id}/with-children", "property_management_property_fee_standard:list");
        m.put("POST /property_fee_standard/export", "property_management_property_fee_standard:list");
        m.put("GET /property_fee_standard/import-template", "property_management_property_fee_standard:list");
        m.put("GET /property_fee_standard/import/failed", "property_management_property_fee_standard:list");
        m.put("POST /property_fee_standard", "property_management_property_fee_standard:add");
        m.put("PUT /property_fee_standard", "property_management_property_fee_standard:edit");
        m.put("POST /property_fee_standard/import", "property_management_property_fee_standard:add");
        m.put("POST /property_fee_standard/save-with-children", "property_management_property_fee_standard:edit");
        m.put("DELETE /property_fee_standard/{id}", "property_management_property_fee_standard:remove");
        return m;
    }
}
