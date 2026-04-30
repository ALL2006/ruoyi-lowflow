# SQL脚本目录

## 导入顺序

按以下顺序导入到 MySQL 数据库 `ruoyi-vue-activiti7`：

| 步骤 | 脚本 | 说明 |
|------|------|------|
| 1 | `ruoyi-backend/sql/ry_yyyymmdd.sql` | 若依基础表（用户/角色/菜单/部门等），在 `ruoyi-backend/sql/` 目录下 |
| 2 | `act_flow_design.sql` | 流程设计表（基础结构） |
| 3 | `act_flow_design_v2.sql` | V2迁移：新增9个字段 + 字典数据(flow_group) + 菜单 |
| 4 | `fix_duplicate_routes.sql` | 修复路由重复问题（可选，首次部署必须执行） |

## 注意

- Activiti引擎表（ACT_RE_*/ACT_RU_*/ACT_HI_*/ACT_GE_*）由引擎自动创建
- 首次启动需 `database-schema-update: true`，生产环境改为 `false`
- 若依基础表SQL在 `ruoyi-backend/sql/` 目录，不在此处
