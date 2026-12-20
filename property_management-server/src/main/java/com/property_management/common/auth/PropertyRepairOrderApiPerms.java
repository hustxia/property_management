package com.property_management.common.auth;

import org.springframework.stereotype.Component;

import java.util.HashMap;
import java.util.Map;

/**
 * PropertyRepairOrder 端点-权限映射（代码生成器随 Controller 同源生成）。
 * perms 值与菜单注册/前端 v-hasPermi 同源（property_management_property_repair_order:*）。
 */
@Component
public class PropertyRepairOrderApiPerms implements ApiPermContributor {

    @Override
    public Map<String, String> endpointPerms() {
        Map<String, String> m = new HashMap<>();
        m.put("POST /property_repair_order/page", "property_management_property_repair_order:list");
        m.put("GET /property_repair_order/tree", "property_management_property_repair_order:list");
        m.put("GET /property_repair_order/options", "property_management_property_repair_order:list");
        m.put("GET /property_repair_order/bind-values", "property_management_property_repair_order:list");
        m.put("GET /property_repair_order/{id}", "property_management_property_repair_order:list");
        m.put("GET /property_repair_order/{id}/with-children", "property_management_property_repair_order:list");
        m.put("POST /property_repair_order/export", "property_management_property_repair_order:list");
        m.put("GET /property_repair_order/import-template", "property_management_property_repair_order:list");
        m.put("GET /property_repair_order/import/failed", "property_management_property_repair_order:list");
        m.put("POST /property_repair_order", "property_management_property_repair_order:add");
        m.put("PUT /property_repair_order", "property_management_property_repair_order:edit");
        m.put("POST /property_repair_order/import", "property_management_property_repair_order:add");
        m.put("POST /property_repair_order/save-with-children", "property_management_property_repair_order:edit");
        m.put("DELETE /property_repair_order/{id}", "property_management_property_repair_order:remove");
        return m;
    }
}
