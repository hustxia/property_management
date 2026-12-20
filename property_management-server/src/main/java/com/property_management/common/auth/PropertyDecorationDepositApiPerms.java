package com.property_management.common.auth;

import org.springframework.stereotype.Component;

import java.util.HashMap;
import java.util.Map;

/**
 * PropertyDecorationDeposit 端点-权限映射（代码生成器随 Controller 同源生成）。
 * perms 值与菜单注册/前端 v-hasPermi 同源（property_management_property_decoration_deposit:*）。
 */
@Component
public class PropertyDecorationDepositApiPerms implements ApiPermContributor {

    @Override
    public Map<String, String> endpointPerms() {
        Map<String, String> m = new HashMap<>();
        m.put("POST /property_decoration_deposit/page", "property_management_property_decoration_deposit:list");
        m.put("GET /property_decoration_deposit/tree", "property_management_property_decoration_deposit:list");
        m.put("GET /property_decoration_deposit/options", "property_management_property_decoration_deposit:list");
        m.put("GET /property_decoration_deposit/bind-values", "property_management_property_decoration_deposit:list");
        m.put("GET /property_decoration_deposit/{id}", "property_management_property_decoration_deposit:list");
        m.put("GET /property_decoration_deposit/{id}/with-children", "property_management_property_decoration_deposit:list");
        m.put("POST /property_decoration_deposit/export", "property_management_property_decoration_deposit:list");
        m.put("GET /property_decoration_deposit/import-template", "property_management_property_decoration_deposit:list");
        m.put("GET /property_decoration_deposit/import/failed", "property_management_property_decoration_deposit:list");
        m.put("POST /property_decoration_deposit", "property_management_property_decoration_deposit:add");
        m.put("PUT /property_decoration_deposit", "property_management_property_decoration_deposit:edit");
        m.put("POST /property_decoration_deposit/import", "property_management_property_decoration_deposit:add");
        m.put("POST /property_decoration_deposit/save-with-children", "property_management_property_decoration_deposit:edit");
        m.put("DELETE /property_decoration_deposit/{id}", "property_management_property_decoration_deposit:remove");
        return m;
    }
}
