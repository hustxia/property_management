-- ============================================================
-- 代码生成器产出的菜单注册 SQL（三级结构：系统 → 业务域 → 页面）
-- 目标工程需存在 sys_menu / sys_role_menu（字段：parent_id,name,path,component,perms,type,sort,status,deleted）
-- 生成时间：2026-12-20 12:21:56
-- 父菜单 ID：0    授权角色 ID：1
-- ============================================================

START TRANSACTION;

-- 【一级】智慧物业管理系统
SET @dir_sys_property_management = (SELECT id FROM sys_menu WHERE parent_id = 0 AND name = '智慧物业管理系统' AND type = 1 AND deleted = 0 LIMIT 1);
INSERT INTO sys_menu (parent_id, name, path, component, perms, type, sort, status, deleted)
SELECT 0, '智慧物业管理系统', '/property_management', NULL, NULL, 1, 1, 1, 0 FROM DUAL
WHERE @dir_sys_property_management IS NULL;
SET @dir_sys_property_management = COALESCE(@dir_sys_property_management, LAST_INSERT_ID());

-- 【二级】其他
SET @dir_grp_other = (SELECT id FROM sys_menu WHERE parent_id = @dir_sys_property_management AND name = '其他' AND type = 1 AND deleted = 0 LIMIT 1);
INSERT INTO sys_menu (parent_id, name, path, component, perms, type, sort, status, deleted)
SELECT @dir_sys_property_management, '其他', '/property_management/other', NULL, NULL, 1, 1, 1, 0 FROM DUAL
WHERE @dir_grp_other IS NULL;
SET @dir_grp_other = COALESCE(@dir_grp_other, LAST_INSERT_ID());

-- 【二级】基础资料
SET @dir_grp_base = (SELECT id FROM sys_menu WHERE parent_id = @dir_sys_property_management AND name = '基础资料' AND type = 1 AND deleted = 0 LIMIT 1);
INSERT INTO sys_menu (parent_id, name, path, component, perms, type, sort, status, deleted)
SELECT @dir_sys_property_management, '基础资料', '/property_management/base', NULL, NULL, 1, 1, 1, 0 FROM DUAL
WHERE @dir_grp_base IS NULL;
SET @dir_grp_base = COALESCE(@dir_grp_base, LAST_INSERT_ID());

-- 【二级】计费管理
SET @dir_grp_charge = (SELECT id FROM sys_menu WHERE parent_id = @dir_sys_property_management AND name = '计费管理' AND type = 1 AND deleted = 0 LIMIT 1);
INSERT INTO sys_menu (parent_id, name, path, component, perms, type, sort, status, deleted)
SELECT @dir_sys_property_management, '计费管理', '/property_management/charge', NULL, NULL, 1, 1, 1, 0 FROM DUAL
WHERE @dir_grp_charge IS NULL;
SET @dir_grp_charge = COALESCE(@dir_grp_charge, LAST_INSERT_ID());

-- 【二级】订单管理
SET @dir_grp_order = (SELECT id FROM sys_menu WHERE parent_id = @dir_sys_property_management AND name = '订单管理' AND type = 1 AND deleted = 0 LIMIT 1);
INSERT INTO sys_menu (parent_id, name, path, component, perms, type, sort, status, deleted)
SELECT @dir_sys_property_management, '订单管理', '/property_management/order', NULL, NULL, 1, 1, 1, 0 FROM DUAL
WHERE @dir_grp_order IS NULL;
SET @dir_grp_order = COALESCE(@dir_grp_order, LAST_INSERT_ID());

-- 【二级】巡逻防控
SET @dir_grp_xlfk = (SELECT id FROM sys_menu WHERE parent_id = @dir_sys_property_management AND name = '巡逻防控' AND type = 1 AND deleted = 0 LIMIT 1);
INSERT INTO sys_menu (parent_id, name, path, component, perms, type, sort, status, deleted)
SELECT @dir_sys_property_management, '巡逻防控', '/property_management/xlfk', NULL, NULL, 1, 1, 1, 0 FROM DUAL
WHERE @dir_grp_xlfk IS NULL;
SET @dir_grp_xlfk = COALESCE(@dir_grp_xlfk, LAST_INSERT_ID());

-- 【二级】调度作业
SET @dir_grp_dispatch = (SELECT id FROM sys_menu WHERE parent_id = @dir_sys_property_management AND name = '调度作业' AND type = 1 AND deleted = 0 LIMIT 1);
INSERT INTO sys_menu (parent_id, name, path, component, perms, type, sort, status, deleted)
SELECT @dir_sys_property_management, '调度作业', '/property_management/dispatch', NULL, NULL, 1, 1, 1, 0 FROM DUAL
WHERE @dir_grp_dispatch IS NULL;
SET @dir_grp_dispatch = COALESCE(@dir_grp_dispatch, LAST_INSERT_ID());

-- 【二级】客户管理
SET @dir_grp_customer = (SELECT id FROM sys_menu WHERE parent_id = @dir_sys_property_management AND name = '客户管理' AND type = 1 AND deleted = 0 LIMIT 1);
INSERT INTO sys_menu (parent_id, name, path, component, perms, type, sort, status, deleted)
SELECT @dir_sys_property_management, '客户管理', '/property_management/customer', NULL, NULL, 1, 1, 1, 0 FROM DUAL
WHERE @dir_grp_customer IS NULL;
SET @dir_grp_customer = COALESCE(@dir_grp_customer, LAST_INSERT_ID());

-- 【二级】库存管理
SET @dir_grp_stock = (SELECT id FROM sys_menu WHERE parent_id = @dir_sys_property_management AND name = '库存管理' AND type = 1 AND deleted = 0 LIMIT 1);
INSERT INTO sys_menu (parent_id, name, path, component, perms, type, sort, status, deleted)
SELECT @dir_sys_property_management, '库存管理', '/property_management/stock', NULL, NULL, 1, 1, 1, 0 FROM DUAL
WHERE @dir_grp_stock IS NULL;
SET @dir_grp_stock = COALESCE(@dir_grp_stock, LAST_INSERT_ID());

-- ===== 三级：页面 =====
-- 智慧物业管理系统 / 其他 / 物业公司档案（property_company）
INSERT INTO sys_menu (parent_id, name, path, component, perms, type, sort, status, deleted)
VALUES (@dir_grp_other, '物业公司档案', '/property_management/other/property_company/list', 'property_company/index', 'property_management_property_company:list', 2, 1, 1, 0);
SET @menu_property_company = LAST_INSERT_ID();
INSERT INTO sys_menu (parent_id, name, path, component, perms, type, sort, status, deleted)
VALUES (@menu_property_company, '新增', NULL, NULL, 'property_management_property_company:add', 3, 1, 1, 0);
INSERT INTO sys_menu (parent_id, name, path, component, perms, type, sort, status, deleted)
VALUES (@menu_property_company, '修改', NULL, NULL, 'property_management_property_company:edit', 3, 2, 1, 0);
INSERT INTO sys_menu (parent_id, name, path, component, perms, type, sort, status, deleted)
VALUES (@menu_property_company, '删除', NULL, NULL, 'property_management_property_company:remove', 3, 3, 1, 0);
INSERT INTO sys_role_menu (role_id, menu_id, deleted) VALUES (1, @menu_property_company, 0);

-- 智慧物业管理系统 / 其他 / 管理项目/小区（property_project）
INSERT INTO sys_menu (parent_id, name, path, component, perms, type, sort, status, deleted)
VALUES (@dir_grp_other, '管理项目/小区', '/property_management/other/property_project/list', 'property_project/index', 'property_management_property_project:list', 2, 1, 1, 0);
SET @menu_property_project = LAST_INSERT_ID();
INSERT INTO sys_menu (parent_id, name, path, component, perms, type, sort, status, deleted)
VALUES (@menu_property_project, '新增', NULL, NULL, 'property_management_property_project:add', 3, 1, 1, 0);
INSERT INTO sys_menu (parent_id, name, path, component, perms, type, sort, status, deleted)
VALUES (@menu_property_project, '修改', NULL, NULL, 'property_management_property_project:edit', 3, 2, 1, 0);
INSERT INTO sys_menu (parent_id, name, path, component, perms, type, sort, status, deleted)
VALUES (@menu_property_project, '删除', NULL, NULL, 'property_management_property_project:remove', 3, 3, 1, 0);
INSERT INTO sys_role_menu (role_id, menu_id, deleted) VALUES (1, @menu_property_project, 0);

-- 智慧物业管理系统 / 其他 / 楼栋档案（property_building）
INSERT INTO sys_menu (parent_id, name, path, component, perms, type, sort, status, deleted)
VALUES (@dir_grp_other, '楼栋档案', '/property_management/other/property_building/list', 'property_building/index', 'property_management_property_building:list', 2, 1, 1, 0);
SET @menu_property_building = LAST_INSERT_ID();
INSERT INTO sys_menu (parent_id, name, path, component, perms, type, sort, status, deleted)
VALUES (@menu_property_building, '新增', NULL, NULL, 'property_management_property_building:add', 3, 1, 1, 0);
INSERT INTO sys_menu (parent_id, name, path, component, perms, type, sort, status, deleted)
VALUES (@menu_property_building, '修改', NULL, NULL, 'property_management_property_building:edit', 3, 2, 1, 0);
INSERT INTO sys_menu (parent_id, name, path, component, perms, type, sort, status, deleted)
VALUES (@menu_property_building, '删除', NULL, NULL, 'property_management_property_building:remove', 3, 3, 1, 0);
INSERT INTO sys_role_menu (role_id, menu_id, deleted) VALUES (1, @menu_property_building, 0);

-- 智慧物业管理系统 / 基础资料 / 单元档案（property_unit）
INSERT INTO sys_menu (parent_id, name, path, component, perms, type, sort, status, deleted)
VALUES (@dir_grp_base, '单元档案', '/property_management/base/property_unit/list', 'property_unit/index', 'property_management_property_unit:list', 2, 1, 1, 0);
SET @menu_property_unit = LAST_INSERT_ID();
INSERT INTO sys_menu (parent_id, name, path, component, perms, type, sort, status, deleted)
VALUES (@menu_property_unit, '新增', NULL, NULL, 'property_management_property_unit:add', 3, 1, 1, 0);
INSERT INTO sys_menu (parent_id, name, path, component, perms, type, sort, status, deleted)
VALUES (@menu_property_unit, '修改', NULL, NULL, 'property_management_property_unit:edit', 3, 2, 1, 0);
INSERT INTO sys_menu (parent_id, name, path, component, perms, type, sort, status, deleted)
VALUES (@menu_property_unit, '删除', NULL, NULL, 'property_management_property_unit:remove', 3, 3, 1, 0);
INSERT INTO sys_role_menu (role_id, menu_id, deleted) VALUES (1, @menu_property_unit, 0);

-- 智慧物业管理系统 / 其他 / 房屋档案（property_house）
INSERT INTO sys_menu (parent_id, name, path, component, perms, type, sort, status, deleted)
VALUES (@dir_grp_other, '房屋档案', '/property_management/other/property_house/list', 'property_house/index', 'property_management_property_house:list', 2, 1, 1, 0);
SET @menu_property_house = LAST_INSERT_ID();
INSERT INTO sys_menu (parent_id, name, path, component, perms, type, sort, status, deleted)
VALUES (@menu_property_house, '新增', NULL, NULL, 'property_management_property_house:add', 3, 1, 1, 0);
INSERT INTO sys_menu (parent_id, name, path, component, perms, type, sort, status, deleted)
VALUES (@menu_property_house, '修改', NULL, NULL, 'property_management_property_house:edit', 3, 2, 1, 0);
INSERT INTO sys_menu (parent_id, name, path, component, perms, type, sort, status, deleted)
VALUES (@menu_property_house, '删除', NULL, NULL, 'property_management_property_house:remove', 3, 3, 1, 0);
INSERT INTO sys_role_menu (role_id, menu_id, deleted) VALUES (1, @menu_property_house, 0);

