package com.property_management.common.auth;

import org.springframework.stereotype.Component;

import java.util.HashMap;
import java.util.Map;

/**
 * PropertyAssetAnalysis 端点-权限映射（代码生成器随 Controller 同源生成）。
 * perms 值与菜单注册/前端 v-hasPermi 同源（property_management_property_asset_analysis:*）。
 */
@Component
public class PropertyAssetAnalysisApiPerms implements ApiPermContributor {

    @Override
    public Map<String, String> endpointPerms() {
        Map<String, String> m = new HashMap<>();
        m.put("POST /property_asset_analysis/page", "property_management_property_asset_analysis:list");
        m.put("GET /property_asset_analysis/tree", "property_management_property_asset_analysis:list");
        m.put("GET /property_asset_analysis/options", "property_management_property_asset_analysis:list");
        m.put("GET /property_asset_analysis/bind-values", "property_management_property_asset_analysis:list");
        m.put("GET /property_asset_analysis/{id}", "property_management_property_asset_analysis:list");
        m.put("GET /property_asset_analysis/{id}/with-children", "property_management_property_asset_analysis:list");
        m.put("POST /property_asset_analysis/export", "property_management_property_asset_analysis:list");
        m.put("GET /property_asset_analysis/import-template", "property_management_property_asset_analysis:list");
        m.put("GET /property_asset_analysis/import/failed", "property_management_property_asset_analysis:list");
        m.put("POST /property_asset_analysis", "property_management_property_asset_analysis:add");
        m.put("PUT /property_asset_analysis", "property_management_property_asset_analysis:edit");
        m.put("POST /property_asset_analysis/import", "property_management_property_asset_analysis:add");
        m.put("POST /property_asset_analysis/save-with-children", "property_management_property_asset_analysis:edit");
        m.put("DELETE /property_asset_analysis/{id}", "property_management_property_asset_analysis:remove");
        return m;
    }
}
