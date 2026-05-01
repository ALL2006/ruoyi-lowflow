# 技术债与风险评估

> 版本：2.0 | 更新日期：2026-05-01（开发者7审计后更新）

## 风险分级标准

| 等级 | 含义 | 响应时间 |
|------|------|---------|
| P0 阻断级 | 系统不可用或存在重大安全漏洞 | 立即修复 |
| P1 高优先级 | 核心功能受损或存在明显安全风险 | 1周内修复 |
| P2 中等优先级 | 功能不完善或存在潜在风险 | 迭代中修复 |
| P3 低优先级 | 体验问题或代码优化 | 有空再修 |

---

## P0 — 阻断级（1项，原5项已修4项）

### TD-P0-05: 转换器代码严重重复

| 属性 | 详情 |
|------|------|
| 位置 | `lowflow-design-converter/src/` vs `ruoyi-backend/ruoyi-activiti/src/com/lowflow/` |
| 风险 | ProcessModel + 所有Node类完全重复，修改一处时极易遗漏另一处 |
| 修复方案 | 抽取共享模块，或主后端直接调用converter REST API |

---

## P1 — 高优先级（4项，原6项已修2项）

### TD-P1-03: 条件表达式注入风险（部分修复）

| 属性 | 详情 |
|------|------|
| 位置 | `ConditionNode.java:61-72` |
| 当前状态 | 已添加正则校验 `^[a-zA-Z_][a-zA-Z0-9_]*$` + allowedFields白名单机制 |
| 残留风险 | allowedFields为空时fallback `return true`，允许任意合法字段名通过 |
| 修复方案 | 收紧fallback逻辑，要求必须配置白名单 |

### TD-P1-04: 任务审批无并发控制

| 属性 | 详情 |
|------|------|
| 位置 | `ActTaskServiceImpl.java` |
| 风险 | 多人同时认领/审批同一任务导致数据不一致 |
| 修复方案 | Activiti TaskService本身有乐观锁，但需验证是否启用 |

### TD-P1-05: BPMN文件上传仅校验扩展名

| 属性 | 详情 |
|------|------|
| 位置 | `ProcessDefinitionServiceImpl.java:125` |
| 风险 | 可上传伪装为.bpmn的恶意文件 |
| 修复方案 | 校验XML结构和BPMN命名空间 |

### TD-P1-06: InputStream资源泄露

| 属性 | 详情 |
|------|------|
| 位置 | `ProcessDefinitionServiceImpl.java:166-173` |
| 风险 | 获取流程XML时InputStream未关闭 |
| 修复方案 | 使用try-with-resources |

### TD-P1-06: 任务变量名拼写错误（✅ 已修复）

| 属性 | 详情 |
|------|------|
| 位置 | `task/index.vue` |
| 修复 | 已改为 `taskList`，由开发者6在字段清理时一并修复 |

---

## P2 — 中等优先级（5项，原8项已修3项）

| 编号 | 问题 | 位置 | 说明 |
|------|------|------|------|
| TD-P2-03 | 设计器无撤销/重做 | lowflow-design | 用户误操作无法恢复 |
| TD-P2-04 | 设计器无节点拖拽排序 | lowflow-design | 无法调整节点位置 |
| TD-P2-05 | 流程模板管理缺失 | 全局 | 无法保存和复用流程模板 |
| TD-P2-06 | 设计器构建需手动复制 | 构建流程 | 易忘记同步到ruoyi-ui |
| TD-P2-07 | 流程版本对比缺失 | 全局 | 无法查看历史版本差异 |

---

## P3 — 低优先级（3项，原6项已修3项）

| 编号 | 问题 | 位置 | 说明 |
|------|------|------|------|
| TD-P3-01 | 前端ruoyi-ui无TypeScript | ruoyi-ui/ | Vue 2项目缺少类型安全 |
| TD-P3-04 | 消息通知未完整实现 | NotifyNode | 邮件/短信发送服务未对接 |
| TD-P3-06 | 无移动端适配 | ruoyi-ui | 未做响应式设计 |

---

## 风险统计

```
P0 阻断级:  ████ 1项（转换器代码重复）
P1 高优先级: ████████ 4项
P2 中优先级: ██████████ 5项
P3 低优先级: ██████ 3项
────────────────────────────────
总计: 13项（原25项，已修12项）
```

## 已修复（不再计入统计）

| 编号 | 问题 | 修复者 | 修复日期 |
|------|------|--------|---------|
| TD-P0-01 | JWT Token密钥硬编码 | Developer 4 | 2026-05-01 |
| TD-P0-02 | Activiti自动建表未关闭 | Developer 4 | 2026-05-01 |
| TD-P0-03 | postMessage targetOrigin通配符 | Developer 4 | 2026-05-01 |
| TD-P0-04 | FlowDesignController无权限注解 | Developer 4 | 2026-05-01 |
| TD-P1-02 | 节点递归无深度限制 | Developer 5 | 2026-05-01 |
| TD-P1-06 | tastList拼写错误 | Developer 6 | 2026-05-01 |
| TD-P2-01 | act_flow_design无索引 | Developer 4 | 2026-05-01 |
| TD-P2-02 | 生产日志级别为debug | Developer 4 | 2026-05-01 |
| TD-P2-08 | XSS过滤缺失 | Developer 5 | 2026-05-01 |
| TD-P3-02 | 高级表单字段占位过多 | Developer 6 | 2026-05-01 |
| TD-P3-03 | 任务审批缺少高级功能 | Developer 6 | 2026-05-01 |
| TD-P3-05 | 流程监控报表缺失 | Developer 6 | 2026-05-01 |
| TD-P1-01 | ApprovalNode multi空值 | 上一轮开发 | 2026-04-30 |
| BF-013 | 排他网关多end节点NPE | Developer 3 | 2026-04-30 |
| BF-014 | 审批人变量未遍历branches | Developer 3 | 2026-04-30 |
| BF-010 | ConditionNode conditions空值 | 上一轮开发 | 2026-04-30 |
| BF-012 | Activiti 7.x API方法名不兼容 | Developer 1 | 2026-04-30 |
| - | 待办任务查询返回空（taskAssignee） | Developer 2 | 2026-04-30 |
| - | 空表单审批SQL报错 | Developer 2 | 2026-04-30 |
| - | NotifyDelegate缺失 | Developer 3 | 2026-04-30 |

## 修复优先级建议

1. **第一阶段（已完成）**：5项P0安全修复 — Developer 4已完成4项，剩余转换器代码重复
2. **第二阶段（已完成）**：递归深度限制 + tastList拼写 + XSS过滤 — Developer 5完成
3. **第三阶段（已完成）**：高级审批功能 + 监控看板 + 字段清理 + 索引 + 日志级别 — Developer 4/6完成
4. **第四阶段（进行中）**：UEL白名单收紧 + 并发控制 + 体验优化 + 邮件/短信对接