-- 智慧物业管理系统 / 其他 / 车位档案（property_parking）
INSERT INTO sys_menu (parent_id, name, path, component, perms, type, sort, status, deleted)
VALUES (@dir_grp_other, '车位档案', '/property_management/other/property_parking/list', 'property_parking/index', 'property_management_property_parking:list', 2, 1, 1, 0);
SET @menu_property_parking = LAST_INSERT_ID();
INSERT INTO sys_menu (parent_id, name, path, component, perms, type, sort, status, deleted)
VALUES (@menu_property_parking, '新增', NULL, NULL, 'property_management_property_parking:add', 3, 1, 1, 0);
INSERT INTO sys_menu (parent_id, name, path, component, perms, type, sort, status, deleted)
VALUES (@menu_property_parking, '修改', NULL, NULL, 'property_management_property_parking:edit', 3, 2, 1, 0);
INSERT INTO sys_menu (parent_id, name, path, component, perms, type, sort, status, deleted)
VALUES (@menu_property_parking, '删除', NULL, NULL, 'property_management_property_parking:remove', 3, 3, 1, 0);
INSERT INTO sys_role_menu (role_id, menu_id, deleted) VALUES (1, @menu_property_parking, 0);

-- 智慧物业管理系统 / 其他 / 住户档案（property_resident）
INSERT INTO sys_menu (parent_id, name, path, component, perms, type, sort, status, deleted)
VALUES (@dir_grp_other, '住户档案', '/property_management/other/property_resident/list', 'property_resident/index', 'property_management_property_resident:list', 2, 1, 1, 0);
SET @menu_property_resident = LAST_INSERT_ID();
INSERT INTO sys_menu (parent_id, name, path, component, perms, type, sort, status, deleted)
VALUES (@menu_property_resident, '新增', NULL, NULL, 'property_management_property_resident:add', 3, 1, 1, 0);
INSERT INTO sys_menu (parent_id, name, path, component, perms, type, sort, status, deleted)
VALUES (@menu_property_resident, '修改', NULL, NULL, 'property_management_property_resident:edit', 3, 2, 1, 0);
INSERT INTO sys_menu (parent_id, name, path, component, perms, type, sort, status, deleted)
VALUES (@menu_property_resident, '删除', NULL, NULL, 'property_management_property_resident:remove', 3, 3, 1, 0);
INSERT INTO sys_role_menu (role_id, menu_id, deleted) VALUES (1, @menu_property_resident, 0);

-- 智慧物业管理系统 / 其他 / 员工档案（property_staff）
INSERT INTO sys_menu (parent_id, name, path, component, perms, type, sort, status, deleted)
VALUES (@dir_grp_other, '员工档案', '/property_management/other/property_staff/list', 'property_staff/index', 'property_management_property_staff:list', 2, 1, 1, 0);
SET @menu_property_staff = LAST_INSERT_ID();
INSERT INTO sys_menu (parent_id, name, path, component, perms, type, sort, status, deleted)
VALUES (@menu_property_staff, '新增', NULL, NULL, 'property_management_property_staff:add', 3, 1, 1, 0);
INSERT INTO sys_menu (parent_id, name, path, component, perms, type, sort, status, deleted)
VALUES (@menu_property_staff, '修改', NULL, NULL, 'property_management_property_staff:edit', 3, 2, 1, 0);
INSERT INTO sys_menu (parent_id, name, path, component, perms, type, sort, status, deleted)
VALUES (@menu_property_staff, '删除', NULL, NULL, 'property_management_property_staff:remove', 3, 3, 1, 0);
INSERT INTO sys_role_menu (role_id, menu_id, deleted) VALUES (1, @menu_property_staff, 0);

-- 智慧物业管理系统 / 其他 / 房屋台账（property_house_ledger）
INSERT INTO sys_menu (parent_id, name, path, component, perms, type, sort, status, deleted)
VALUES (@dir_grp_other, '房屋台账', '/property_management/other/property_house_ledger/list', 'property_house_ledger/index', 'property_management_property_house_ledger:list', 2, 1, 1, 0);
SET @menu_property_house_ledger = LAST_INSERT_ID();
INSERT INTO sys_menu (parent_id, name, path, component, perms, type, sort, status, deleted)
VALUES (@menu_property_house_ledger, '新增', NULL, NULL, 'property_management_property_house_ledger:add', 3, 1, 1, 0);
INSERT INTO sys_menu (parent_id, name, path, component, perms, type, sort, status, deleted)
VALUES (@menu_property_house_ledger, '修改', NULL, NULL, 'property_management_property_house_ledger:edit', 3, 2, 1, 0);
INSERT INTO sys_menu (parent_id, name, path, component, perms, type, sort, status, deleted)
VALUES (@menu_property_house_ledger, '删除', NULL, NULL, 'property_management_property_house_ledger:remove', 3, 3, 1, 0);
INSERT INTO sys_role_menu (role_id, menu_id, deleted) VALUES (1, @menu_property_house_ledger, 0);

-- 智慧物业管理系统 / 其他 / 车位台账（property_parking_ledger）
INSERT INTO sys_menu (parent_id, name, path, component, perms, type, sort, status, deleted)
VALUES (@dir_grp_other, '车位台账', '/property_management/other/property_parking_ledger/list', 'property_parking_ledger/index', 'property_management_property_parking_ledger:list', 2, 1, 1, 0);
SET @menu_property_parking_ledger = LAST_INSERT_ID();
INSERT INTO sys_menu (parent_id, name, path, component, perms, type, sort, status, deleted)
VALUES (@menu_property_parking_ledger, '新增', NULL, NULL, 'property_management_property_parking_ledger:add', 3, 1, 1, 0);
INSERT INTO sys_menu (parent_id, name, path, component, perms, type, sort, status, deleted)
VALUES (@menu_property_parking_ledger, '修改', NULL, NULL, 'property_management_property_parking_ledger:edit', 3, 2, 1, 0);
INSERT INTO sys_menu (parent_id, name, path, component, perms, type, sort, status, deleted)
VALUES (@menu_property_parking_ledger, '删除', NULL, NULL, 'property_management_property_parking_ledger:remove', 3, 3, 1, 0);
INSERT INTO sys_role_menu (role_id, menu_id, deleted) VALUES (1, @menu_property_parking_ledger, 0);

-- 智慧物业管理系统 / 其他 / 商铺台账（property_shop）
INSERT INTO sys_menu (parent_id, name, path, component, perms, type, sort, status, deleted)
VALUES (@dir_grp_other, '商铺台账', '/property_management/other/property_shop/list', 'property_shop/index', 'property_management_property_shop:list', 2, 1, 1, 0);
SET @menu_property_shop = LAST_INSERT_ID();
INSERT INTO sys_menu (parent_id, name, path, component, perms, type, sort, status, deleted)
VALUES (@menu_property_shop, '新增', NULL, NULL, 'property_management_property_shop:add', 3, 1, 1, 0);
INSERT INTO sys_menu (parent_id, name, path, component, perms, type, sort, status, deleted)
VALUES (@menu_property_shop, '修改', NULL, NULL, 'property_management_property_shop:edit', 3, 2, 1, 0);
INSERT INTO sys_menu (parent_id, name, path, component, perms, type, sort, status, deleted)
VALUES (@menu_property_shop, '删除', NULL, NULL, 'property_management_property_shop:remove', 3, 3, 1, 0);
INSERT INTO sys_role_menu (role_id, menu_id, deleted) VALUES (1, @menu_property_shop, 0);

-- 智慧物业管理系统 / 其他 / 租赁合同（property_lease_contract）
INSERT INTO sys_menu (parent_id, name, path, component, perms, type, sort, status, deleted)
VALUES (@dir_grp_other, '租赁合同', '/property_management/other/property_lease_contract/list', 'property_lease_contract/index', 'property_management_property_lease_contract:list', 2, 1, 1, 0);
SET @menu_property_lease_contract = LAST_INSERT_ID();
INSERT INTO sys_menu (parent_id, name, path, component, perms, type, sort, status, deleted)
VALUES (@menu_property_lease_contract, '新增', NULL, NULL, 'property_management_property_lease_contract:add', 3, 1, 1, 0);
INSERT INTO sys_menu (parent_id, name, path, component, perms, type, sort, status, deleted)
VALUES (@menu_property_lease_contract, '修改', NULL, NULL, 'property_management_property_lease_contract:edit', 3, 2, 1, 0);
INSERT INTO sys_menu (parent_id, name, path, component, perms, type, sort, status, deleted)
VALUES (@menu_property_lease_contract, '删除', NULL, NULL, 'property_management_property_lease_contract:remove', 3, 3, 1, 0);
INSERT INTO sys_role_menu (role_id, menu_id, deleted) VALUES (1, @menu_property_lease_contract, 0);

-- 智慧物业管理系统 / 基础资料 / 房源状态变更（property_house_status）
INSERT INTO sys_menu (parent_id, name, path, component, perms, type, sort, status, deleted)
VALUES (@dir_grp_base, '房源状态变更', '/property_management/base/property_house_status/list', 'property_house_status/index', 'property_management_property_house_status:list', 2, 1, 1, 0);
SET @menu_property_house_status = LAST_INSERT_ID();
INSERT INTO sys_menu (parent_id, name, path, component, perms, type, sort, status, deleted)
VALUES (@menu_property_house_status, '新增', NULL, NULL, 'property_management_property_house_status:add', 3, 1, 1, 0);
INSERT INTO sys_menu (parent_id, name, path, component, perms, type, sort, status, deleted)
VALUES (@menu_property_house_status, '修改', NULL, NULL, 'property_management_property_house_status:edit', 3, 2, 1, 0);
INSERT INTO sys_menu (parent_id, name, path, component, perms, type, sort, status, deleted)
VALUES (@menu_property_house_status, '删除', NULL, NULL, 'property_management_property_house_status:remove', 3, 3, 1, 0);
INSERT INTO sys_role_menu (role_id, menu_id, deleted) VALUES (1, @menu_property_house_status, 0);

-- 智慧物业管理系统 / 其他 / 产权资料（property_title_document）
INSERT INTO sys_menu (parent_id, name, path, component, perms, type, sort, status, deleted)
VALUES (@dir_grp_other, '产权资料', '/property_management/other/property_title_document/list', 'property_title_document/index', 'property_management_property_title_document:list', 2, 1, 1, 0);
SET @menu_property_title_document = LAST_INSERT_ID();
INSERT INTO sys_menu (parent_id, name, path, component, perms, type, sort, status, deleted)
VALUES (@menu_property_title_document, '新增', NULL, NULL, 'property_management_property_title_document:add', 3, 1, 1, 0);
INSERT INTO sys_menu (parent_id, name, path, component, perms, type, sort, status, deleted)
VALUES (@menu_property_title_document, '修改', NULL, NULL, 'property_management_property_title_document:edit', 3, 2, 1, 0);
INSERT INTO sys_menu (parent_id, name, path, component, perms, type, sort, status, deleted)
VALUES (@menu_property_title_document, '删除', NULL, NULL, 'property_management_property_title_document:remove', 3, 3, 1, 0);
INSERT INTO sys_role_menu (role_id, menu_id, deleted) VALUES (1, @menu_property_title_document, 0);

