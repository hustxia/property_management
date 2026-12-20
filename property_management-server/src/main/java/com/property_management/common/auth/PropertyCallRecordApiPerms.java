package com.property_management.common.auth;

import org.springframework.stereotype.Component;

import java.util.HashMap;
import java.util.Map;

/**
 * PropertyCallRecord 端点-权限映射（代码生成器随 Controller 同源生成）。
 * perms 值与菜单注册/前端 v-hasPermi 同源（property_management_property_call_record:*）。
 */
@Component
public class PropertyCallRecordApiPerms implements ApiPermContributor {

    @Override
    public Map<String, String> endpointPerms() {
        Map<String, String> m = new HashMap<>();
        m.put("POST /property_call_record/page", "property_management_property_call_record:list");
        m.put("GET /property_call_record/tree", "property_management_property_call_record:list");
        m.put("GET /property_call_record/options", "property_management_property_call_record:list");
        m.put("GET /property_call_record/bind-values", "property_management_property_call_record:list");
        m.put("GET /property_call_record/{id}", "property_management_property_call_record:list");
        m.put("GET /property_call_record/{id}/with-children", "property_management_property_call_record:list");
        m.put("POST /property_call_record/export", "property_management_property_call_record:list");
        m.put("GET /property_call_record/import-template", "property_management_property_call_record:list");
        m.put("GET /property_call_record/import/failed", "property_management_property_call_record:list");
        m.put("POST /property_call_record", "property_management_property_call_record:add");
        m.put("PUT /property_call_record", "property_management_property_call_record:edit");
        m.put("POST /property_call_record/import", "property_management_property_call_record:add");
        m.put("POST /property_call_record/save-with-children", "property_management_property_call_record:edit");
        m.put("DELETE /property_call_record/{id}", "property_management_property_call_record:remove");
        return m;
    }
}
