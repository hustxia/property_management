package com.property_management.common.auth;

import org.springframework.stereotype.Component;

import java.util.HashMap;
import java.util.Map;

/**
 * PropertyPayment 端点-权限映射（代码生成器随 Controller 同源生成）。
 * perms 值与菜单注册/前端 v-hasPermi 同源（property_management_property_payment:*）。
 */
@Component
public class PropertyPaymentApiPerms implements ApiPermContributor {

    @Override
    public Map<String, String> endpointPerms() {
        Map<String, String> m = new HashMap<>();
        m.put("POST /property_payment/page", "property_management_property_payment:list");
        m.put("GET /property_payment/tree", "property_management_property_payment:list");
        m.put("GET /property_payment/options", "property_management_property_payment:list");
        m.put("GET /property_payment/bind-values", "property_management_property_payment:list");
        m.put("GET /property_payment/{id}", "property_management_property_payment:list");
        m.put("GET /property_payment/{id}/with-children", "property_management_property_payment:list");
        m.put("POST /property_payment/export", "property_management_property_payment:list");
        m.put("GET /property_payment/import-template", "property_management_property_payment:list");
        m.put("GET /property_payment/import/failed", "property_management_property_payment:list");
        m.put("POST /property_payment", "property_management_property_payment:add");
        m.put("PUT /property_payment", "property_management_property_payment:edit");
        m.put("POST /property_payment/import", "property_management_property_payment:add");
        m.put("POST /property_payment/save-with-children", "property_management_property_payment:edit");
        m.put("DELETE /property_payment/{id}", "property_management_property_payment:remove");
        return m;
    }
}
