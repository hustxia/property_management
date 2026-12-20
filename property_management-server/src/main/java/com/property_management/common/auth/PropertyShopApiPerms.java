package com.property_management.common.auth;

import org.springframework.stereotype.Component;

import java.util.HashMap;
import java.util.Map;

/**
 * PropertyShop 端点-权限映射（代码生成器随 Controller 同源生成）。
 * perms 值与菜单注册/前端 v-hasPermi 同源（property_management_property_shop:*）。
 */
@Component
public class PropertyShopApiPerms implements ApiPermContributor {

    @Override
    public Map<String, String> endpointPerms() {
        Map<String, String> m = new HashMap<>();
        m.put("POST /property_shop/page", "property_management_property_shop:list");
        m.put("GET /property_shop/tree", "property_management_property_shop:list");
        m.put("GET /property_shop/options", "property_management_property_shop:list");
        m.put("GET /property_shop/bind-values", "property_management_property_shop:list");
        m.put("GET /property_shop/{id}", "property_management_property_shop:list");
        m.put("GET /property_shop/{id}/with-children", "property_management_property_shop:list");
        m.put("POST /property_shop/export", "property_management_property_shop:list");
        m.put("GET /property_shop/import-template", "property_management_property_shop:list");
        m.put("GET /property_shop/import/failed", "property_management_property_shop:list");
        m.put("POST /property_shop", "property_management_property_shop:add");
        m.put("PUT /property_shop", "property_management_property_shop:edit");
        m.put("POST /property_shop/import", "property_management_property_shop:add");
        m.put("POST /property_shop/save-with-children", "property_management_property_shop:edit");
        m.put("DELETE /property_shop/{id}", "property_management_property_shop:remove");
        return m;
    }
}