-- 智慧物业管理系统 / 其他 / 业主档案（property_owner）
INSERT INTO sys_menu (parent_id, name, path, component, perms, type, sort, status, deleted)
VALUES (@dir_grp_other, '业主档案', '/property_management/other/property_owner/list', 'property_owner/index', 'property_management_property_owner:list', 2, 1, 1, 0);
SET @menu_property_owner = LAST_INSERT_ID();
INSERT INTO sys_menu (parent_id, name, path, component, perms, type, sort, status, deleted)
VALUES (@menu_property_owner, '新增', NULL, NULL, 'property_management_property_owner:add', 3, 1, 1, 0);
INSERT INTO sys_menu (parent_id, name, path, component, perms, type, sort, status, deleted)
VALUES (@menu_property_owner, '修改', NULL, NULL, 'property_management_property_owner:edit', 3, 2, 1, 0);
INSERT INTO sys_menu (parent_id, name, path, component, perms, type, sort, status, deleted)
VALUES (@menu_property_owner, '删除', NULL, NULL, 'property_management_property_owner:remove', 3, 3, 1, 0);
INSERT INTO sys_role_menu (role_id, menu_id, deleted) VALUES (1, @menu_property_owner, 0);

-- 智慧物业管理系统 / 其他 / 家庭成员（property_family_member）
INSERT INTO sys_menu (parent_id, name, path, component, perms, type, sort, status, deleted)
VALUES (@dir_grp_other, '家庭成员', '/property_management/other/property_family_member/list', 'property_family_member/index', 'property_management_property_family_member:list', 2, 1, 1, 0);
SET @menu_property_family_member = LAST_INSERT_ID();
INSERT INTO sys_menu (parent_id, name, path, component, perms, type, sort, status, deleted)
VALUES (@menu_property_family_member, '新增', NULL, NULL, 'property_management_property_family_member:add', 3, 1, 1, 0);
INSERT INTO sys_menu (parent_id, name, path, component, perms, type, sort, status, deleted)
VALUES (@menu_property_family_member, '修改', NULL, NULL, 'property_management_property_family_member:edit', 3, 2, 1, 0);
INSERT INTO sys_menu (parent_id, name, path, component, perms, type, sort, status, deleted)
VALUES (@menu_property_family_member, '删除', NULL, NULL, 'property_management_property_family_member:remove', 3, 3, 1, 0);
INSERT INTO sys_role_menu (role_id, menu_id, deleted) VALUES (1, @menu_property_family_member, 0);

-- 智慧物业管理系统 / 其他 / 业主报修（property_repair）
INSERT INTO sys_menu (parent_id, name, path, component, perms, type, sort, status, deleted)
VALUES (@dir_grp_other, '业主报修', '/property_management/other/property_repair/list', 'property_repair/index', 'property_management_property_repair:list', 2, 1, 1, 0);
SET @menu_property_repair = LAST_INSERT_ID();
INSERT INTO sys_menu (parent_id, name, path, component, perms, type, sort, status, deleted)
VALUES (@menu_property_repair, '新增', NULL, NULL, 'property_management_property_repair:add', 3, 1, 1, 0);
INSERT INTO sys_menu (parent_id, name, path, component, perms, type, sort, status, deleted)
VALUES (@menu_property_repair, '修改', NULL, NULL, 'property_management_property_repair:edit', 3, 2, 1, 0);
INSERT INTO sys_menu (parent_id, name, path, component, perms, type, sort, status, deleted)
VALUES (@menu_property_repair, '删除', NULL, NULL, 'property_management_property_repair:remove', 3, 3, 1, 0);
INSERT INTO sys_role_menu (role_id, menu_id, deleted) VALUES (1, @menu_property_repair, 0);

-- 智慧物业管理系统 / 其他 / 投诉建议（property_complaint）
INSERT INTO sys_menu (parent_id, name, path, component, perms, type, sort, status, deleted)
VALUES (@dir_grp_other, '投诉建议', '/property_management/other/property_complaint/list', 'property_complaint/index', 'property_management_property_complaint:list', 2, 1, 1, 0);
SET @menu_property_complaint = LAST_INSERT_ID();
INSERT INTO sys_menu (parent_id, name, path, component, perms, type, sort, status, deleted)
VALUES (@menu_property_complaint, '新增', NULL, NULL, 'property_management_property_complaint:add', 3, 1, 1, 0);
INSERT INTO sys_menu (parent_id, name, path, component, perms, type, sort, status, deleted)
VALUES (@menu_property_complaint, '修改', NULL, NULL, 'property_management_property_complaint:edit', 3, 2, 1, 0);
INSERT INTO sys_menu (parent_id, name, path, component, perms, type, sort, status, deleted)
VALUES (@menu_property_complaint, '删除', NULL, NULL, 'property_management_property_complaint:remove', 3, 3, 1, 0);
INSERT INTO sys_role_menu (role_id, menu_id, deleted) VALUES (1, @menu_property_complaint, 0);

-- 智慧物业管理系统 / 其他 / 服务申请（property_service_request）
INSERT INTO sys_menu (parent_id, name, path, component, perms, type, sort, status, deleted)
VALUES (@dir_grp_other, '服务申请', '/property_management/other/property_service_request/list', 'property_service_request/index', 'property_management_property_service_request:list', 2, 1, 1, 0);
SET @menu_property_service_request = LAST_INSERT_ID();
INSERT INTO sys_menu (parent_id, name, path, component, perms, type, sort, status, deleted)
VALUES (@menu_property_service_request, '新增', NULL, NULL, 'property_management_property_service_request:add', 3, 1, 1, 0);
INSERT INTO sys_menu (parent_id, name, path, component, perms, type, sort, status, deleted)
VALUES (@menu_property_service_request, '修改', NULL, NULL, 'property_management_property_service_request:edit', 3, 2, 1, 0);
INSERT INTO sys_menu (parent_id, name, path, component, perms, type, sort, status, deleted)
VALUES (@menu_property_service_request, '删除', NULL, NULL, 'property_management_property_service_request:remove', 3, 3, 1, 0);
INSERT INTO sys_role_menu (role_id, menu_id, deleted) VALUES (1, @menu_property_service_request, 0);

-- 智慧物业管理系统 / 其他 / 访客登记（property_visitor）
INSERT INTO sys_menu (parent_id, name, path, component, perms, type, sort, status, deleted)
VALUES (@dir_grp_other, '访客登记', '/property_management/other/property_visitor/list', 'property_visitor/index', 'property_management_property_visitor:list', 2, 1, 1, 0);
SET @menu_property_visitor = LAST_INSERT_ID();
INSERT INTO sys_menu (parent_id, name, path, component, perms, type, sort, status, deleted)
VALUES (@menu_property_visitor, '新增', NULL, NULL, 'property_management_property_visitor:add', 3, 1, 1, 0);
INSERT INTO sys_menu (parent_id, name, path, component, perms, type, sort, status, deleted)
VALUES (@menu_property_visitor, '修改', NULL, NULL, 'property_management_property_visitor:edit', 3, 2, 1, 0);
INSERT INTO sys_menu (parent_id, name, path, component, perms, type, sort, status, deleted)
VALUES (@menu_property_visitor, '删除', NULL, NULL, 'property_management_property_visitor:remove', 3, 3, 1, 0);
INSERT INTO sys_role_menu (role_id, menu_id, deleted) VALUES (1, @menu_property_visitor, 0);

-- 智慧物业管理系统 / 其他 / 服务评价（property_service_review）
INSERT INTO sys_menu (parent_id, name, path, component, perms, type, sort, status, deleted)
VALUES (@dir_grp_other, '服务评价', '/property_management/other/property_service_review/list', 'property_service_review/index', 'property_management_property_service_review:list', 2, 1, 1, 0);
SET @menu_property_service_review = LAST_INSERT_ID();
INSERT INTO sys_menu (parent_id, name, path, component, perms, type, sort, status, deleted)
VALUES (@menu_property_service_review, '新增', NULL, NULL, 'property_management_property_service_review:add', 3, 1, 1, 0);
INSERT INTO sys_menu (parent_id, name, path, component, perms, type, sort, status, deleted)
VALUES (@menu_property_service_review, '修改', NULL, NULL, 'property_management_property_service_review:edit', 3, 2, 1, 0);
INSERT INTO sys_menu (parent_id, name, path, component, perms, type, sort, status, deleted)
VALUES (@menu_property_service_review, '删除', NULL, NULL, 'property_management_property_service_review:remove', 3, 3, 1, 0);
INSERT INTO sys_role_menu (role_id, menu_id, deleted) VALUES (1, @menu_property_service_review, 0);

-- 智慧物业管理系统 / 计费管理 / 收费项目（property_fee_item）
INSERT INTO sys_menu (parent_id, name, path, component, perms, type, sort, status, deleted)
VALUES (@dir_grp_charge, '收费项目', '/property_management/charge/property_fee_item/list', 'property_fee_item/index', 'property_management_property_fee_item:list', 2, 1, 1, 0);
SET @menu_property_fee_item = LAST_INSERT_ID();
INSERT INTO sys_menu (parent_id, name, path, component, perms, type, sort, status, deleted)
VALUES (@menu_property_fee_item, '新增', NULL, NULL, 'property_management_property_fee_item:add', 3, 1, 1, 0);
INSERT INTO sys_menu (parent_id, name, path, component, perms, type, sort, status, deleted)
VALUES (@menu_property_fee_item, '修改', NULL, NULL, 'property_management_property_fee_item:edit', 3, 2, 1, 0);
INSERT INTO sys_menu (parent_id, name, path, component, perms, type, sort, status, deleted)
VALUES (@menu_property_fee_item, '删除', NULL, NULL, 'property_management_property_fee_item:remove', 3, 3, 1, 0);
INSERT INTO sys_role_menu (role_id, menu_id, deleted) VALUES (1, @menu_property_fee_item, 0);

-- 智慧物业管理系统 / 计费管理 / 收费标准（property_fee_standard）
INSERT INTO sys_menu (parent_id, name, path, component, perms, type, sort, status, deleted)
VALUES (@dir_grp_charge, '收费标准', '/property_management/charge/property_fee_standard/list', 'property_fee_standard/index', 'property_management_property_fee_standard:list', 2, 1, 1, 0);
SET @menu_property_fee_standard = LAST_INSERT_ID();
INSERT INTO sys_menu (parent_id, name, path, component, perms, type, sort, status, deleted)
VALUES (@menu_property_fee_standard, '新增', NULL, NULL, 'property_management_property_fee_standard:add', 3, 1, 1, 0);
INSERT INTO sys_menu (parent_id, name, path, component, perms, type, sort, status, deleted)
VALUES (@menu_property_fee_standard, '修改', NULL, NULL, 'property_management_property_fee_standard:edit', 3, 2, 1, 0);
INSERT INTO sys_menu (parent_id, name, path, component, perms, type, sort, status, deleted)
VALUES (@menu_property_fee_standard, '删除', NULL, NULL, 'property_management_property_fee_standard:remove', 3, 3, 1, 0);
INSERT INTO sys_role_menu (role_id, menu_id, deleted) VALUES (1, @menu_property_fee_standard, 0);

-- 智慧物业管理系统 / 计费管理 / 物业费账单（property_fee_bill）
INSERT INTO sys_menu (parent_id, name, path, component, perms, type, sort, status, deleted)
VALUES (@dir_grp_charge, '物业费账单', '/property_management/charge/property_fee_bill/list', 'property_fee_bill/index', 'property_management_property_fee_bill:list', 2, 1, 1, 0);
SET @menu_property_fee_bill = LAST_INSERT_ID();
INSERT INTO sys_menu (parent_id, name, path, component, perms, type, sort, status, deleted)
VALUES (@menu_property_fee_bill, '新增', NULL, NULL, 'property_management_property_fee_bill:add', 3, 1, 1, 0);
INSERT INTO sys_menu (parent_id, name, path, component, perms, type, sort, status, deleted)
VALUES (@menu_property_fee_bill, '修改', NULL, NULL, 'property_management_property_fee_bill:edit', 3, 2, 1, 0);
INSERT INTO sys_menu (parent_id, name, path, component, perms, type, sort, status, deleted)
VALUES (@menu_property_fee_bill, '删除', NULL, NULL, 'property_management_property_fee_bill:remove', 3, 3, 1, 0);
INSERT INTO sys_role_menu (role_id, menu_id, deleted) VALUES (1, @menu_property_fee_bill, 0);

