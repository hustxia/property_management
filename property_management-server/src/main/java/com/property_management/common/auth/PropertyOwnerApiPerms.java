package com.property_management.common.auth;

import org.springframework.stereotype.Component;

import java.util.HashMap;
import java.util.Map;

/**
 * PropertyOwner 端点-权限映射（代码生成器随 Controller 同源生成）。
 * perms 值与菜单注册/前端 v-hasPermi 同源（property_management_property_owner:*）。
 */
@Component
public class PropertyOwnerApiPerms implements ApiPermContributor {

    @Override
    public Map<String, String> endpointPerms() {
        Map<String, String> m = new HashMap<>();
        m.put("POST /property_owner/page", "property_management_property_owner:list");
        m.put("GET /property_owner/tree", "property_management_property_owner:list");
        m.put("GET /property_owner/options", "property_management_property_owner:list");
        m.put("GET /property_owner/bind-values", "property_management_property_owner:list");
        m.put("GET /property_owner/{id}", "property_management_property_owner:list");
        m.put("GET /property_owner/{id}/with-children", "property_management_property_owner:list");
        m.put("POST /property_owner/export", "property_management_property_owner:list");
        m.put("GET /property_owner/import-template", "property_management_property_owner:list");
        m.put("GET /property_owner/import/failed", "property_management_property_owner:list");
        m.put("POST /property_owner", "property_management_property_owner:add");
        m.put("PUT /property_owner", "property_management_property_owner:edit");
        m.put("POST /property_owner/import", "property_management_property_owner:add");
        m.put("POST /property_owner/save-with-children", "property_management_property_owner:edit");
        m.put("DELETE /property_owner/{id}", "property_management_property_owner:remove");
        return m;
    }
}
