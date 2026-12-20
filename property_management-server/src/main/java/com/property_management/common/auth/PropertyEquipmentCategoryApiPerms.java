package com.property_management.common.auth;

import org.springframework.stereotype.Component;

import java.util.HashMap;
import java.util.Map;

/**
 * PropertyEquipmentCategory 端点-权限映射（代码生成器随 Controller 同源生成）。
 * perms 值与菜单注册/前端 v-hasPermi 同源（property_management_property_equipment_category:*）。
 */
@Component
public class PropertyEquipmentCategoryApiPerms implements ApiPermContributor {

    @Override
    public Map<String, String> endpointPerms() {
        Map<String, String> m = new HashMap<>();
        m.put("POST /property_equipment_category/page", "property_management_property_equipment_category:list");
        m.put("GET /property_equipment_category/tree", "property_management_property_equipment_category:list");
        m.put("GET /property_equipment_category/options", "property_management_property_equipment_category:list");
        m.put("GET /property_equipment_category/bind-values", "property_management_property_equipment_category:list");
        m.put("GET /property_equipment_category/{id}", "property_management_property_equipment_category:list");
        m.put("GET /property_equipment_category/{id}/with-children", "property_management_property_equipment_category:list");
        m.put("POST /property_equipment_category/export", "property_management_property_equipment_category:list");
        m.put("GET /property_equipment_category/import-template", "property_management_property_equipment_category:list");
        m.put("GET /property_equipment_category/import/failed", "property_management_property_equipment_category:list");
        m.put("POST /property_equipment_category", "property_management_property_equipment_category:add");
        m.put("PUT /property_equipment_category", "property_management_property_equipment_category:edit");
        m.put("POST /property_equipment_category/import", "property_management_property_equipment_category:add");
        m.put("POST /property_equipment_category/save-with-children", "property_management_property_equipment_category:edit");
        m.put("DELETE /property_equipment_category/{id}", "property_management_property_equipment_category:remove");
        return m;
    }
}