-- 智慧物业管理系统 / 计费管理 / 代收账单（property_utility_bill）
INSERT INTO sys_menu (parent_id, name, path, component, perms, type, sort, status, deleted)
VALUES (@dir_grp_charge, '代收账单', '/property_management/charge/property_utility_bill/list', 'property_utility_bill/index', 'property_management_property_utility_bill:list', 2, 1, 1, 0);
SET @menu_property_utility_bill = LAST_INSERT_ID();
INSERT INTO sys_menu (parent_id, name, path, component, perms, type, sort, status, deleted)
VALUES (@menu_property_utility_bill, '新增', NULL, NULL, 'property_management_property_utility_bill:add', 3, 1, 1, 0);
INSERT INTO sys_menu (parent_id, name, path, component, perms, type, sort, status, deleted)
VALUES (@menu_property_utility_bill, '修改', NULL, NULL, 'property_management_property_utility_bill:edit', 3, 2, 1, 0);
INSERT INTO sys_menu (parent_id, name, path, component, perms, type, sort, status, deleted)
VALUES (@menu_property_utility_bill, '删除', NULL, NULL, 'property_management_property_utility_bill:remove', 3, 3, 1, 0);
INSERT INTO sys_role_menu (role_id, menu_id, deleted) VALUES (1, @menu_property_utility_bill, 0);

-- 智慧物业管理系统 / 计费管理 / 收款记录（property_payment）
INSERT INTO sys_menu (parent_id, name, path, component, perms, type, sort, status, deleted)
VALUES (@dir_grp_charge, '收款记录', '/property_management/charge/property_payment/list', 'property_payment/index', 'property_management_property_payment:list', 2, 1, 1, 0);
SET @menu_property_payment = LAST_INSERT_ID();
INSERT INTO sys_menu (parent_id, name, path, component, perms, type, sort, status, deleted)
VALUES (@menu_property_payment, '新增', NULL, NULL, 'property_management_property_payment:add', 3, 1, 1, 0);
INSERT INTO sys_menu (parent_id, name, path, component, perms, type, sort, status, deleted)
VALUES (@menu_property_payment, '修改', NULL, NULL, 'property_management_property_payment:edit', 3, 2, 1, 0);
INSERT INTO sys_menu (parent_id, name, path, component, perms, type, sort, status, deleted)
VALUES (@menu_property_payment, '删除', NULL, NULL, 'property_management_property_payment:remove', 3, 3, 1, 0);
INSERT INTO sys_role_menu (role_id, menu_id, deleted) VALUES (1, @menu_property_payment, 0);

-- 智慧物业管理系统 / 其他 / 欠费催缴（property_arrears）
INSERT INTO sys_menu (parent_id, name, path, component, perms, type, sort, status, deleted)
VALUES (@dir_grp_other, '欠费催缴', '/property_management/other/property_arrears/list', 'property_arrears/index', 'property_management_property_arrears:list', 2, 1, 1, 0);
SET @menu_property_arrears = LAST_INSERT_ID();
INSERT INTO sys_menu (parent_id, name, path, component, perms, type, sort, status, deleted)
VALUES (@menu_property_arrears, '新增', NULL, NULL, 'property_management_property_arrears:add', 3, 1, 1, 0);
INSERT INTO sys_menu (parent_id, name, path, component, perms, type, sort, status, deleted)
VALUES (@menu_property_arrears, '修改', NULL, NULL, 'property_management_property_arrears:edit', 3, 2, 1, 0);
INSERT INTO sys_menu (parent_id, name, path, component, perms, type, sort, status, deleted)
VALUES (@menu_property_arrears, '删除', NULL, NULL, 'property_management_property_arrears:remove', 3, 3, 1, 0);
INSERT INTO sys_role_menu (role_id, menu_id, deleted) VALUES (1, @menu_property_arrears, 0);

-- 智慧物业管理系统 / 其他 / 发票管理（property_invoice）
INSERT INTO sys_menu (parent_id, name, path, component, perms, type, sort, status, deleted)
VALUES (@dir_grp_other, '发票管理', '/property_management/other/property_invoice/list', 'property_invoice/index', 'property_management_property_invoice:list', 2, 1, 1, 0);
SET @menu_property_invoice = LAST_INSERT_ID();
INSERT INTO sys_menu (parent_id, name, path, component, perms, type, sort, status, deleted)
VALUES (@menu_property_invoice, '新增', NULL, NULL, 'property_management_property_invoice:add', 3, 1, 1, 0);
INSERT INTO sys_menu (parent_id, name, path, component, perms, type, sort, status, deleted)
VALUES (@menu_property_invoice, '修改', NULL, NULL, 'property_management_property_invoice:edit', 3, 2, 1, 0);
INSERT INTO sys_menu (parent_id, name, path, component, perms, type, sort, status, deleted)
VALUES (@menu_property_invoice, '删除', NULL, NULL, 'property_management_property_invoice:remove', 3, 3, 1, 0);
INSERT INTO sys_role_menu (role_id, menu_id, deleted) VALUES (1, @menu_property_invoice, 0);

-- 智慧物业管理系统 / 其他 / 退款管理（property_refund）
INSERT INTO sys_menu (parent_id, name, path, component, perms, type, sort, status, deleted)
VALUES (@dir_grp_other, '退款管理', '/property_management/other/property_refund/list', 'property_refund/index', 'property_management_property_refund:list', 2, 1, 1, 0);
SET @menu_property_refund = LAST_INSERT_ID();
INSERT INTO sys_menu (parent_id, name, path, component, perms, type, sort, status, deleted)
VALUES (@menu_property_refund, '新增', NULL, NULL, 'property_management_property_refund:add', 3, 1, 1, 0);
INSERT INTO sys_menu (parent_id, name, path, component, perms, type, sort, status, deleted)
VALUES (@menu_property_refund, '修改', NULL, NULL, 'property_management_property_refund:edit', 3, 2, 1, 0);
INSERT INTO sys_menu (parent_id, name, path, component, perms, type, sort, status, deleted)
VALUES (@menu_property_refund, '删除', NULL, NULL, 'property_management_property_refund:remove', 3, 3, 1, 0);
INSERT INTO sys_role_menu (role_id, menu_id, deleted) VALUES (1, @menu_property_refund, 0);

-- 智慧物业管理系统 / 其他 / 设备台账（property_equipment）
INSERT INTO sys_menu (parent_id, name, path, component, perms, type, sort, status, deleted)
VALUES (@dir_grp_other, '设备台账', '/property_management/other/property_equipment/list', 'property_equipment/index', 'property_management_property_equipment:list', 2, 1, 1, 0);
SET @menu_property_equipment = LAST_INSERT_ID();
INSERT INTO sys_menu (parent_id, name, path, component, perms, type, sort, status, deleted)
VALUES (@menu_property_equipment, '新增', NULL, NULL, 'property_management_property_equipment:add', 3, 1, 1, 0);
INSERT INTO sys_menu (parent_id, name, path, component, perms, type, sort, status, deleted)
VALUES (@menu_property_equipment, '修改', NULL, NULL, 'property_management_property_equipment:edit', 3, 2, 1, 0);
INSERT INTO sys_menu (parent_id, name, path, component, perms, type, sort, status, deleted)
VALUES (@menu_property_equipment, '删除', NULL, NULL, 'property_management_property_equipment:remove', 3, 3, 1, 0);
INSERT INTO sys_role_menu (role_id, menu_id, deleted) VALUES (1, @menu_property_equipment, 0);

-- 智慧物业管理系统 / 其他 / 设备分类（property_equipment_category）
INSERT INTO sys_menu (parent_id, name, path, component, perms, type, sort, status, deleted)
VALUES (@dir_grp_other, '设备分类', '/property_management/other/property_equipment_category/list', 'property_equipment_category/index', 'property_management_property_equipment_category:list', 2, 1, 1, 0);
SET @menu_property_equipment_category = LAST_INSERT_ID();
INSERT INTO sys_menu (parent_id, name, path, component, perms, type, sort, status, deleted)
VALUES (@menu_property_equipment_category, '新增', NULL, NULL, 'property_management_property_equipment_category:add', 3, 1, 1, 0);
INSERT INTO sys_menu (parent_id, name, path, component, perms, type, sort, status, deleted)
VALUES (@menu_property_equipment_category, '修改', NULL, NULL, 'property_management_property_equipment_category:edit', 3, 2, 1, 0);
INSERT INTO sys_menu (parent_id, name, path, component, perms, type, sort, status, deleted)
VALUES (@menu_property_equipment_category, '删除', NULL, NULL, 'property_management_property_equipment_category:remove', 3, 3, 1, 0);
INSERT INTO sys_role_menu (role_id, menu_id, deleted) VALUES (1, @menu_property_equipment_category, 0);

-- 智慧物业管理系统 / 其他 / 维保计划（property_maintenance_plan）
INSERT INTO sys_menu (parent_id, name, path, component, perms, type, sort, status, deleted)
VALUES (@dir_grp_other, '维保计划', '/property_management/other/property_maintenance_plan/list', 'property_maintenance_plan/index', 'property_management_property_maintenance_plan:list', 2, 1, 1, 0);
SET @menu_property_maintenance_plan = LAST_INSERT_ID();
INSERT INTO sys_menu (parent_id, name, path, component, perms, type, sort, status, deleted)
VALUES (@menu_property_maintenance_plan, '新增', NULL, NULL, 'property_management_property_maintenance_plan:add', 3, 1, 1, 0);
INSERT INTO sys_menu (parent_id, name, path, component, perms, type, sort, status, deleted)
VALUES (@menu_property_maintenance_plan, '修改', NULL, NULL, 'property_management_property_maintenance_plan:edit', 3, 2, 1, 0);
INSERT INTO sys_menu (parent_id, name, path, component, perms, type, sort, status, deleted)
VALUES (@menu_property_maintenance_plan, '删除', NULL, NULL, 'property_management_property_maintenance_plan:remove', 3, 3, 1, 0);
INSERT INTO sys_role_menu (role_id, menu_id, deleted) VALUES (1, @menu_property_maintenance_plan, 0);

-- 智慧物业管理系统 / 其他 / 维保记录（property_maintenance_record）
INSERT INTO sys_menu (parent_id, name, path, component, perms, type, sort, status, deleted)
VALUES (@dir_grp_other, '维保记录', '/property_management/other/property_maintenance_record/list', 'property_maintenance_record/index', 'property_management_property_maintenance_record:list', 2, 1, 1, 0);
SET @menu_property_maintenance_record = LAST_INSERT_ID();
INSERT INTO sys_menu (parent_id, name, path, component, perms, type, sort, status, deleted)
VALUES (@menu_property_maintenance_record, '新增', NULL, NULL, 'property_management_property_maintenance_record:add', 3, 1, 1, 0);
INSERT INTO sys_menu (parent_id, name, path, component, perms, type, sort, status, deleted)
VALUES (@menu_property_maintenance_record, '修改', NULL, NULL, 'property_management_property_maintenance_record:edit', 3, 2, 1, 0);
INSERT INTO sys_menu (parent_id, name, path, component, perms, type, sort, status, deleted)
VALUES (@menu_property_maintenance_record, '删除', NULL, NULL, 'property_management_property_maintenance_record:remove', 3, 3, 1, 0);
INSERT INTO sys_role_menu (role_id, menu_id, deleted) VALUES (1, @menu_property_maintenance_record, 0);

