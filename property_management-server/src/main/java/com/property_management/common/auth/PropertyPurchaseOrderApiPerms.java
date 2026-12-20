package com.property_management.common.auth;

import org.springframework.stereotype.Component;

import java.util.HashMap;
import java.util.Map;

/**
 * PropertyPurchaseOrder 端点-权限映射（代码生成器随 Controller 同源生成）。
 * perms 值与菜单注册/前端 v-hasPermi 同源（property_management_property_purchase_order:*）。
 */
@Component
public class PropertyPurchaseOrderApiPerms implements ApiPermContributor {

    @Override
    public Map<String, String> endpointPerms() {
        Map<String, String> m = new HashMap<>();
        m.put("POST /property_purchase_order/page", "property_management_property_purchase_order:list");
        m.put("GET /property_purchase_order/tree", "property_management_property_purchase_order:list");
        m.put("GET /property_purchase_order/options", "property_management_property_purchase_order:list");
        m.put("GET /property_purchase_order/bind-values", "property_management_property_purchase_order:list");
        m.put("GET /property_purchase_order/{id}", "property_management_property_purchase_order:list");
        m.put("GET /property_purchase_order/{id}/with-children", "property_management_property_purchase_order:list");
        m.put("POST /property_purchase_order/export", "property_management_property_purchase_order:list");
        m.put("GET /property_purchase_order/import-template", "property_management_property_purchase_order:list");
        m.put("GET /property_purchase_order/import/failed", "property_management_property_purchase_order:list");
        m.put("POST /property_purchase_order", "property_management_property_purchase_order:add");
        m.put("PUT /property_purchase_order", "property_management_property_purchase_order:edit");
        m.put("POST /property_purchase_order/import", "property_management_property_purchase_order:add");
        m.put("POST /property_purchase_order/save-with-children", "property_management_property_purchase_order:edit");
        m.put("DELETE /property_purchase_order/{id}", "property_management_property_purchase_order:remove");
        return m;
    }
}
