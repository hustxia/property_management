package com.property_management.common.auth;

import org.springframework.stereotype.Component;

import java.util.HashMap;
import java.util.Map;

/**
 * PropertyServiceRequest 端点-权限映射（代码生成器随 Controller 同源生成）。
 * perms 值与菜单注册/前端 v-hasPermi 同源（property_management_property_service_request:*）。
 */
@Component
public class PropertyServiceRequestApiPerms implements ApiPermContributor {

    @Override
    public Map<String, String> endpointPerms() {
        Map<String, String> m = new HashMap<>();
        m.put("POST /property_service_request/page", "property_management_property_service_request:list");
        m.put("GET /property_service_request/tree", "property_management_property_service_request:list");
        m.put("GET /property_service_request/options", "property_management_property_service_request:list");
        m.put("GET /property_service_request/bind-values", "property_management_property_service_request:list");
        m.put("GET /property_service_request/{id}", "property_management_property_service_request:list");
        m.put("GET /property_service_request/{id}/with-children", "property_management_property_service_request:list");
        m.put("POST /property_service_request/export", "property_management_property_service_request:list");
        m.put("GET /property_service_request/import-template", "property_management_property_service_request:list");
        m.put("GET /property_service_request/import/failed", "property_management_property_service_request:list");
        m.put("POST /property_service_request", "property_management_property_service_request:add");
        m.put("PUT /property_service_request", "property_management_property_service_request:edit");
        m.put("POST /property_service_request/import", "property_management_property_service_request:add");
        m.put("POST /property_service_request/save-with-children", "property_management_property_service_request:edit");
        m.put("DELETE /property_service_request/{id}", "property_management_property_service_request:remove");
        return m;
    }
}
