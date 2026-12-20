package com.property_management.common.auth;

import org.springframework.stereotype.Component;

import java.util.HashMap;
import java.util.Map;

/**
 * PropertyServiceReview 端点-权限映射（代码生成器随 Controller 同源生成）。
 * perms 值与菜单注册/前端 v-hasPermi 同源（property_management_property_service_review:*）。
 */
@Component
public class PropertyServiceReviewApiPerms implements ApiPermContributor {

    @Override
    public Map<String, String> endpointPerms() {
        Map<String, String> m = new HashMap<>();
        m.put("POST /property_service_review/page", "property_management_property_service_review:list");
        m.put("GET /property_service_review/tree", "property_management_property_service_review:list");
        m.put("GET /property_service_review/options", "property_management_property_service_review:list");
        m.put("GET /property_service_review/bind-values", "property_management_property_service_review:list");
        m.put("GET /property_service_review/{id}", "property_management_property_service_review:list");
        m.put("GET /property_service_review/{id}/with-children", "property_management_property_service_review:list");
        m.put("POST /property_service_review/export", "property_management_property_service_review:list");
        m.put("GET /property_service_review/import-template", "property_management_property_service_review:list");
        m.put("GET /property_service_review/import/failed", "property_management_property_service_review:list");
        m.put("POST /property_service_review", "property_management_property_service_review:add");
        m.put("PUT /property_service_review", "property_management_property_service_review:edit");
        m.put("POST /property_service_review/import", "property_management_property_service_review:add");
        m.put("POST /property_service_review/save-with-children", "property_management_property_service_review:edit");
        m.put("DELETE /property_service_review/{id}", "property_management_property_service_review:remove");
        return m;
    }
}
