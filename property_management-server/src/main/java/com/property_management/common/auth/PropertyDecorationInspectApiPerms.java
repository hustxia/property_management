package com.property_management.common.auth;

import org.springframework.stereotype.Component;

import java.util.HashMap;
import java.util.Map;

/**
 * PropertyDecorationInspect 端点-权限映射（代码生成器随 Controller 同源生成）。
 * perms 值与菜单注册/前端 v-hasPermi 同源（property_management_property_decoration_inspect:*）。
 */
@Component
public class PropertyDecorationInspectApiPerms implements ApiPermContributor {

    @Override
    public Map<String, String> endpointPerms() {
        Map<String, String> m = new HashMap<>();
        m.put("POST /property_decoration_inspect/page", "property_management_property_decoration_inspect:list");
        m.put("GET /property_decoration_inspect/tree", "property_management_property_decoration_inspect:list");
        m.put("GET /property_decoration_inspect/options", "property_management_property_decoration_inspect:list");
        m.put("GET /property_decoration_inspect/bind-values", "property_management_property_decoration_inspect:list");
        m.put("GET /property_decoration_inspect/{id}", "property_management_property_decoration_inspect:list");
        m.put("GET /property_decoration_inspect/{id}/with-children", "property_management_property_decoration_inspect:list");
        m.put("POST /property_decoration_inspect/export", "property_management_property_decoration_inspect:list");
        m.put("GET /property_decoration_inspect/import-template", "property_management_property_decoration_inspect:list");
        m.put("GET /property_decoration_inspect/import/failed", "property_management_property_decoration_inspect:list");
        m.put("POST /property_decoration_inspect", "property_management_property_decoration_inspect:add");
        m.put("PUT /property_decoration_inspect", "property_management_property_decoration_inspect:edit");
        m.put("POST /property_decoration_inspect/import", "property_management_property_decoration_inspect:add");
        m.put("POST /property_decoration_inspect/save-with-children", "property_management_property_decoration_inspect:edit");
        m.put("DELETE /property_decoration_inspect/{id}", "property_management_property_decoration_inspect:remove");
        return m;
    }
}
