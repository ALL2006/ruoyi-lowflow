CREATE TABLE IF NOT EXISTS wf_operation_log (
  id              BIGINT PRIMARY KEY AUTO_INCREMENT,
  operation_type  VARCHAR(32) NOT NULL COMMENT '操作类型(START/APPROVE/REJECT/TRANSFER/DEPLOY/SAVE_DESIGN)',
  operator_id     VARCHAR(64) COMMENT '操作人ID',
  operator_name   VARCHAR(64) COMMENT '操作人姓名',
  process_instance_id VARCHAR(64) COMMENT '流程实例ID',
  task_id         VARCHAR(64) COMMENT '任务ID',
  business_key    VARCHAR(64) COMMENT '业务键',
  design_id       BIGINT COMMENT '流程设计ID',
  detail          VARCHAR(500) COMMENT '操作详情',
  created_time    DATETIME DEFAULT CURRENT_TIMESTAMP,
  INDEX idx_type (operation_type),
  INDEX idx_operator (operator_id),
  INDEX idx_pi (process_instance_id),
  INDEX idx_time (created_time)
) COMMENT '工作流操作日志';
