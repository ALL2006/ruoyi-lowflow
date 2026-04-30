-- =====================================================
-- 修复重复路由: Design 和 Task
-- =====================================================

-- 1. 删除系统管理(parent_id=1)下的重复"流程设计"菜单
--    正确的流程设计菜单在流程菜单(parent_id=5)下
DELETE FROM sys_menu WHERE menu_name = '流程设计' AND parent_id = 1 AND perms = 'flow:design:list';

-- 2. 修复待办任务子菜单path重复: 将子菜单path从'task'改为'todo'
--    父菜单(ID=2006) path='task' → 路由名 "Task"
--    子菜单(ID=2007) path='task' → 路由名 "Task" (重复!)
--    修改子菜单path为'todo'避免重复
UPDATE sys_menu SET path = 'todo' WHERE menu_id = 2007 AND path = 'task' AND parent_id = 2006;
