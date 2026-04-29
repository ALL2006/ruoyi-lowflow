-- 流程设计器定义表
CREATE TABLE IF NOT EXISTS act_flow_design (
    id          BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '主键ID',
    code        VARCHAR(64)  NOT NULL COMMENT '流程编码',
    name        VARCHAR(128) NOT NULL COMMENT '流程名称',
    icon        VARCHAR(255)          COMMENT '图标配置JSON',
    process_json TEXT        NOT NULL COMMENT '流程设计器JSON',
    enable      TINYINT(1)   DEFAULT 1 COMMENT '是否启用',
    version     INT          DEFAULT 1 COMMENT '版本号',
    sort        INT          DEFAULT 0 COMMENT '排序',
    group_id    VARCHAR(64)           COMMENT '分组ID',
    remark      VARCHAR(500)          COMMENT '备注',
    create_by   VARCHAR(64)           COMMENT '创建者',
    create_time DATETIME              COMMENT '创建时间',
    update_by   VARCHAR(64)           COMMENT '更新者',
    update_time DATETIME              COMMENT '更新时间',
    del_flag    TINYINT(1)   DEFAULT 0 COMMENT '删除标志'
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='流程设计器定义表';

-- 菜单 SQL：流程设计（父菜单：系统工具）
INSERT INTO sys_menu (menu_name, parent_id, order_num, url, menu_type, visible, perms, icon, create_by, create_time, update_by, update_time, remark)
VALUES ('流程设计', 1, 6, 'flow/design', 'C', '0', 'flow:design:list', 'guide', 'admin', sysdate(), '', NULL, '低代码流程设计器');

-- 获取刚插入的菜单ID，用于添加按钮权限
SET @designMenuId = LAST_INSERT_ID();

INSERT INTO sys_menu (menu_name, parent_id, order_num, url, menu_type, visible, perms, icon, create_by, create_time, update_by, update_time, remark)
VALUES ('流程设计保存', @designMenuId, 1, '#', 'F', '0', 'flow:design:save', '#', 'admin', sysdate(), '', NULL, '');

INSERT INTO sys_menu (menu_name, parent_id, order_num, url, menu_type, visible, perms, icon, create_by, create_time, update_by, update_time, remark)
VALUES ('流程设计删除', @designMenuId, 2, '#', 'F', '0', 'flow:design:remove', '#', 'admin', sysdate(), '', NULL, '');

INSERT INTO sys_menu (menu_name, parent_id, order_num, url, menu_type, visible, perms, icon, create_by, create_time, update_by, update_time, remark)
VALUES ('流程设计部署', @designMenuId, 3, '#', 'F', '0', 'flow:design:deploy', '#', 'admin', sysdate(), '', NULL, '');
