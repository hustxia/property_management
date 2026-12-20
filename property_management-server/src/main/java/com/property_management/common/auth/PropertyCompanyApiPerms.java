package com.property_management.common.auth;

import org.springframework.stereotype.Component;

import java.util.HashMap;
import java.util.Map;

/**
 * PropertyCompany 端点-权限映射（代码生成器随 Controller 同源生成）。
 * perms 值与菜单注册/前端 v-hasPermi 同源（property_management_property_company:*）。
 */
@Component
public class PropertyCompanyApiPerms implements ApiPermContributor {

    @Override
    public Map<String, String> endpointPerms() {
        Map<String, String> m = new HashMap<>();
        m.put("POST /property_company/page", "property_management_property_company:list");
        m.put("GET /property_company/tree", "property_management_property_company:list");
        m.put("GET /property_company/options", "property_management_property_company:list");
        m.put("GET /property_company/bind-values", "property_management_property_company:list");
        m.put("GET /property_company/{id}", "property_management_property_company:list");
        m.put("GET /property_company/{id}/with-children", "property_management_property_company:list");
        m.put("POST /property_company/export", "property_management_property_company:list");
        m.put("GET /property_company/import-template", "property_management_property_company:list");
        m.put("GET /property_company/import/failed", "property_management_property_company:list");
        m.put("POST /property_company", "property_management_property_company:add");
        m.put("PUT /property_company", "property_management_property_company:edit");
        m.put("POST /property_company/import", "property_management_property_company:add");
        m.put("POST /property_company/save-with-children", "property_management_property_company:edit");
        m.put("DELETE /property_company/{id}", "property_management_property_company:remove");
        return m;
    }
}
