-- =====================================================
-- Migration: act_flow_design v2 - 新建模型四板块
-- =====================================================

-- 1. 新增列：基础设置(Tab①)增强
ALTER TABLE act_flow_design
  ADD COLUMN icon_color VARCHAR(32) DEFAULT '#1890FF' COMMENT '图标颜色' AFTER icon,
  ADD COLUMN admins VARCHAR(500) DEFAULT NULL COMMENT '流程管理员(用户ID逗号分隔)' AFTER group_id;

-- 2. 新增列：表单设计(Tab②)
ALTER TABLE act_flow_design
  ADD COLUMN form_json TEXT DEFAULT NULL COMMENT '表单设计JSON(drawingList+formConf)' AFTER process_json;

-- 3. 新增列：高级设置(Tab④)
ALTER TABLE act_flow_design
  ADD COLUMN withdraw_enabled TINYINT(1) DEFAULT 0 COMMENT '允许发起人撤销' AFTER form_json,
  ADD COLUMN withdraw_days INT DEFAULT 31 COMMENT '撤销天数限制' AFTER withdraw_enabled,
  ADD COLUMN title_type TINYINT(1) DEFAULT 1 COMMENT '流程标题类型(1=默认 2=自定义)' AFTER withdraw_days,
  ADD COLUMN title_expression VARCHAR(500) DEFAULT NULL COMMENT '自定义标题表达式' AFTER title_type,
  ADD COLUMN print_enabled TINYINT(1) DEFAULT 0 COMMENT '自定义打印模板' AFTER title_expression,
  ADD COLUMN duplicate_handler TINYINT(1) DEFAULT 1 COMMENT '审批人重复处理(1=每次审批 2=只审批一次 3=相邻自动通过)' AFTER print_enabled;

-- 4. 字典类型：流程分组
INSERT INTO sys_dict_type (dict_name, dict_type, status, create_by, create_time, remark)
VALUES ('流程分组', 'flow_group', '0', 'admin', sysdate(), '流程设计器模型分组');

-- 5. 默认分组数据
INSERT INTO sys_dict_data (dict_sort, dict_label, dict_value, dict_type, css_class, list_class, is_default, status, create_by, create_time, remark)
VALUES
  (1, '人事管理', 'hr', 'flow_group', '', 'default', 'N', '0', 'admin', sysdate(), ''),
  (2, '财务管理', 'finance', 'flow_group', '', 'default', 'N', '0', 'admin', sysdate(), ''),
  (3, '行政管理', 'admin_affairs', 'flow_group', '', 'default', 'N', '0', 'admin', sysdate(), ''),
  (4, '其他', 'other', 'flow_group', '', 'default', 'N', '0', 'admin', sysdate(), '');

-- 6. 隐藏菜单：新建模型页面（隐藏在侧边栏，通过列表页跳转访问）
SET @designMenuId = (SELECT menu_id FROM sys_menu WHERE menu_name = '流程设计' AND perms = 'flow:design:list' LIMIT 1);
INSERT INTO sys_menu (menu_name, parent_id, order_num, path, component, menu_type, visible, status, perms, icon, create_by, create_time, update_by, update_time, remark)
VALUES ('新建模型', @designMenuId, 7, 'model-create', 'flow/model-create', 'C', '1', '0', 'flow:design:edit', 'edit', 'admin', sysdate(), '', NULL, '新建/编辑模型四板块页面');
