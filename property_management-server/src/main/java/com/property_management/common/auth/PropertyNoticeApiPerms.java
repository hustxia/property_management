package com.property_management.common.auth;

import org.springframework.stereotype.Component;

import java.util.HashMap;
import java.util.Map;

/**
 * PropertyNotice 端点-权限映射（代码生成器随 Controller 同源生成）。
 * perms 值与菜单注册/前端 v-hasPermi 同源（property_management_property_notice:*）。
 */
@Component
public class PropertyNoticeApiPerms implements ApiPermContributor {

    @Override
    public Map<String, String> endpointPerms() {
        Map<String, String> m = new HashMap<>();
        m.put("POST /property_notice/page", "property_management_property_notice:list");
        m.put("GET /property_notice/tree", "property_management_property_notice:list");
        m.put("GET /property_notice/options", "property_management_property_notice:list");
        m.put("GET /property_notice/bind-values", "property_management_property_notice:list");
        m.put("GET /property_notice/{id}", "property_management_property_notice:list");
        m.put("GET /property_notice/{id}/with-children", "property_management_property_notice:list");
        m.put("POST /property_notice/export", "property_management_property_notice:list");
        m.put("GET /property_notice/import-template", "property_management_property_notice:list");
        m.put("GET /property_notice/import/failed", "property_management_property_notice:list");
        m.put("POST /property_notice", "property_management_property_notice:add");
        m.put("PUT /property_notice", "property_management_property_notice:edit");
        m.put("POST /property_notice/import", "property_management_property_notice:add");
        m.put("POST /property_notice/save-with-children", "property_management_property_notice:edit");
        m.put("DELETE /property_notice/{id}", "property_management_property_notice:remove");
        return m;
    }
}