-- 智慧物业管理系统 / 其他 / 巡检记录（property_inspection）
INSERT INTO sys_menu (parent_id, name, path, component, perms, type, sort, status, deleted)
VALUES (@dir_grp_other, '巡检记录', '/property_management/other/property_inspection/list', 'property_inspection/index', 'property_management_property_inspection:list', 2, 1, 1, 0);
SET @menu_property_inspection = LAST_INSERT_ID();
INSERT INTO sys_menu (parent_id, name, path, component, perms, type, sort, status, deleted)
VALUES (@menu_property_inspection, '新增', NULL, NULL, 'property_management_property_inspection:add', 3, 1, 1, 0);
INSERT INTO sys_menu (parent_id, name, path, component, perms, type, sort, status, deleted)
VALUES (@menu_property_inspection, '修改', NULL, NULL, 'property_management_property_inspection:edit', 3, 2, 1, 0);
INSERT INTO sys_menu (parent_id, name, path, component, perms, type, sort, status, deleted)
VALUES (@menu_property_inspection, '删除', NULL, NULL, 'property_management_property_inspection:remove', 3, 3, 1, 0);
INSERT INTO sys_role_menu (role_id, menu_id, deleted) VALUES (1, @menu_property_inspection, 0);

-- 智慧物业管理系统 / 订单管理 / 维修工单（property_repair_order）
INSERT INTO sys_menu (parent_id, name, path, component, perms, type, sort, status, deleted)
VALUES (@dir_grp_order, '维修工单', '/property_management/order/property_repair_order/list', 'property_repair_order/index', 'property_management_property_repair_order:list', 2, 1, 1, 0);
SET @menu_property_repair_order = LAST_INSERT_ID();
INSERT INTO sys_menu (parent_id, name, path, component, perms, type, sort, status, deleted)
VALUES (@menu_property_repair_order, '新增', NULL, NULL, 'property_management_property_repair_order:add', 3, 1, 1, 0);
INSERT INTO sys_menu (parent_id, name, path, component, perms, type, sort, status, deleted)
VALUES (@menu_property_repair_order, '修改', NULL, NULL, 'property_management_property_repair_order:edit', 3, 2, 1, 0);
INSERT INTO sys_menu (parent_id, name, path, component, perms, type, sort, status, deleted)
VALUES (@menu_property_repair_order, '删除', NULL, NULL, 'property_management_property_repair_order:remove', 3, 3, 1, 0);
INSERT INTO sys_role_menu (role_id, menu_id, deleted) VALUES (1, @menu_property_repair_order, 0);

-- 智慧物业管理系统 / 其他 / 门禁管理（property_access_control）
INSERT INTO sys_menu (parent_id, name, path, component, perms, type, sort, status, deleted)
VALUES (@dir_grp_other, '门禁管理', '/property_management/other/property_access_control/list', 'property_access_control/index', 'property_management_property_access_control:list', 2, 1, 1, 0);
SET @menu_property_access_control = LAST_INSERT_ID();
INSERT INTO sys_menu (parent_id, name, path, component, perms, type, sort, status, deleted)
VALUES (@menu_property_access_control, '新增', NULL, NULL, 'property_management_property_access_control:add', 3, 1, 1, 0);
INSERT INTO sys_menu (parent_id, name, path, component, perms, type, sort, status, deleted)
VALUES (@menu_property_access_control, '修改', NULL, NULL, 'property_management_property_access_control:edit', 3, 2, 1, 0);
INSERT INTO sys_menu (parent_id, name, path, component, perms, type, sort, status, deleted)
VALUES (@menu_property_access_control, '删除', NULL, NULL, 'property_management_property_access_control:remove', 3, 3, 1, 0);
INSERT INTO sys_role_menu (role_id, menu_id, deleted) VALUES (1, @menu_property_access_control, 0);

-- 智慧物业管理系统 / 巡逻防控 / 巡逻路线（property_patrol_route）
INSERT INTO sys_menu (parent_id, name, path, component, perms, type, sort, status, deleted)
VALUES (@dir_grp_xlfk, '巡逻路线', '/property_management/xlfk/property_patrol_route/list', 'property_patrol_route/index', 'property_management_property_patrol_route:list', 2, 1, 1, 0);
SET @menu_property_patrol_route = LAST_INSERT_ID();
INSERT INTO sys_menu (parent_id, name, path, component, perms, type, sort, status, deleted)
VALUES (@menu_property_patrol_route, '新增', NULL, NULL, 'property_management_property_patrol_route:add', 3, 1, 1, 0);
INSERT INTO sys_menu (parent_id, name, path, component, perms, type, sort, status, deleted)
VALUES (@menu_property_patrol_route, '修改', NULL, NULL, 'property_management_property_patrol_route:edit', 3, 2, 1, 0);
INSERT INTO sys_menu (parent_id, name, path, component, perms, type, sort, status, deleted)
VALUES (@menu_property_patrol_route, '删除', NULL, NULL, 'property_management_property_patrol_route:remove', 3, 3, 1, 0);
INSERT INTO sys_role_menu (role_id, menu_id, deleted) VALUES (1, @menu_property_patrol_route, 0);

-- 智慧物业管理系统 / 巡逻防控 / 巡逻记录（property_patrol_record）
INSERT INTO sys_menu (parent_id, name, path, component, perms, type, sort, status, deleted)
VALUES (@dir_grp_xlfk, '巡逻记录', '/property_management/xlfk/property_patrol_record/list', 'property_patrol_record/index', 'property_management_property_patrol_record:list', 2, 1, 1, 0);
SET @menu_property_patrol_record = LAST_INSERT_ID();
INSERT INTO sys_menu (parent_id, name, path, component, perms, type, sort, status, deleted)
VALUES (@menu_property_patrol_record, '新增', NULL, NULL, 'property_management_property_patrol_record:add', 3, 1, 1, 0);
INSERT INTO sys_menu (parent_id, name, path, component, perms, type, sort, status, deleted)
VALUES (@menu_property_patrol_record, '修改', NULL, NULL, 'property_management_property_patrol_record:edit', 3, 2, 1, 0);
INSERT INTO sys_menu (parent_id, name, path, component, perms, type, sort, status, deleted)
VALUES (@menu_property_patrol_record, '删除', NULL, NULL, 'property_management_property_patrol_record:remove', 3, 3, 1, 0);
INSERT INTO sys_role_menu (role_id, menu_id, deleted) VALUES (1, @menu_property_patrol_record, 0);

-- 智慧物业管理系统 / 调度作业 / 车辆出入（property_vehicle_access）
INSERT INTO sys_menu (parent_id, name, path, component, perms, type, sort, status, deleted)
VALUES (@dir_grp_dispatch, '车辆出入', '/property_management/dispatch/property_vehicle_access/list', 'property_vehicle_access/index', 'property_management_property_vehicle_access:list', 2, 1, 1, 0);
SET @menu_property_vehicle_access = LAST_INSERT_ID();
INSERT INTO sys_menu (parent_id, name, path, component, perms, type, sort, status, deleted)
VALUES (@menu_property_vehicle_access, '新增', NULL, NULL, 'property_management_property_vehicle_access:add', 3, 1, 1, 0);
INSERT INTO sys_menu (parent_id, name, path, component, perms, type, sort, status, deleted)
VALUES (@menu_property_vehicle_access, '修改', NULL, NULL, 'property_management_property_vehicle_access:edit', 3, 2, 1, 0);
INSERT INTO sys_menu (parent_id, name, path, component, perms, type, sort, status, deleted)
VALUES (@menu_property_vehicle_access, '删除', NULL, NULL, 'property_management_property_vehicle_access:remove', 3, 3, 1, 0);
INSERT INTO sys_role_menu (role_id, menu_id, deleted) VALUES (1, @menu_property_vehicle_access, 0);

-- 智慧物业管理系统 / 其他 / 异常事件（property_abnormal_event）
INSERT INTO sys_menu (parent_id, name, path, component, perms, type, sort, status, deleted)
VALUES (@dir_grp_other, '异常事件', '/property_management/other/property_abnormal_event/list', 'property_abnormal_event/index', 'property_management_property_abnormal_event:list', 2, 1, 1, 0);
SET @menu_property_abnormal_event = LAST_INSERT_ID();
INSERT INTO sys_menu (parent_id, name, path, component, perms, type, sort, status, deleted)
VALUES (@menu_property_abnormal_event, '新增', NULL, NULL, 'property_management_property_abnormal_event:add', 3, 1, 1, 0);
INSERT INTO sys_menu (parent_id, name, path, component, perms, type, sort, status, deleted)
VALUES (@menu_property_abnormal_event, '修改', NULL, NULL, 'property_management_property_abnormal_event:edit', 3, 2, 1, 0);
INSERT INTO sys_menu (parent_id, name, path, component, perms, type, sort, status, deleted)
VALUES (@menu_property_abnormal_event, '删除', NULL, NULL, 'property_management_property_abnormal_event:remove', 3, 3, 1, 0);
INSERT INTO sys_role_menu (role_id, menu_id, deleted) VALUES (1, @menu_property_abnormal_event, 0);

-- 智慧物业管理系统 / 其他 / 保洁区域（property_cleaning_area）
INSERT INTO sys_menu (parent_id, name, path, component, perms, type, sort, status, deleted)
VALUES (@dir_grp_other, '保洁区域', '/property_management/other/property_cleaning_area/list', 'property_cleaning_area/index', 'property_management_property_cleaning_area:list', 2, 1, 1, 0);
SET @menu_property_cleaning_area = LAST_INSERT_ID();
INSERT INTO sys_menu (parent_id, name, path, component, perms, type, sort, status, deleted)
VALUES (@menu_property_cleaning_area, '新增', NULL, NULL, 'property_management_property_cleaning_area:add', 3, 1, 1, 0);
INSERT INTO sys_menu (parent_id, name, path, component, perms, type, sort, status, deleted)
VALUES (@menu_property_cleaning_area, '修改', NULL, NULL, 'property_management_property_cleaning_area:edit', 3, 2, 1, 0);
INSERT INTO sys_menu (parent_id, name, path, component, perms, type, sort, status, deleted)
VALUES (@menu_property_cleaning_area, '删除', NULL, NULL, 'property_management_property_cleaning_area:remove', 3, 3, 1, 0);
INSERT INTO sys_role_menu (role_id, menu_id, deleted) VALUES (1, @menu_property_cleaning_area, 0);

-- 智慧物业管理系统 / 调度作业 / 保洁任务（property_cleaning_task）
INSERT INTO sys_menu (parent_id, name, path, component, perms, type, sort, status, deleted)
VALUES (@dir_grp_dispatch, '保洁任务', '/property_management/dispatch/property_cleaning_task/list', 'property_cleaning_task/index', 'property_management_property_cleaning_task:list', 2, 1, 1, 0);
SET @menu_property_cleaning_task = LAST_INSERT_ID();
INSERT INTO sys_menu (parent_id, name, path, component, perms, type, sort, status, deleted)
VALUES (@menu_property_cleaning_task, '新增', NULL, NULL, 'property_management_property_cleaning_task:add', 3, 1, 1, 0);
INSERT INTO sys_menu (parent_id, name, path, component, perms, type, sort, status, deleted)
VALUES (@menu_property_cleaning_task, '修改', NULL, NULL, 'property_management_property_cleaning_task:edit', 3, 2, 1, 0);
INSERT INTO sys_menu (parent_id, name, path, component, perms, type, sort, status, deleted)
VALUES (@menu_property_cleaning_task, '删除', NULL, NULL, 'property_management_property_cleaning_task:remove', 3, 3, 1, 0);
INSERT INTO sys_role_menu (role_id, menu_id, deleted) VALUES (1, @menu_property_cleaning_task, 0);

