package com.property_management.common.auth;

import org.springframework.stereotype.Component;

import java.util.HashMap;
import java.util.Map;

/**
 * 用户/角色/菜单管理端点权限点映射（V9.12）。
 * 权限点随 sys_menu 授予角色；admin 角色直通。
 */
@Component
public class SysApiPerms implements ApiPermContributor {

    @Override
    public Map<String, String> endpointPerms() {
        Map<String, String> m = new HashMap<>();
        m.put("POST /sysUser/page", "sys_user:list");
        m.put("POST /sysUser/save", "sys_user:add");
        m.put("POST /sysUser/update", "sys_user:edit");
        m.put("POST /sysUser/remove", "sys_user:remove");
        m.put("POST /sysUser/resetPwd", "sys_user:resetPwd");
        m.put("POST /sysUser/changePwd", "");
        m.put("POST /sysUser/roles", "sys_user:list");
        m.put("POST /sysUser/assignRoles", "sys_user:assign");
        m.put("POST /sysRole/page", "sys_role:list");
        m.put("POST /sysRole/list", "sys_role:list");
        m.put("POST /sysRole/save", "sys_role:add");
        m.put("POST /sysRole/update", "sys_role:edit");
        m.put("POST /sysRole/remove", "sys_role:remove");
        m.put("POST /sysRole/menus", "sys_role:list");
        m.put("POST /sysRole/assignMenus", "sys_role:assign");
        m.put("POST /sysRole/dataScope", "sys_role:list");
        m.put("POST /sysRole/assignDataScope", "sys_role:assign");
        m.put("POST /sysRole/dept/list", "sys_role:list");
        m.put("POST /sysMenu/list", "sys_menu:list");
        m.put("POST /sysMenu/save", "sys_menu:add");
        m.put("POST /sysMenu/update", "sys_menu:edit");
        m.put("POST /sysMenu/remove", "sys_menu:remove");
        return m;
    }
}
