package com.property_management.common.auth;

import org.springframework.stereotype.Component;

import java.util.HashMap;
import java.util.Map;

/**
 * PropertyArrears 端点-权限映射（代码生成器随 Controller 同源生成）。
 * perms 值与菜单注册/前端 v-hasPermi 同源（property_management_property_arrears:*）。
 */
@Component
public class PropertyArrearsApiPerms implements ApiPermContributor {

    @Override
    public Map<String, String> endpointPerms() {
        Map<String, String> m = new HashMap<>();
        m.put("POST /property_arrears/page", "property_management_property_arrears:list");
        m.put("GET /property_arrears/tree", "property_management_property_arrears:list");
        m.put("GET /property_arrears/options", "property_management_property_arrears:list");
        m.put("GET /property_arrears/bind-values", "property_management_property_arrears:list");
        m.put("GET /property_arrears/{id}", "property_management_property_arrears:list");
        m.put("GET /property_arrears/{id}/with-children", "property_management_property_arrears:list");
        m.put("POST /property_arrears/export", "property_management_property_arrears:list");
        m.put("GET /property_arrears/import-template", "property_management_property_arrears:list");
        m.put("GET /property_arrears/import/failed", "property_management_property_arrears:list");
        m.put("POST /property_arrears", "property_management_property_arrears:add");
        m.put("PUT /property_arrears", "property_management_property_arrears:edit");
        m.put("POST /property_arrears/import", "property_management_property_arrears:add");
        m.put("POST /property_arrears/save-with-children", "property_management_property_arrears:edit");
        m.put("DELETE /property_arrears/{id}", "property_management_property_arrears:remove");
        return m;
    }
}
