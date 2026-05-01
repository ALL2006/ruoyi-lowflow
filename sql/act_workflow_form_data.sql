-- 流程表单数据表
-- 发起流程时存储表单控件数据
CREATE TABLE IF NOT EXISTS `act_workflow_FormData` (
  `id`              bigint       NOT NULL AUTO_INCREMENT COMMENT '主键',
  `business_key`    varchar(64)  DEFAULT NULL COMMENT '业务key',
  `form_key`        varchar(64)  DEFAULT NULL COMMENT '表单key',
  `control_id`      varchar(64)  DEFAULT NULL COMMENT '控件ID',
  `control_name`    varchar(128) DEFAULT NULL COMMENT '控件名称',
  `control_value`   varchar(2000) DEFAULT NULL COMMENT '控件值',
  `control_is_param` varchar(2)  DEFAULT '0' COMMENT '是否参数',
  `task_node_name`  varchar(128) DEFAULT NULL COMMENT '任务节点名称',
  `create_by`       varchar(64)  DEFAULT NULL COMMENT '创建者',
  `create_time`     datetime     DEFAULT NULL COMMENT '创建时间',
  `create_name`     varchar(64)  DEFAULT NULL COMMENT '创建者名称',
  PRIMARY KEY (`id`),
  KEY `idx_business_key` (`business_key`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci COMMENT='流程表单数据表';
