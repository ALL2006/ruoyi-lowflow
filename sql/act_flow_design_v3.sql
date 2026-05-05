-- P2: 流程模板支持
ALTER TABLE act_flow_design
  ADD COLUMN is_template TINYINT(1) DEFAULT 0 COMMENT '是否模板(0=否 1=是)' AFTER duplicate_handler;
