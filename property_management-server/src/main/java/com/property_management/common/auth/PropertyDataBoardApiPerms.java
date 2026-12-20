package com.property_management.common.auth;

import org.springframework.stereotype.Component;

import java.util.HashMap;
import java.util.Map;

/**
 * 数据看板与报表 端点-权限映射。
 * 看板全部为只读聚合，统一复用 list 权限点（property_management_property_data_board:list）。
 */
@Component
public class PropertyDataBoardApiPerms implements ApiPermContributor {

    @Override
    public Map<String, String> endpointPerms() {
        Map<String, String> m = new HashMap<>();
        String list = "property_management_property_data_board:list";
        m.put("GET /property_data_board/overview", list);
        m.put("GET /property_data_board/projects", list);
        m.put("GET /property_data_board/fee-trend/detail", list);
        m.put("GET /property_data_board/arrears-aging/detail", list);
        m.put("GET /property_data_board/repair-timeliness/detail", list);
        m.put("GET /property_data_board/ticket-timeliness/detail", list);
        m.put("POST /property_data_board/export", list);
        return m;
    }
}