-- 智慧物业管理系统 / 其他 / 绿化养护（property_greening）
INSERT INTO sys_menu (parent_id, name, path, component, perms, type, sort, status, deleted)
VALUES (@dir_grp_other, '绿化养护', '/property_management/other/property_greening/list', 'property_greening/index', 'property_management_property_greening:list', 2, 1, 1, 0);
SET @menu_property_greening = LAST_INSERT_ID();
INSERT INTO sys_menu (parent_id, name, path, component, perms, type, sort, status, deleted)
VALUES (@menu_property_greening, '新增', NULL, NULL, 'property_management_property_greening:add', 3, 1, 1, 0);
INSERT INTO sys_menu (parent_id, name, path, component, perms, type, sort, status, deleted)
VALUES (@menu_property_greening, '修改', NULL, NULL, 'property_management_property_greening:edit', 3, 2, 1, 0);
INSERT INTO sys_menu (parent_id, name, path, component, perms, type, sort, status, deleted)
VALUES (@menu_property_greening, '删除', NULL, NULL, 'property_management_property_greening:remove', 3, 3, 1, 0);
INSERT INTO sys_role_menu (role_id, menu_id, deleted) VALUES (1, @menu_property_greening, 0);

-- 智慧物业管理系统 / 其他 / 垃圾清运（property_waste_collection）
INSERT INTO sys_menu (parent_id, name, path, component, perms, type, sort, status, deleted)
VALUES (@dir_grp_other, '垃圾清运', '/property_management/other/property_waste_collection/list', 'property_waste_collection/index', 'property_management_property_waste_collection:list', 2, 1, 1, 0);
SET @menu_property_waste_collection = LAST_INSERT_ID();
INSERT INTO sys_menu (parent_id, name, path, component, perms, type, sort, status, deleted)
VALUES (@menu_property_waste_collection, '新增', NULL, NULL, 'property_management_property_waste_collection:add', 3, 1, 1, 0);
INSERT INTO sys_menu (parent_id, name, path, component, perms, type, sort, status, deleted)
VALUES (@menu_property_waste_collection, '修改', NULL, NULL, 'property_management_property_waste_collection:edit', 3, 2, 1, 0);
INSERT INTO sys_menu (parent_id, name, path, component, perms, type, sort, status, deleted)
VALUES (@menu_property_waste_collection, '删除', NULL, NULL, 'property_management_property_waste_collection:remove', 3, 3, 1, 0);
INSERT INTO sys_role_menu (role_id, menu_id, deleted) VALUES (1, @menu_property_waste_collection, 0);

-- 智慧物业管理系统 / 其他 / 环境检查（property_env_check）
INSERT INTO sys_menu (parent_id, name, path, component, perms, type, sort, status, deleted)
VALUES (@dir_grp_other, '环境检查', '/property_management/other/property_env_check/list', 'property_env_check/index', 'property_management_property_env_check:list', 2, 1, 1, 0);
SET @menu_property_env_check = LAST_INSERT_ID();
INSERT INTO sys_menu (parent_id, name, path, component, perms, type, sort, status, deleted)
VALUES (@menu_property_env_check, '新增', NULL, NULL, 'property_management_property_env_check:add', 3, 1, 1, 0);
INSERT INTO sys_menu (parent_id, name, path, component, perms, type, sort, status, deleted)
VALUES (@menu_property_env_check, '修改', NULL, NULL, 'property_management_property_env_check:edit', 3, 2, 1, 0);
INSERT INTO sys_menu (parent_id, name, path, component, perms, type, sort, status, deleted)
VALUES (@menu_property_env_check, '删除', NULL, NULL, 'property_management_property_env_check:remove', 3, 3, 1, 0);
INSERT INTO sys_role_menu (role_id, menu_id, deleted) VALUES (1, @menu_property_env_check, 0);

-- 智慧物业管理系统 / 其他 / 呼叫记录（property_call_record）
INSERT INTO sys_menu (parent_id, name, path, component, perms, type, sort, status, deleted)
VALUES (@dir_grp_other, '呼叫记录', '/property_management/other/property_call_record/list', 'property_call_record/index', 'property_management_property_call_record:list', 2, 1, 1, 0);
SET @menu_property_call_record = LAST_INSERT_ID();
INSERT INTO sys_menu (parent_id, name, path, component, perms, type, sort, status, deleted)
VALUES (@menu_property_call_record, '新增', NULL, NULL, 'property_management_property_call_record:add', 3, 1, 1, 0);
INSERT INTO sys_menu (parent_id, name, path, component, perms, type, sort, status, deleted)
VALUES (@menu_property_call_record, '修改', NULL, NULL, 'property_management_property_call_record:edit', 3, 2, 1, 0);
INSERT INTO sys_menu (parent_id, name, path, component, perms, type, sort, status, deleted)
VALUES (@menu_property_call_record, '删除', NULL, NULL, 'property_management_property_call_record:remove', 3, 3, 1, 0);
INSERT INTO sys_role_menu (role_id, menu_id, deleted) VALUES (1, @menu_property_call_record, 0);

-- 智慧物业管理系统 / 其他 / 服务工单（property_service_ticket）
INSERT INTO sys_menu (parent_id, name, path, component, perms, type, sort, status, deleted)
VALUES (@dir_grp_other, '服务工单', '/property_management/other/property_service_ticket/list', 'property_service_ticket/index', 'property_management_property_service_ticket:list', 2, 1, 1, 0);
SET @menu_property_service_ticket = LAST_INSERT_ID();
INSERT INTO sys_menu (parent_id, name, path, component, perms, type, sort, status, deleted)
VALUES (@menu_property_service_ticket, '新增', NULL, NULL, 'property_management_property_service_ticket:add', 3, 1, 1, 0);
INSERT INTO sys_menu (parent_id, name, path, component, perms, type, sort, status, deleted)
VALUES (@menu_property_service_ticket, '修改', NULL, NULL, 'property_management_property_service_ticket:edit', 3, 2, 1, 0);
INSERT INTO sys_menu (parent_id, name, path, component, perms, type, sort, status, deleted)
VALUES (@menu_property_service_ticket, '删除', NULL, NULL, 'property_management_property_service_ticket:remove', 3, 3, 1, 0);
INSERT INTO sys_role_menu (role_id, menu_id, deleted) VALUES (1, @menu_property_service_ticket, 0);

-- 智慧物业管理系统 / 调度作业 / 工单分派（property_ticket_dispatch）
INSERT INTO sys_menu (parent_id, name, path, component, perms, type, sort, status, deleted)
VALUES (@dir_grp_dispatch, '工单分派', '/property_management/dispatch/property_ticket_dispatch/list', 'property_ticket_dispatch/index', 'property_management_property_ticket_dispatch:list', 2, 1, 1, 0);
SET @menu_property_ticket_dispatch = LAST_INSERT_ID();
INSERT INTO sys_menu (parent_id, name, path, component, perms, type, sort, status, deleted)
VALUES (@menu_property_ticket_dispatch, '新增', NULL, NULL, 'property_management_property_ticket_dispatch:add', 3, 1, 1, 0);
INSERT INTO sys_menu (parent_id, name, path, component, perms, type, sort, status, deleted)
VALUES (@menu_property_ticket_dispatch, '修改', NULL, NULL, 'property_management_property_ticket_dispatch:edit', 3, 2, 1, 0);
INSERT INTO sys_menu (parent_id, name, path, component, perms, type, sort, status, deleted)
VALUES (@menu_property_ticket_dispatch, '删除', NULL, NULL, 'property_management_property_ticket_dispatch:remove', 3, 3, 1, 0);
INSERT INTO sys_role_menu (role_id, menu_id, deleted) VALUES (1, @menu_property_ticket_dispatch, 0);

-- 智慧物业管理系统 / 其他 / 回访记录（property_callback）
INSERT INTO sys_menu (parent_id, name, path, component, perms, type, sort, status, deleted)
VALUES (@dir_grp_other, '回访记录', '/property_management/other/property_callback/list', 'property_callback/index', 'property_management_property_callback:list', 2, 1, 1, 0);
SET @menu_property_callback = LAST_INSERT_ID();
INSERT INTO sys_menu (parent_id, name, path, component, perms, type, sort, status, deleted)
VALUES (@menu_property_callback, '新增', NULL, NULL, 'property_management_property_callback:add', 3, 1, 1, 0);
INSERT INTO sys_menu (parent_id, name, path, component, perms, type, sort, status, deleted)
VALUES (@menu_property_callback, '修改', NULL, NULL, 'property_management_property_callback:edit', 3, 2, 1, 0);
INSERT INTO sys_menu (parent_id, name, path, component, perms, type, sort, status, deleted)
VALUES (@menu_property_callback, '删除', NULL, NULL, 'property_management_property_callback:remove', 3, 3, 1, 0);
INSERT INTO sys_role_menu (role_id, menu_id, deleted) VALUES (1, @menu_property_callback, 0);

-- 智慧物业管理系统 / 其他 / 公告通知（property_notice）
INSERT INTO sys_menu (parent_id, name, path, component, perms, type, sort, status, deleted)
VALUES (@dir_grp_other, '公告通知', '/property_management/other/property_notice/list', 'property_notice/index', 'property_management_property_notice:list', 2, 1, 1, 0);
SET @menu_property_notice = LAST_INSERT_ID();
INSERT INTO sys_menu (parent_id, name, path, component, perms, type, sort, status, deleted)
VALUES (@menu_property_notice, '新增', NULL, NULL, 'property_management_property_notice:add', 3, 1, 1, 0);
INSERT INTO sys_menu (parent_id, name, path, component, perms, type, sort, status, deleted)
VALUES (@menu_property_notice, '修改', NULL, NULL, 'property_management_property_notice:edit', 3, 2, 1, 0);
INSERT INTO sys_menu (parent_id, name, path, component, perms, type, sort, status, deleted)
VALUES (@menu_property_notice, '删除', NULL, NULL, 'property_management_property_notice:remove', 3, 3, 1, 0);
INSERT INTO sys_role_menu (role_id, menu_id, deleted) VALUES (1, @menu_property_notice, 0);

-- 智慧物业管理系统 / 其他 / 满意度调查（property_satisfaction）
INSERT INTO sys_menu (parent_id, name, path, component, perms, type, sort, status, deleted)
VALUES (@dir_grp_other, '满意度调查', '/property_management/other/property_satisfaction/list', 'property_satisfaction/index', 'property_management_property_satisfaction:list', 2, 1, 1, 0);
SET @menu_property_satisfaction = LAST_INSERT_ID();
INSERT INTO sys_menu (parent_id, name, path, component, perms, type, sort, status, deleted)
VALUES (@menu_property_satisfaction, '新增', NULL, NULL, 'property_management_property_satisfaction:add', 3, 1, 1, 0);
INSERT INTO sys_menu (parent_id, name, path, component, perms, type, sort, status, deleted)
VALUES (@menu_property_satisfaction, '修改', NULL, NULL, 'property_management_property_satisfaction:edit', 3, 2, 1, 0);
INSERT INTO sys_menu (parent_id, name, path, component, perms, type, sort, status, deleted)
VALUES (@menu_property_satisfaction, '删除', NULL, NULL, 'property_management_property_satisfaction:remove', 3, 3, 1, 0);
INSERT INTO sys_role_menu (role_id, menu_id, deleted) VALUES (1, @menu_property_satisfaction, 0);

