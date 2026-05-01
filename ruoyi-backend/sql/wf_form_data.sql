CREATE TABLE IF NOT EXISTS wf_form_data (
  id              BIGINT PRIMARY KEY AUTO_INCREMENT,
  process_instance_id VARCHAR(64) NOT NULL COMMENT '流程实例ID',
  business_key    VARCHAR(64) NOT NULL COMMENT '业务键',
  design_id       BIGINT COMMENT '流程设计ID',
  field_key       VARCHAR(128) NOT NULL COMMENT '字段vModel',
  field_label     VARCHAR(128) COMMENT '字段标签',
  field_value     TEXT COMMENT '字段值',
  field_type      VARCHAR(32) COMMENT '字段类型(el-input/el-select等)',
  node_name       VARCHAR(128) COMMENT '节点名称(提交申请/部门审批等)',
  operator        VARCHAR(64) COMMENT '操作人',
  created_time    DATETIME DEFAULT CURRENT_TIMESTAMP,
  INDEX idx_bk (business_key),
  INDEX idx_pi (process_instance_id),
  INDEX idx_design (design_id)
) COMMENT '表单结构化数据';
