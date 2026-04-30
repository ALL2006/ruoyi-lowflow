-- act_flow_design 索引优化
CREATE INDEX idx_design_code ON act_flow_design(code);
CREATE INDEX idx_design_group ON act_flow_design(group_id);
CREATE INDEX idx_design_enable ON act_flow_design(enable);
CREATE INDEX idx_formdata_bk ON act_workflow_formdata(business_key);
