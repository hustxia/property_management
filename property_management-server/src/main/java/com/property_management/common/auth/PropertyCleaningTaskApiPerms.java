package com.property_management.common.auth;

import org.springframework.stereotype.Component;

import java.util.HashMap;
import java.util.Map;

/**
 * PropertyCleaningTask 端点-权限映射（代码生成器随 Controller 同源生成）。
 * perms 值与菜单注册/前端 v-hasPermi 同源（property_management_property_cleaning_task:*）。
 */
@Component
public class PropertyCleaningTaskApiPerms implements ApiPermContributor {

    @Override
    public Map<String, String> endpointPerms() {
        Map<String, String> m = new HashMap<>();
        m.put("POST /property_cleaning_task/page", "property_management_property_cleaning_task:list");
        m.put("GET /property_cleaning_task/tree", "property_management_property_cleaning_task:list");
        m.put("GET /property_cleaning_task/options", "property_management_property_cleaning_task:list");
        m.put("GET /property_cleaning_task/bind-values", "property_management_property_cleaning_task:list");
        m.put("GET /property_cleaning_task/{id}", "property_management_property_cleaning_task:list");
        m.put("GET /property_cleaning_task/{id}/with-children", "property_management_property_cleaning_task:list");
        m.put("POST /property_cleaning_task/export", "property_management_property_cleaning_task:list");
        m.put("GET /property_cleaning_task/import-template", "property_management_property_cleaning_task:list");
        m.put("GET /property_cleaning_task/import/failed", "property_management_property_cleaning_task:list");
        m.put("POST /property_cleaning_task", "property_management_property_cleaning_task:add");
        m.put("PUT /property_cleaning_task", "property_management_property_cleaning_task:edit");
        m.put("POST /property_cleaning_task/import", "property_management_property_cleaning_task:add");
        m.put("POST /property_cleaning_task/save-with-children", "property_management_property_cleaning_task:edit");
        m.put("DELETE /property_cleaning_task/{id}", "property_management_property_cleaning_task:remove");
        return m;
    }
}
