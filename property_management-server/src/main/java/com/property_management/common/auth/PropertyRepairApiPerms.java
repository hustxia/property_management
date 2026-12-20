package com.property_management.common.auth;

import org.springframework.stereotype.Component;

import java.util.HashMap;
import java.util.Map;

/**
 * PropertyRepair 端点-权限映射（代码生成器随 Controller 同源生成）。
 * perms 值与菜单注册/前端 v-hasPermi 同源（property_management_property_repair:*）。
 */
@Component
public class PropertyRepairApiPerms implements ApiPermContributor {

    @Override
    public Map<String, String> endpointPerms() {
        Map<String, String> m = new HashMap<>();
        m.put("POST /property_repair/page", "property_management_property_repair:list");
        m.put("GET /property_repair/tree", "property_management_property_repair:list");
        m.put("GET /property_repair/options", "property_management_property_repair:list");
        m.put("GET /property_repair/bind-values", "property_management_property_repair:list");
        m.put("GET /property_repair/{id}", "property_management_property_repair:list");
        m.put("GET /property_repair/{id}/with-children", "property_management_property_repair:list");
        m.put("POST /property_repair/export", "property_management_property_repair:list");
        m.put("GET /property_repair/import-template", "property_management_property_repair:list");
        m.put("GET /property_repair/import/failed", "property_management_property_repair:list");
        m.put("POST /property_repair", "property_management_property_repair:add");
        m.put("PUT /property_repair", "property_management_property_repair:edit");
        m.put("POST /property_repair/import", "property_management_property_repair:add");
        m.put("POST /property_repair/save-with-children", "property_management_property_repair:edit");
        m.put("DELETE /property_repair/{id}", "property_management_property_repair:remove");
        // 流转动作（受理/完成/复核）属于修改类操作，复用 edit 权限点
        m.put("POST /property_repair/{id}/accept", "property_management_property_repair:edit");
        m.put("POST /property_repair/{id}/finish", "property_management_property_repair:edit");
        m.put("POST /property_repair/{id}/review", "property_management_property_repair:edit");
        return m;
    }
}
