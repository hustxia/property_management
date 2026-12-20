package com.property_management.common.auth;

import org.springframework.stereotype.Component;

import java.util.HashMap;
import java.util.Map;

/**
 * PropertyMaterialStock 端点-权限映射（代码生成器随 Controller 同源生成）。
 * perms 值与菜单注册/前端 v-hasPermi 同源（property_management_property_material_stock:*）。
 */
@Component
public class PropertyMaterialStockApiPerms implements ApiPermContributor {

    @Override
    public Map<String, String> endpointPerms() {
        Map<String, String> m = new HashMap<>();
        m.put("POST /property_material_stock/page", "property_management_property_material_stock:list");
        m.put("GET /property_material_stock/tree", "property_management_property_material_stock:list");
        m.put("GET /property_material_stock/options", "property_management_property_material_stock:list");
        m.put("GET /property_material_stock/bind-values", "property_management_property_material_stock:list");
        m.put("GET /property_material_stock/{id}", "property_management_property_material_stock:list");
        m.put("GET /property_material_stock/{id}/with-children", "property_management_property_material_stock:list");
        m.put("POST /property_material_stock/export", "property_management_property_material_stock:list");
        m.put("GET /property_material_stock/import-template", "property_management_property_material_stock:list");
        m.put("GET /property_material_stock/import/failed", "property_management_property_material_stock:list");
        m.put("POST /property_material_stock", "property_management_property_material_stock:add");
        m.put("PUT /property_material_stock", "property_management_property_material_stock:edit");
        m.put("POST /property_material_stock/import", "property_management_property_material_stock:add");
        m.put("POST /property_material_stock/save-with-children", "property_management_property_material_stock:edit");
        m.put("DELETE /property_material_stock/{id}", "property_management_property_material_stock:remove");
        return m;
    }
}