-- 智慧物业管理系统 / 其他 / 装修申请（property_decoration_apply）
INSERT INTO sys_menu (parent_id, name, path, component, perms, type, sort, status, deleted)
VALUES (@dir_grp_other, '装修申请', '/property_management/other/property_decoration_apply/list', 'property_decoration_apply/index', 'property_management_property_decoration_apply:list', 2, 1, 1, 0);
SET @menu_property_decoration_apply = LAST_INSERT_ID();
INSERT INTO sys_menu (parent_id, name, path, component, perms, type, sort, status, deleted)
VALUES (@menu_property_decoration_apply, '新增', NULL, NULL, 'property_management_property_decoration_apply:add', 3, 1, 1, 0);
INSERT INTO sys_menu (parent_id, name, path, component, perms, type, sort, status, deleted)
VALUES (@menu_property_decoration_apply, '修改', NULL, NULL, 'property_management_property_decoration_apply:edit', 3, 2, 1, 0);
INSERT INTO sys_menu (parent_id, name, path, component, perms, type, sort, status, deleted)
VALUES (@menu_property_decoration_apply, '删除', NULL, NULL, 'property_management_property_decoration_apply:remove', 3, 3, 1, 0);
INSERT INTO sys_role_menu (role_id, menu_id, deleted) VALUES (1, @menu_property_decoration_apply, 0);

-- 智慧物业管理系统 / 其他 / 装修巡查（property_decoration_inspect）
INSERT INTO sys_menu (parent_id, name, path, component, perms, type, sort, status, deleted)
VALUES (@dir_grp_other, '装修巡查', '/property_management/other/property_decoration_inspect/list', 'property_decoration_inspect/index', 'property_management_property_decoration_inspect:list', 2, 1, 1, 0);
SET @menu_property_decoration_inspect = LAST_INSERT_ID();
INSERT INTO sys_menu (parent_id, name, path, component, perms, type, sort, status, deleted)
VALUES (@menu_property_decoration_inspect, '新增', NULL, NULL, 'property_management_property_decoration_inspect:add', 3, 1, 1, 0);
INSERT INTO sys_menu (parent_id, name, path, component, perms, type, sort, status, deleted)
VALUES (@menu_property_decoration_inspect, '修改', NULL, NULL, 'property_management_property_decoration_inspect:edit', 3, 2, 1, 0);
INSERT INTO sys_menu (parent_id, name, path, component, perms, type, sort, status, deleted)
VALUES (@menu_property_decoration_inspect, '删除', NULL, NULL, 'property_management_property_decoration_inspect:remove', 3, 3, 1, 0);
INSERT INTO sys_role_menu (role_id, menu_id, deleted) VALUES (1, @menu_property_decoration_inspect, 0);

-- 智慧物业管理系统 / 其他 / 装修验收（property_decoration_accept）
INSERT INTO sys_menu (parent_id, name, path, component, perms, type, sort, status, deleted)
VALUES (@dir_grp_other, '装修验收', '/property_management/other/property_decoration_accept/list', 'property_decoration_accept/index', 'property_management_property_decoration_accept:list', 2, 1, 1, 0);
SET @menu_property_decoration_accept = LAST_INSERT_ID();
INSERT INTO sys_menu (parent_id, name, path, component, perms, type, sort, status, deleted)
VALUES (@menu_property_decoration_accept, '新增', NULL, NULL, 'property_management_property_decoration_accept:add', 3, 1, 1, 0);
INSERT INTO sys_menu (parent_id, name, path, component, perms, type, sort, status, deleted)
VALUES (@menu_property_decoration_accept, '修改', NULL, NULL, 'property_management_property_decoration_accept:edit', 3, 2, 1, 0);
INSERT INTO sys_menu (parent_id, name, path, component, perms, type, sort, status, deleted)
VALUES (@menu_property_decoration_accept, '删除', NULL, NULL, 'property_management_property_decoration_accept:remove', 3, 3, 1, 0);
INSERT INTO sys_role_menu (role_id, menu_id, deleted) VALUES (1, @menu_property_decoration_accept, 0);

-- 智慧物业管理系统 / 其他 / 装修押金（property_decoration_deposit）
INSERT INTO sys_menu (parent_id, name, path, component, perms, type, sort, status, deleted)
VALUES (@dir_grp_other, '装修押金', '/property_management/other/property_decoration_deposit/list', 'property_decoration_deposit/index', 'property_management_property_decoration_deposit:list', 2, 1, 1, 0);
SET @menu_property_decoration_deposit = LAST_INSERT_ID();
INSERT INTO sys_menu (parent_id, name, path, component, perms, type, sort, status, deleted)
VALUES (@menu_property_decoration_deposit, '新增', NULL, NULL, 'property_management_property_decoration_deposit:add', 3, 1, 1, 0);
INSERT INTO sys_menu (parent_id, name, path, component, perms, type, sort, status, deleted)
VALUES (@menu_property_decoration_deposit, '修改', NULL, NULL, 'property_management_property_decoration_deposit:edit', 3, 2, 1, 0);
INSERT INTO sys_menu (parent_id, name, path, component, perms, type, sort, status, deleted)
VALUES (@menu_property_decoration_deposit, '删除', NULL, NULL, 'property_management_property_decoration_deposit:remove', 3, 3, 1, 0);
INSERT INTO sys_role_menu (role_id, menu_id, deleted) VALUES (1, @menu_property_decoration_deposit, 0);

-- 智慧物业管理系统 / 其他 / 违规记录（property_decoration_violation）
INSERT INTO sys_menu (parent_id, name, path, component, perms, type, sort, status, deleted)
VALUES (@dir_grp_other, '违规记录', '/property_management/other/property_decoration_violation/list', 'property_decoration_violation/index', 'property_management_property_decoration_violation:list', 2, 1, 1, 0);
SET @menu_property_decoration_violation = LAST_INSERT_ID();
INSERT INTO sys_menu (parent_id, name, path, component, perms, type, sort, status, deleted)
VALUES (@menu_property_decoration_violation, '新增', NULL, NULL, 'property_management_property_decoration_violation:add', 3, 1, 1, 0);
INSERT INTO sys_menu (parent_id, name, path, component, perms, type, sort, status, deleted)
VALUES (@menu_property_decoration_violation, '修改', NULL, NULL, 'property_management_property_decoration_violation:edit', 3, 2, 1, 0);
INSERT INTO sys_menu (parent_id, name, path, component, perms, type, sort, status, deleted)
VALUES (@menu_property_decoration_violation, '删除', NULL, NULL, 'property_management_property_decoration_violation:remove', 3, 3, 1, 0);
INSERT INTO sys_role_menu (role_id, menu_id, deleted) VALUES (1, @menu_property_decoration_violation, 0);

-- 智慧物业管理系统 / 客户管理 / 供应商（property_supplier）
INSERT INTO sys_menu (parent_id, name, path, component, perms, type, sort, status, deleted)
VALUES (@dir_grp_customer, '供应商', '/property_management/customer/property_supplier/list', 'property_supplier/index', 'property_management_property_supplier:list', 2, 1, 1, 0);
SET @menu_property_supplier = LAST_INSERT_ID();
INSERT INTO sys_menu (parent_id, name, path, component, perms, type, sort, status, deleted)
VALUES (@menu_property_supplier, '新增', NULL, NULL, 'property_management_property_supplier:add', 3, 1, 1, 0);
INSERT INTO sys_menu (parent_id, name, path, component, perms, type, sort, status, deleted)
VALUES (@menu_property_supplier, '修改', NULL, NULL, 'property_management_property_supplier:edit', 3, 2, 1, 0);
INSERT INTO sys_menu (parent_id, name, path, component, perms, type, sort, status, deleted)
VALUES (@menu_property_supplier, '删除', NULL, NULL, 'property_management_property_supplier:remove', 3, 3, 1, 0);
INSERT INTO sys_role_menu (role_id, menu_id, deleted) VALUES (1, @menu_property_supplier, 0);

-- 智慧物业管理系统 / 其他 / 物资分类（property_material_category）
INSERT INTO sys_menu (parent_id, name, path, component, perms, type, sort, status, deleted)
VALUES (@dir_grp_other, '物资分类', '/property_management/other/property_material_category/list', 'property_material_category/index', 'property_management_property_material_category:list', 2, 1, 1, 0);
SET @menu_property_material_category = LAST_INSERT_ID();
INSERT INTO sys_menu (parent_id, name, path, component, perms, type, sort, status, deleted)
VALUES (@menu_property_material_category, '新增', NULL, NULL, 'property_management_property_material_category:add', 3, 1, 1, 0);
INSERT INTO sys_menu (parent_id, name, path, component, perms, type, sort, status, deleted)
VALUES (@menu_property_material_category, '修改', NULL, NULL, 'property_management_property_material_category:edit', 3, 2, 1, 0);
INSERT INTO sys_menu (parent_id, name, path, component, perms, type, sort, status, deleted)
VALUES (@menu_property_material_category, '删除', NULL, NULL, 'property_management_property_material_category:remove', 3, 3, 1, 0);
INSERT INTO sys_role_menu (role_id, menu_id, deleted) VALUES (1, @menu_property_material_category, 0);

-- 智慧物业管理系统 / 库存管理 / 物资库存（property_material_stock）
INSERT INTO sys_menu (parent_id, name, path, component, perms, type, sort, status, deleted)
VALUES (@dir_grp_stock, '物资库存', '/property_management/stock/property_material_stock/list', 'property_material_stock/index', 'property_management_property_material_stock:list', 2, 1, 1, 0);
SET @menu_property_material_stock = LAST_INSERT_ID();
INSERT INTO sys_menu (parent_id, name, path, component, perms, type, sort, status, deleted)
VALUES (@menu_property_material_stock, '新增', NULL, NULL, 'property_management_property_material_stock:add', 3, 1, 1, 0);
INSERT INTO sys_menu (parent_id, name, path, component, perms, type, sort, status, deleted)
VALUES (@menu_property_material_stock, '修改', NULL, NULL, 'property_management_property_material_stock:edit', 3, 2, 1, 0);
INSERT INTO sys_menu (parent_id, name, path, component, perms, type, sort, status, deleted)
VALUES (@menu_property_material_stock, '删除', NULL, NULL, 'property_management_property_material_stock:remove', 3, 3, 1, 0);
INSERT INTO sys_role_menu (role_id, menu_id, deleted) VALUES (1, @menu_property_material_stock, 0);

-- 智慧物业管理系统 / 其他 / 采购申请（property_purchase_request）
INSERT INTO sys_menu (parent_id, name, path, component, perms, type, sort, status, deleted)
VALUES (@dir_grp_other, '采购申请', '/property_management/other/property_purchase_request/list', 'property_purchase_request/index', 'property_management_property_purchase_request:list', 2, 1, 1, 0);
SET @menu_property_purchase_request = LAST_INSERT_ID();
INSERT INTO sys_menu (parent_id, name, path, component, perms, type, sort, status, deleted)
VALUES (@menu_property_purchase_request, '新增', NULL, NULL, 'property_management_property_purchase_request:add', 3, 1, 1, 0);
INSERT INTO sys_menu (parent_id, name, path, component, perms, type, sort, status, deleted)
VALUES (@menu_property_purchase_request, '修改', NULL, NULL, 'property_management_property_purchase_request:edit', 3, 2, 1, 0);
INSERT INTO sys_menu (parent_id, name, path, component, perms, type, sort, status, deleted)
VALUES (@menu_property_purchase_request, '删除', NULL, NULL, 'property_management_property_purchase_request:remove', 3, 3, 1, 0);
INSERT INTO sys_role_menu (role_id, menu_id, deleted) VALUES (1, @menu_property_purchase_request, 0);

