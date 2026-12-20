package com.property_management.common.auth;

import org.springframework.stereotype.Component;

import java.util.HashMap;
import java.util.Map;

/**
 * PropertyCleaningArea 端点-权限映射（代码生成器随 Controller 同源生成）。
 * perms 值与菜单注册/前端 v-hasPermi 同源（property_management_property_cleaning_area:*）。
 */
@Component
public class PropertyCleaningAreaApiPerms implements ApiPermContributor {

    @Override
    public Map<String, String> endpointPerms() {
        Map<String, String> m = new HashMap<>();
        m.put("POST /property_cleaning_area/page", "property_management_property_cleaning_area:list");
        m.put("GET /property_cleaning_area/tree", "property_management_property_cleaning_area:list");
        m.put("GET /property_cleaning_area/options", "property_management_property_cleaning_area:list");
        m.put("GET /property_cleaning_area/bind-values", "property_management_property_cleaning_area:list");
        m.put("GET /property_cleaning_area/{id}", "property_management_property_cleaning_area:list");
        m.put("GET /property_cleaning_area/{id}/with-children", "property_management_property_cleaning_area:list");
        m.put("POST /property_cleaning_area/export", "property_management_property_cleaning_area:list");
        m.put("GET /property_cleaning_area/import-template", "property_management_property_cleaning_area:list");
        m.put("GET /property_cleaning_area/import/failed", "property_management_property_cleaning_area:list");
        m.put("POST /property_cleaning_area", "property_management_property_cleaning_area:add");
        m.put("PUT /property_cleaning_area", "property_management_property_cleaning_area:edit");
        m.put("POST /property_cleaning_area/import", "property_management_property_cleaning_area:add");
        m.put("POST /property_cleaning_area/save-with-children", "property_management_property_cleaning_area:edit");
        m.put("DELETE /property_cleaning_area/{id}", "property_management_property_cleaning_area:remove");
        return m;
    }
}
