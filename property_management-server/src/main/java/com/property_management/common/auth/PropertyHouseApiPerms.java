package com.property_management.common.auth;

import org.springframework.stereotype.Component;

import java.util.HashMap;
import java.util.Map;

/**
 * PropertyHouse 端点-权限映射（代码生成器随 Controller 同源生成）。
 * perms 值与菜单注册/前端 v-hasPermi 同源（property_management_property_house:*）。
 */
@Component
public class PropertyHouseApiPerms implements ApiPermContributor {

    @Override
    public Map<String, String> endpointPerms() {
        Map<String, String> m = new HashMap<>();
        m.put("POST /property_house/page", "property_management_property_house:list");
        m.put("GET /property_house/tree", "property_management_property_house:list");
        m.put("GET /property_house/options", "property_management_property_house:list");
        m.put("GET /property_house/bind-values", "property_management_property_house:list");
        m.put("GET /property_house/{id}", "property_management_property_house:list");
        m.put("GET /property_house/{id}/with-children", "property_management_property_house:list");
        m.put("POST /property_house/export", "property_management_property_house:list");
        m.put("GET /property_house/import-template", "property_management_property_house:list");
        m.put("GET /property_house/import/failed", "property_management_property_house:list");
        m.put("POST /property_house", "property_management_property_house:add");
        m.put("PUT /property_house", "property_management_property_house:edit");
        m.put("POST /property_house/import", "property_management_property_house:add");
        m.put("POST /property_house/save-with-children", "property_management_property_house:edit");
        m.put("DELETE /property_house/{id}", "property_management_property_house:remove");
        return m;
    }
}
