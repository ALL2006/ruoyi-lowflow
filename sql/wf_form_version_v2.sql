-- P1: 扩展 wf_form_version 表，增加流程设计JSON快照
ALTER TABLE wf_form_version
  ADD COLUMN process_json LONGTEXT COMMENT '该版本的流程设计JSON快照' AFTER form_json;
