package com.property_management.common.auth;

import org.springframework.stereotype.Component;

import java.util.HashMap;
import java.util.Map;

/**
 * PropertySupplier 端点-权限映射（代码生成器随 Controller 同源生成）。
 * perms 值与菜单注册/前端 v-hasPermi 同源（property_management_property_supplier:*）。
 */
@Component
public class PropertySupplierApiPerms implements ApiPermContributor {

    @Override
    public Map<String, String> endpointPerms() {
        Map<String, String> m = new HashMap<>();
        m.put("POST /property_supplier/page", "property_management_property_supplier:list");
        m.put("GET /property_supplier/tree", "property_management_property_supplier:list");
        m.put("GET /property_supplier/options", "property_management_property_supplier:list");
        m.put("GET /property_supplier/bind-values", "property_management_property_supplier:list");
        m.put("GET /property_supplier/{id}", "property_management_property_supplier:list");
        m.put("GET /property_supplier/{id}/with-children", "property_management_property_supplier:list");
        m.put("POST /property_supplier/export", "property_management_property_supplier:list");
        m.put("GET /property_supplier/import-template", "property_management_property_supplier:list");
        m.put("GET /property_supplier/import/failed", "property_management_property_supplier:list");
        m.put("POST /property_supplier", "property_management_property_supplier:add");
        m.put("PUT /property_supplier", "property_management_property_supplier:edit");
        m.put("POST /property_supplier/import", "property_management_property_supplier:add");
        m.put("POST /property_supplier/save-with-children", "property_management_property_supplier:edit");
        m.put("DELETE /property_supplier/{id}", "property_management_property_supplier:remove");
        return m;
    }
}
