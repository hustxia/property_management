package com.property_management.common.auth;

import org.springframework.stereotype.Component;

import java.util.HashMap;
import java.util.Map;

/**
 * PropertyTicketDispatch 端点-权限映射（代码生成器随 Controller 同源生成）。
 * perms 值与菜单注册/前端 v-hasPermi 同源（property_management_property_ticket_dispatch:*）。
 */
@Component
public class PropertyTicketDispatchApiPerms implements ApiPermContributor {

    @Override
    public Map<String, String> endpointPerms() {
        Map<String, String> m = new HashMap<>();
        m.put("POST /property_ticket_dispatch/page", "property_management_property_ticket_dispatch:list");
        m.put("GET /property_ticket_dispatch/tree", "property_management_property_ticket_dispatch:list");
        m.put("GET /property_ticket_dispatch/options", "property_management_property_ticket_dispatch:list");
        m.put("GET /property_ticket_dispatch/bind-values", "property_management_property_ticket_dispatch:list");
        m.put("GET /property_ticket_dispatch/{id}", "property_management_property_ticket_dispatch:list");
        m.put("GET /property_ticket_dispatch/{id}/with-children", "property_management_property_ticket_dispatch:list");
        m.put("POST /property_ticket_dispatch/export", "property_management_property_ticket_dispatch:list");
        m.put("GET /property_ticket_dispatch/import-template", "property_management_property_ticket_dispatch:list");
        m.put("GET /property_ticket_dispatch/import/failed", "property_management_property_ticket_dispatch:list");
        m.put("POST /property_ticket_dispatch", "property_management_property_ticket_dispatch:add");
        m.put("PUT /property_ticket_dispatch", "property_management_property_ticket_dispatch:edit");
        m.put("POST /property_ticket_dispatch/import", "property_management_property_ticket_dispatch:add");
        m.put("POST /property_ticket_dispatch/save-with-children", "property_management_property_ticket_dispatch:edit");
        m.put("DELETE /property_ticket_dispatch/{id}", "property_management_property_ticket_dispatch:remove");
        return m;
    }
}
