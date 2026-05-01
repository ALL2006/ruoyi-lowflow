-- P0-1: 表单版本快照
CREATE TABLE IF NOT EXISTS wf_form_version (
  id            BIGINT PRIMARY KEY AUTO_INCREMENT,
  design_id     BIGINT NOT NULL COMMENT '流程设计ID',
  version       INT NOT NULL COMMENT '版本号，与act_flow_design.version对应',
  form_json     TEXT COMMENT '该版本的表单JSON快照',
  created_by    VARCHAR(64),
  created_time  DATETIME DEFAULT CURRENT_TIMESTAMP,
  UNIQUE KEY uk_design_version (design_id, version),
  INDEX idx_design_id (design_id)
) COMMENT='表单版本快照';
