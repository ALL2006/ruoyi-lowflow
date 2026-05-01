-- ============================================================
-- 流程菜单图标修复 + 功能去重 + 菜单排序优化
-- 执行时间: 2026-05-01
-- 开发者: 开发者8
-- ============================================================

-- 问题背景:
-- 1. 流程定义无图标(icon='#'), 流程设计和发起流程共用guide图标
-- 2. 流程定义(Activiti原生)与流程设计(零代码设计器)功能重叠，对甲方造成困惑
-- 3. 待办任务顶级和子菜单图标缺失
-- 4. 菜单排序不合理

-- === 图标修复 ===
-- 流程看板: chart → dashboard
UPDATE sys_menu SET icon = 'dashboard' WHERE menu_id = 2030;

-- 流程定义: '#' → skill (技术性图标)
UPDATE sys_menu SET icon = 'skill' WHERE menu_id = 1901;

-- 流程设计: guide → edit (设计/编辑)
UPDATE sys_menu SET icon = 'edit' WHERE menu_id = 2015;

-- 待办任务(顶级): excel → clipboard (待办清单)
UPDATE sys_menu SET icon = 'clipboard' WHERE menu_id = 2006;

-- 待办任务(子): '#' → list
UPDATE sys_menu SET icon = 'list' WHERE menu_id = 2007;

-- === 功能去重: 隐藏流程定义 ===
-- 零代码设计器已覆盖"设计→部署"全流程，"上传BPMN"对非技术甲方无用
-- visible='1' = 隐藏，不删除记录，方便以后恢复
UPDATE sys_menu SET visible = '1' WHERE menu_id = 1901;

-- === 菜单排序(按用户使用流程) ===
UPDATE sys_menu SET order_num = 1 WHERE menu_id = 2030;  -- 流程看板(总览)
UPDATE sys_menu SET order_num = 2 WHERE menu_id = 2015;  -- 流程设计(管理员设计)
UPDATE sys_menu SET order_num = 3 WHERE menu_id = 2020;  -- 发起流程(员工发起)
UPDATE sys_menu SET order_num = 4 WHERE menu_id = 2022;  -- 我的申请(查看自己的)
UPDATE sys_menu SET order_num = 5 WHERE menu_id = 1901;  -- 流程定义(技术管理，已隐藏)

-- === 修改前后对比 ===
-- menu_id | 菜单名     | 图标旧→新        | visible旧→新 | order旧→新
-- 2030    | 流程看板   | chart→dashboard  | 0→0          | 0→1
-- 1901    | 流程定义   | #→skill          | 0→1(隐藏)    | 1→5
-- 2015    | 流程设计   | guide→edit       | 0→0          | 1→2
-- 2020    | 发起流程   | guide(不变)      | 0→0          | 8→3
-- 2022    | 我的申请   | form(不变)       | 0→0          | 9→4
-- 2006    | 待办任务   | excel→clipboard  | 0→0          | 6→6
-- 2007    | 待办任务子 | #→list           | 0→0          | 1→1
