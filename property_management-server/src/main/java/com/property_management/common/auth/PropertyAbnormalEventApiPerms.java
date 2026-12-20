package com.property_management.common.auth;

import org.springframework.stereotype.Component;

import java.util.HashMap;
import java.util.Map;

/**
 * PropertyAbnormalEvent 端点-权限映射（代码生成器随 Controller 同源生成）。
 * perms 值与菜单注册/前端 v-hasPermi 同源（property_management_property_abnormal_event:*）。
 */
@Component
public class PropertyAbnormalEventApiPerms implements ApiPermContributor {

    @Override
    public Map<String, String> endpointPerms() {
        Map<String, String> m = new HashMap<>();
        m.put("POST /property_abnormal_event/page", "property_management_property_abnormal_event:list");
        m.put("GET /property_abnormal_event/tree", "property_management_property_abnormal_event:list");
        m.put("GET /property_abnormal_event/options", "property_management_property_abnormal_event:list");
        m.put("GET /property_abnormal_event/bind-values", "property_management_property_abnormal_event:list");
        m.put("GET /property_abnormal_event/{id}", "property_management_property_abnormal_event:list");
        m.put("GET /property_abnormal_event/{id}/with-children", "property_management_property_abnormal_event:list");
        m.put("POST /property_abnormal_event/export", "property_management_property_abnormal_event:list");
        m.put("GET /property_abnormal_event/import-template", "property_management_property_abnormal_event:list");
        m.put("GET /property_abnormal_event/import/failed", "property_management_property_abnormal_event:list");
        m.put("POST /property_abnormal_event", "property_management_property_abnormal_event:add");
        m.put("PUT /property_abnormal_event", "property_management_property_abnormal_event:edit");
        m.put("POST /property_abnormal_event/import", "property_management_property_abnormal_event:add");
        m.put("POST /property_abnormal_event/save-with-children", "property_management_property_abnormal_event:edit");
        m.put("DELETE /property_abnormal_event/{id}", "property_management_property_abnormal_event:remove");
        return m;
    }
}
