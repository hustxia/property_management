package com.property_management.common.auth;

import org.springframework.stereotype.Component;

import java.util.HashMap;
import java.util.Map;

/**
 * PropertyEnvCheck 端点-权限映射（代码生成器随 Controller 同源生成）。
 * perms 值与菜单注册/前端 v-hasPermi 同源（property_management_property_env_check:*）。
 */
@Component
public class PropertyEnvCheckApiPerms implements ApiPermContributor {

    @Override
    public Map<String, String> endpointPerms() {
        Map<String, String> m = new HashMap<>();
        m.put("POST /property_env_check/page", "property_management_property_env_check:list");
        m.put("GET /property_env_check/tree", "property_management_property_env_check:list");
        m.put("GET /property_env_check/options", "property_management_property_env_check:list");
        m.put("GET /property_env_check/bind-values", "property_management_property_env_check:list");
        m.put("GET /property_env_check/{id}", "property_management_property_env_check:list");
        m.put("GET /property_env_check/{id}/with-children", "property_management_property_env_check:list");
        m.put("POST /property_env_check/export", "property_management_property_env_check:list");
        m.put("GET /property_env_check/import-template", "property_management_property_env_check:list");
        m.put("GET /property_env_check/import/failed", "property_management_property_env_check:list");
        m.put("POST /property_env_check", "property_management_property_env_check:add");
        m.put("PUT /property_env_check", "property_management_property_env_check:edit");
        m.put("POST /property_env_check/import", "property_management_property_env_check:add");
        m.put("POST /property_env_check/save-with-children", "property_management_property_env_check:edit");
        m.put("DELETE /property_env_check/{id}", "property_management_property_env_check:remove");
        return m;
    }
}
