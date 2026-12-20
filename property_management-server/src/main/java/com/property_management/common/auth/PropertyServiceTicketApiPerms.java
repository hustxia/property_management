package com.property_management.common.auth;

import org.springframework.stereotype.Component;

import java.util.HashMap;
import java.util.Map;

/**
 * PropertyServiceTicket 端点-权限映射（代码生成器随 Controller 同源生成）。
 * perms 值与菜单注册/前端 v-hasPermi 同源（property_management_property_service_ticket:*）。
 */
@Component
public class PropertyServiceTicketApiPerms implements ApiPermContributor {

    @Override
    public Map<String, String> endpointPerms() {
        Map<String, String> m = new HashMap<>();
        m.put("POST /property_service_ticket/page", "property_management_property_service_ticket:list");
        m.put("GET /property_service_ticket/tree", "property_management_property_service_ticket:list");
        m.put("GET /property_service_ticket/options", "property_management_property_service_ticket:list");
        m.put("GET /property_service_ticket/bind-values", "property_management_property_service_ticket:list");
        m.put("GET /property_service_ticket/{id}", "property_management_property_service_ticket:list");
        m.put("GET /property_service_ticket/{id}/with-children", "property_management_property_service_ticket:list");
        m.put("POST /property_service_ticket/export", "property_management_property_service_ticket:list");
        m.put("GET /property_service_ticket/import-template", "property_management_property_service_ticket:list");
        m.put("GET /property_service_ticket/import/failed", "property_management_property_service_ticket:list");
        m.put("POST /property_service_ticket", "property_management_property_service_ticket:add");
        m.put("PUT /property_service_ticket", "property_management_property_service_ticket:edit");
        m.put("POST /property_service_ticket/import", "property_management_property_service_ticket:add");
        m.put("POST /property_service_ticket/save-with-children", "property_management_property_service_ticket:edit");
        m.put("DELETE /property_service_ticket/{id}", "property_management_property_service_ticket:remove");
        return m;
    }
}
