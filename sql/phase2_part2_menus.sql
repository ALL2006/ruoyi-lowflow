-- =====================================================
-- Phase 2 Part 2: 流程发起与审批模块 — 菜单注册
-- =====================================================

-- 1. 发起流程菜单（放在流程设计同级，即流程管理父菜单下）
--    流程设计的 perms = 'flow:design:list'，查找其 parent_id 作为本菜单的 parent_id
SET @flowParentId = (SELECT parent_id FROM sys_menu WHERE perms = 'flow:design:list' LIMIT 1);

INSERT INTO sys_menu (menu_name, parent_id, order_num, path, component, menu_type, visible, status, perms, icon, create_by, create_time, update_by, update_time, remark)
VALUES ('发起流程', @flowParentId, 8, 'start', 'activiti/start/index', 'C', '0', '0', 'process:start:list', 'guide', 'admin', sysdate(), '', NULL, '员工发起流程申请');

SET @startMenuId = LAST_INSERT_ID();

-- 发起流程-按钮权限：发起
INSERT INTO sys_menu (menu_name, parent_id, order_num, path, component, menu_type, visible, status, perms, icon, create_by, create_time, update_by, update_time, remark)
VALUES ('流程发起', @startMenuId, 1, '', '', 'F', '0', '0', 'process:start:add', '#', 'admin', sysdate(), '', NULL, '');

-- 2. 我的申请菜单
INSERT INTO sys_menu (menu_name, parent_id, order_num, path, component, menu_type, visible, status, perms, icon, create_by, create_time, update_by, update_time, remark)
VALUES ('我的申请', @flowParentId, 9, 'application', 'activiti/application/index', 'C', '0', '0', 'process:application:list', 'form', 'admin', sysdate(), '', NULL, '查看我的流程申请');

SET @applicationMenuId = LAST_INSERT_ID();

-- 我的申请-按钮权限：查看详情
INSERT INTO sys_menu (menu_name, parent_id, order_num, path, component, menu_type, visible, status, perms, icon, create_by, create_time, update_by, update_time, remark)
VALUES ('申请详情', @applicationMenuId, 1, '', '', 'F', '0', '0', 'process:application:query', '#', 'admin', sysdate(), '', NULL, '');

-- 3. 待办任务菜单的按钮权限（task:list / task:edit）
--    待办任务的父菜单 path='task'，子菜单 path='todo'（见 fix_duplicate_routes.sql）
--    按钮权限挂在子菜单(ID=2007)下，如果不存在则挂在父菜单下
SET @taskMenuId = (SELECT menu_id FROM sys_menu WHERE path = 'todo' AND parent_id = 2006 LIMIT 1);
SET @taskParentId = IFNULL(@taskMenuId, 2006);

INSERT INTO sys_menu (menu_name, parent_id, order_num, path, component, menu_type, visible, status, perms, icon, create_by, create_time, update_by, update_time, remark)
VALUES ('任务查询', @taskParentId, 1, '', '', 'F', '0', '0', 'task:list', '#', 'admin', sysdate(), '', NULL, '');

INSERT INTO sys_menu (menu_name, parent_id, order_num, path, component, menu_type, visible, status, perms, icon, create_by, create_time, update_by, update_time, remark)
VALUES ('任务审批', @taskParentId, 2, '', '', 'F', '0', '0', 'task:edit', '#', 'admin', sysdate(), '', NULL, '');

-- 4. 为管理员角色(admin, role_id=1)授予新菜单权限
SET @startPermId = (SELECT menu_id FROM sys_menu WHERE perms = 'process:start:list' LIMIT 1);
SET @startAddPermId = (SELECT menu_id FROM sys_menu WHERE perms = 'process:start:add' LIMIT 1);
SET @appPermId = (SELECT menu_id FROM sys_menu WHERE perms = 'process:application:list' LIMIT 1);
SET @appQueryPermId = (SELECT menu_id FROM sys_menu WHERE perms = 'process:application:query' LIMIT 1);
SET @taskListPermId = (SELECT menu_id FROM sys_menu WHERE perms = 'task:list' LIMIT 1);
SET @taskEditPermId = (SELECT menu_id FROM sys_menu WHERE perms = 'task:edit' LIMIT 1);

INSERT INTO sys_role_menu (role_id, menu_id) VALUES
  (1, @startPermId),
  (1, @startAddPermId),
  (1, @appPermId),
  (1, @appQueryPermId),
  (1, @taskListPermId),
  (1, @taskEditPermId);
