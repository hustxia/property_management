package com.property_management.common.auth;

import org.springframework.stereotype.Component;

import java.util.HashMap;
import java.util.Map;

/**
 * PropertyTicketStat 端点-权限映射（代码生成器随 Controller 同源生成）。
 * perms 值与菜单注册/前端 v-hasPermi 同源（property_management_property_ticket_stat:*）。
 */
@Component
public class PropertyTicketStatApiPerms implements ApiPermContributor {

    @Override
    public Map<String, String> endpointPerms() {
        Map<String, String> m = new HashMap<>();
        m.put("POST /property_ticket_stat/page", "property_management_property_ticket_stat:list");
        m.put("GET /property_ticket_stat/tree", "property_management_property_ticket_stat:list");
        m.put("GET /property_ticket_stat/options", "property_management_property_ticket_stat:list");
        m.put("GET /property_ticket_stat/bind-values", "property_management_property_ticket_stat:list");
        m.put("GET /property_ticket_stat/{id}", "property_management_property_ticket_stat:list");
        m.put("GET /property_ticket_stat/{id}/with-children", "property_management_property_ticket_stat:list");
        m.put("POST /property_ticket_stat/export", "property_management_property_ticket_stat:list");
        m.put("GET /property_ticket_stat/import-template", "property_management_property_ticket_stat:list");
        m.put("GET /property_ticket_stat/import/failed", "property_management_property_ticket_stat:list");
        m.put("POST /property_ticket_stat", "property_management_property_ticket_stat:add");
        m.put("PUT /property_ticket_stat", "property_management_property_ticket_stat:edit");
        m.put("POST /property_ticket_stat/import", "property_management_property_ticket_stat:add");
        m.put("POST /property_ticket_stat/save-with-children", "property_management_property_ticket_stat:edit");
        m.put("DELETE /property_ticket_stat/{id}", "property_management_property_ticket_stat:remove");
        return m;
    }
}
