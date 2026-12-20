package com.property_management.common.auth;

import org.springframework.stereotype.Component;

import java.util.HashMap;
import java.util.Map;

/**
 * PropertyRefund 端点-权限映射（代码生成器随 Controller 同源生成）。
 * perms 值与菜单注册/前端 v-hasPermi 同源（property_management_property_refund:*）。
 */
@Component
public class PropertyRefundApiPerms implements ApiPermContributor {

    @Override
    public Map<String, String> endpointPerms() {
        Map<String, String> m = new HashMap<>();
        m.put("POST /property_refund/page", "property_management_property_refund:list");
        m.put("GET /property_refund/tree", "property_management_property_refund:list");
        m.put("GET /property_refund/options", "property_management_property_refund:list");
        m.put("GET /property_refund/bind-values", "property_management_property_refund:list");
        m.put("GET /property_refund/{id}", "property_management_property_refund:list");
        m.put("GET /property_refund/{id}/with-children", "property_management_property_refund:list");
        m.put("POST /property_refund/export", "property_management_property_refund:list");
        m.put("GET /property_refund/import-template", "property_management_property_refund:list");
        m.put("GET /property_refund/import/failed", "property_management_property_refund:list");
        m.put("POST /property_refund", "property_management_property_refund:add");
        m.put("PUT /property_refund", "property_management_property_refund:edit");
        m.put("POST /property_refund/import", "property_management_property_refund:add");
        m.put("POST /property_refund/save-with-children", "property_management_property_refund:edit");
        m.put("DELETE /property_refund/{id}", "property_management_property_refund:remove");
        return m;
    }
}
