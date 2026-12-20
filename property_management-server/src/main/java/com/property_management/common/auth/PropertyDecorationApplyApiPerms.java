package com.property_management.common.auth;

import org.springframework.stereotype.Component;

import java.util.HashMap;
import java.util.Map;

/**
 * PropertyDecorationApply 端点-权限映射（代码生成器随 Controller 同源生成）。
 * perms 值与菜单注册/前端 v-hasPermi 同源（property_management_property_decoration_apply:*）。
 */
@Component
public class PropertyDecorationApplyApiPerms implements ApiPermContributor {

    @Override
    public Map<String, String> endpointPerms() {
        Map<String, String> m = new HashMap<>();
        m.put("POST /property_decoration_apply/page", "property_management_property_decoration_apply:list");
        m.put("GET /property_decoration_apply/tree", "property_management_property_decoration_apply:list");
        m.put("GET /property_decoration_apply/options", "property_management_property_decoration_apply:list");
        m.put("GET /property_decoration_apply/bind-values", "property_management_property_decoration_apply:list");
        m.put("GET /property_decoration_apply/{id}", "property_management_property_decoration_apply:list");
        m.put("GET /property_decoration_apply/{id}/with-children", "property_management_property_decoration_apply:list");
        m.put("POST /property_decoration_apply/export", "property_management_property_decoration_apply:list");
        m.put("GET /property_decoration_apply/import-template", "property_management_property_decoration_apply:list");
        m.put("GET /property_decoration_apply/import/failed", "property_management_property_decoration_apply:list");
        m.put("POST /property_decoration_apply", "property_management_property_decoration_apply:add");
        m.put("PUT /property_decoration_apply", "property_management_property_decoration_apply:edit");
        m.put("POST /property_decoration_apply/import", "property_management_property_decoration_apply:add");
        m.put("POST /property_decoration_apply/save-with-children", "property_management_property_decoration_apply:edit");
        m.put("DELETE /property_decoration_apply/{id}", "property_management_property_decoration_apply:remove");
        return m;
    }
}
