package com.property_management.common.auth;

import org.springframework.stereotype.Component;

import java.util.HashMap;
import java.util.Map;

/**
 * PropertyFeeItem 端点-权限映射（代码生成器随 Controller 同源生成）。
 * perms 值与菜单注册/前端 v-hasPermi 同源（property_management_property_fee_item:*）。
 */
@Component
public class PropertyFeeItemApiPerms implements ApiPermContributor {

    @Override
    public Map<String, String> endpointPerms() {
        Map<String, String> m = new HashMap<>();
        m.put("POST /property_fee_item/page", "property_management_property_fee_item:list");
        m.put("GET /property_fee_item/tree", "property_management_property_fee_item:list");
        m.put("GET /property_fee_item/options", "property_management_property_fee_item:list");
        m.put("GET /property_fee_item/bind-values", "property_management_property_fee_item:list");
        m.put("GET /property_fee_item/{id}", "property_management_property_fee_item:list");
        m.put("GET /property_fee_item/{id}/with-children", "property_management_property_fee_item:list");
        m.put("POST /property_fee_item/export", "property_management_property_fee_item:list");
        m.put("GET /property_fee_item/import-template", "property_management_property_fee_item:list");
        m.put("GET /property_fee_item/import/failed", "property_management_property_fee_item:list");
        m.put("POST /property_fee_item", "property_management_property_fee_item:add");
        m.put("PUT /property_fee_item", "property_management_property_fee_item:edit");
        m.put("POST /property_fee_item/import", "property_management_property_fee_item:add");
        m.put("POST /property_fee_item/save-with-children", "property_management_property_fee_item:edit");
        m.put("DELETE /property_fee_item/{id}", "property_management_property_fee_item:remove");
        return m;
    }
}
