-- P0-2: 字段权限控制
CREATE TABLE IF NOT EXISTS wf_node_field_permission (
  id              BIGINT PRIMARY KEY AUTO_INCREMENT,
  design_id       BIGINT NOT NULL COMMENT '流程设计ID',
  node_id         VARCHAR(128) NOT NULL COMMENT 'BPMN节点ID',
  field_key       VARCHAR(128) NOT NULL COMMENT '表单字段vModel',
  permission      TINYINT NOT NULL COMMENT '1=可编辑, 2=只读, 3=隐藏',
  UNIQUE KEY uk_node_field (design_id, node_id, field_key),
  INDEX idx_design_node (design_id, node_id)
) COMMENT '流程节点字段权限';