-- 智慧物业管理系统 / 订单管理 / 采购订单（property_purchase_order）
INSERT INTO sys_menu (parent_id, name, path, component, perms, type, sort, status, deleted)
VALUES (@dir_grp_order, '采购订单', '/property_management/order/property_purchase_order/list', 'property_purchase_order/index', 'property_management_property_purchase_order:list', 2, 1, 1, 0);
SET @menu_property_purchase_order = LAST_INSERT_ID();
INSERT INTO sys_menu (parent_id, name, path, component, perms, type, sort, status, deleted)
VALUES (@menu_property_purchase_order, '新增', NULL, NULL, 'property_management_property_purchase_order:add', 3, 1, 1, 0);
INSERT INTO sys_menu (parent_id, name, path, component, perms, type, sort, status, deleted)
VALUES (@menu_property_purchase_order, '修改', NULL, NULL, 'property_management_property_purchase_order:edit', 3, 2, 1, 0);
INSERT INTO sys_menu (parent_id, name, path, component, perms, type, sort, status, deleted)
VALUES (@menu_property_purchase_order, '删除', NULL, NULL, 'property_management_property_purchase_order:remove', 3, 3, 1, 0);
INSERT INTO sys_role_menu (role_id, menu_id, deleted) VALUES (1, @menu_property_purchase_order, 0);

-- 智慧物业管理系统 / 其他 / 领用记录（property_material_issue）
INSERT INTO sys_menu (parent_id, name, path, component, perms, type, sort, status, deleted)
VALUES (@dir_grp_other, '领用记录', '/property_management/other/property_material_issue/list', 'property_material_issue/index', 'property_management_property_material_issue:list', 2, 1, 1, 0);
SET @menu_property_material_issue = LAST_INSERT_ID();
INSERT INTO sys_menu (parent_id, name, path, component, perms, type, sort, status, deleted)
VALUES (@menu_property_material_issue, '新增', NULL, NULL, 'property_management_property_material_issue:add', 3, 1, 1, 0);
INSERT INTO sys_menu (parent_id, name, path, component, perms, type, sort, status, deleted)
VALUES (@menu_property_material_issue, '修改', NULL, NULL, 'property_management_property_material_issue:edit', 3, 2, 1, 0);
INSERT INTO sys_menu (parent_id, name, path, component, perms, type, sort, status, deleted)
VALUES (@menu_property_material_issue, '删除', NULL, NULL, 'property_management_property_material_issue:remove', 3, 3, 1, 0);
INSERT INTO sys_role_menu (role_id, menu_id, deleted) VALUES (1, @menu_property_material_issue, 0);

-- 智慧物业管理系统 / 计费管理 / 收费统计（property_fee_stat）
INSERT INTO sys_menu (parent_id, name, path, component, perms, type, sort, status, deleted)
VALUES (@dir_grp_charge, '收费统计', '/property_management/charge/property_fee_stat/list', 'property_fee_stat/index', 'property_management_property_fee_stat:list', 2, 1, 1, 0);
SET @menu_property_fee_stat = LAST_INSERT_ID();
INSERT INTO sys_menu (parent_id, name, path, component, perms, type, sort, status, deleted)
VALUES (@menu_property_fee_stat, '新增', NULL, NULL, 'property_management_property_fee_stat:add', 3, 1, 1, 0);
INSERT INTO sys_menu (parent_id, name, path, component, perms, type, sort, status, deleted)
VALUES (@menu_property_fee_stat, '修改', NULL, NULL, 'property_management_property_fee_stat:edit', 3, 2, 1, 0);
INSERT INTO sys_menu (parent_id, name, path, component, perms, type, sort, status, deleted)
VALUES (@menu_property_fee_stat, '删除', NULL, NULL, 'property_management_property_fee_stat:remove', 3, 3, 1, 0);
INSERT INTO sys_role_menu (role_id, menu_id, deleted) VALUES (1, @menu_property_fee_stat, 0);

-- 智慧物业管理系统 / 其他 / 工单统计（property_ticket_stat）
INSERT INTO sys_menu (parent_id, name, path, component, perms, type, sort, status, deleted)
VALUES (@dir_grp_other, '工单统计', '/property_management/other/property_ticket_stat/list', 'property_ticket_stat/index', 'property_management_property_ticket_stat:list', 2, 1, 1, 0);
SET @menu_property_ticket_stat = LAST_INSERT_ID();
INSERT INTO sys_menu (parent_id, name, path, component, perms, type, sort, status, deleted)
VALUES (@menu_property_ticket_stat, '新增', NULL, NULL, 'property_management_property_ticket_stat:add', 3, 1, 1, 0);
INSERT INTO sys_menu (parent_id, name, path, component, perms, type, sort, status, deleted)
VALUES (@menu_property_ticket_stat, '修改', NULL, NULL, 'property_management_property_ticket_stat:edit', 3, 2, 1, 0);
INSERT INTO sys_menu (parent_id, name, path, component, perms, type, sort, status, deleted)
VALUES (@menu_property_ticket_stat, '删除', NULL, NULL, 'property_management_property_ticket_stat:remove', 3, 3, 1, 0);
INSERT INTO sys_role_menu (role_id, menu_id, deleted) VALUES (1, @menu_property_ticket_stat, 0);

-- 智慧物业管理系统 / 其他 / 能耗统计（property_energy_stat）
INSERT INTO sys_menu (parent_id, name, path, component, perms, type, sort, status, deleted)
VALUES (@dir_grp_other, '能耗统计', '/property_management/other/property_energy_stat/list', 'property_energy_stat/index', 'property_management_property_energy_stat:list', 2, 1, 1, 0);
SET @menu_property_energy_stat = LAST_INSERT_ID();
INSERT INTO sys_menu (parent_id, name, path, component, perms, type, sort, status, deleted)
VALUES (@menu_property_energy_stat, '新增', NULL, NULL, 'property_management_property_energy_stat:add', 3, 1, 1, 0);
INSERT INTO sys_menu (parent_id, name, path, component, perms, type, sort, status, deleted)
VALUES (@menu_property_energy_stat, '修改', NULL, NULL, 'property_management_property_energy_stat:edit', 3, 2, 1, 0);
INSERT INTO sys_menu (parent_id, name, path, component, perms, type, sort, status, deleted)
VALUES (@menu_property_energy_stat, '删除', NULL, NULL, 'property_management_property_energy_stat:remove', 3, 3, 1, 0);
INSERT INTO sys_role_menu (role_id, menu_id, deleted) VALUES (1, @menu_property_energy_stat, 0);

-- 智慧物业管理系统 / 其他 / 资产分析（property_asset_analysis）
INSERT INTO sys_menu (parent_id, name, path, component, perms, type, sort, status, deleted)
VALUES (@dir_grp_other, '资产分析', '/property_management/other/property_asset_analysis/list', 'property_asset_analysis/index', 'property_management_property_asset_analysis:list', 2, 1, 1, 0);
SET @menu_property_asset_analysis = LAST_INSERT_ID();
INSERT INTO sys_menu (parent_id, name, path, component, perms, type, sort, status, deleted)
VALUES (@menu_property_asset_analysis, '新增', NULL, NULL, 'property_management_property_asset_analysis:add', 3, 1, 1, 0);
INSERT INTO sys_menu (parent_id, name, path, component, perms, type, sort, status, deleted)
VALUES (@menu_property_asset_analysis, '修改', NULL, NULL, 'property_management_property_asset_analysis:edit', 3, 2, 1, 0);
INSERT INTO sys_menu (parent_id, name, path, component, perms, type, sort, status, deleted)
VALUES (@menu_property_asset_analysis, '删除', NULL, NULL, 'property_management_property_asset_analysis:remove', 3, 3, 1, 0);
INSERT INTO sys_role_menu (role_id, menu_id, deleted) VALUES (1, @menu_property_asset_analysis, 0);

-- 智慧物业管理系统 / 客户管理 / 客户满意度（property_satisfaction_stat）
INSERT INTO sys_menu (parent_id, name, path, component, perms, type, sort, status, deleted)
VALUES (@dir_grp_customer, '客户满意度', '/property_management/customer/property_satisfaction_stat/list', 'property_satisfaction_stat/index', 'property_management_property_satisfaction_stat:list', 2, 1, 1, 0);
SET @menu_property_satisfaction_stat = LAST_INSERT_ID();
INSERT INTO sys_menu (parent_id, name, path, component, perms, type, sort, status, deleted)
VALUES (@menu_property_satisfaction_stat, '新增', NULL, NULL, 'property_management_property_satisfaction_stat:add', 3, 1, 1, 0);
INSERT INTO sys_menu (parent_id, name, path, component, perms, type, sort, status, deleted)
VALUES (@menu_property_satisfaction_stat, '修改', NULL, NULL, 'property_management_property_satisfaction_stat:edit', 3, 2, 1, 0);
INSERT INTO sys_menu (parent_id, name, path, component, perms, type, sort, status, deleted)
VALUES (@menu_property_satisfaction_stat, '删除', NULL, NULL, 'property_management_property_satisfaction_stat:remove', 3, 3, 1, 0);
INSERT INTO sys_role_menu (role_id, menu_id, deleted) VALUES (1, @menu_property_satisfaction_stat, 0);

-- 智慧物业管理系统 / 其他 / 经营看板（property_business_dashboard）
INSERT INTO sys_menu (parent_id, name, path, component, perms, type, sort, status, deleted)
VALUES (@dir_grp_other, '经营看板', '/property_management/other/property_business_dashboard/list', 'property_business_dashboard/index', 'property_management_property_business_dashboard:list', 2, 1, 1, 0);
SET @menu_property_business_dashboard = LAST_INSERT_ID();
INSERT INTO sys_menu (parent_id, name, path, component, perms, type, sort, status, deleted)
VALUES (@menu_property_business_dashboard, '新增', NULL, NULL, 'property_management_property_business_dashboard:add', 3, 1, 1, 0);
INSERT INTO sys_menu (parent_id, name, path, component, perms, type, sort, status, deleted)
VALUES (@menu_property_business_dashboard, '修改', NULL, NULL, 'property_management_property_business_dashboard:edit', 3, 2, 1, 0);
INSERT INTO sys_menu (parent_id, name, path, component, perms, type, sort, status, deleted)
VALUES (@menu_property_business_dashboard, '删除', NULL, NULL, 'property_management_property_business_dashboard:remove', 3, 3, 1, 0);
INSERT INTO sys_role_menu (role_id, menu_id, deleted) VALUES (1, @menu_property_business_dashboard, 0);

-- 智慧物业管理系统 / 其他 / 绩效指标（property_performance）
INSERT INTO sys_menu (parent_id, name, path, component, perms, type, sort, status, deleted)
VALUES (@dir_grp_other, '绩效指标', '/property_management/other/property_performance/list', 'property_performance/index', 'property_management_property_performance:list', 2, 1, 1, 0);
SET @menu_property_performance = LAST_INSERT_ID();
INSERT INTO sys_menu (parent_id, name, path, component, perms, type, sort, status, deleted)
VALUES (@menu_property_performance, '新增', NULL, NULL, 'property_management_property_performance:add', 3, 1, 1, 0);
INSERT INTO sys_menu (parent_id, name, path, component, perms, type, sort, status, deleted)
VALUES (@menu_property_performance, '修改', NULL, NULL, 'property_management_property_performance:edit', 3, 2, 1, 0);
INSERT INTO sys_menu (parent_id, name, path, component, perms, type, sort, status, deleted)
VALUES (@menu_property_performance, '删除', NULL, NULL, 'property_management_property_performance:remove', 3, 3, 1, 0);
INSERT INTO sys_role_menu (role_id, menu_id, deleted) VALUES (1, @menu_property_performance, 0);

COMMIT;
