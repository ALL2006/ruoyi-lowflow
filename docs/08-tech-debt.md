# 技术债与风险评估

> 版本：1.0 | 更新日期：2026-04-30

## 风险分级标准

| 等级 | 含义 | 响应时间 |
|------|------|---------|
| P0 阻断级 | 系统不可用或存在重大安全漏洞 | 立即修复 |
| P1 高优先级 | 核心功能受损或存在明显安全风险 | 1周内修复 |
| P2 中等优先级 | 功能不完善或存在潜在风险 | 迭代中修复 |
| P3 低优先级 | 体验问题或代码优化 | 有空再修 |

---

## P0 — 阻断级（5项）

### TD-P0-01: JWT Token密钥硬编码

| 属性 | 详情 |
|------|------|
| 位置 | `application.yml:40` |
| 当前值 | `"abcdefghijklmnopqrstuvwxyz"` |
| 风险 | 密钥可被反编译获取，攻击者可伪造任意用户Token |
| 修复方案 | 使用环境变量注入，至少64字符随机字符串 |

### TD-P0-02: Activiti自动建表未关闭

| 属性 | 详情 |
|------|------|
| 位置 | `application.yml:30` |
| 当前值 | `database-schema-update: true` |
| 风险 | 生产环境启动时可能自动修改数据库结构，导致数据丢失或不兼容 |
| 修复方案 | 生产环境设为 `false`，使用Flyway/Liquibase管理数据库迁移 |

### TD-P0-03: postMessage targetOrigin使用通配符

| 属性 | 详情 |
|------|------|
| 位置 | `FlowDesignTab.vue:50,53` + `embed/index.vue:48` |
| 当前值 | `'*'` |
| 风险 | 任何窗口都能接收/发送消息，存在跨站脚本攻击风险 |
| 修复方案 | 指定具体的origin，如 `window.location.origin` |

### TD-P0-04: FlowDesignController无权限注解

| 属性 | 详情 |
|------|------|
| 位置 | `FlowDesignController.java` 全部方法 |
| 风险 | 所有流程设计API（增删改查+部署）无权限校验，任何登录用户可操作 |
| 修复方案 | 添加 `@PreAuthorize("@ss.hasPermi('flow:design:xxx')")` |

### TD-P0-05: 转换器代码严重重复

| 属性 | 详情 |
|------|------|
| 位置 | `lowflow-design-converter/src/` vs `ruoyi-backend/ruoyi-activiti/src/com/lowflow/` |
| 风险 | ProcessModel + 所有Node类完全重复，修改一处时极易遗漏另一处 |
| 修复方案 | 抽取共享模块，或主后端直接调用converter REST API |

---

## P1 — 高优先级（6项）

### TD-P1-02: 节点递归无深度限制

| 属性 | 详情 |
|------|------|
| 位置 | `Node.java:convert()` |
| 风险 | 复杂流程（如恶意构造的循环引用）可能导致栈溢出 |
| 修复方案 | 添加递归深度计数器，超过阈值抛异常 |

### TD-P1-03: 条件表达式注入风险

| 属性 | 详情 |
|------|------|
| 位置 | `ConditionNode.java:64-106` |
| 风险 | UEL表达式直接拼接字段名和值，无白名单校验 |
| 修复方案 | 对字段名做白名单校验（只允许formJson中的vModel值） |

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

### TD-P1-06: 任务变量名拼写错误

| 属性 | 详情 |
|------|------|
| 位置 | `task/index.vue` |
| 风险 | `tastList` 应为 `taskList`，影响可读性 |
| 修复方案 | 全局替换 |

---

## P2 — 中等优先级（8项）

| 编号 | 问题 | 位置 | 说明 |
|------|------|------|------|
| TD-P2-01 | act_flow_design无索引 | Mapper XML | code/name/groupId字段缺少索引 |
| TD-P2-02 | 生产日志级别为debug | application.yml:4 | 日志量过大影响性能 |
| TD-P2-03 | 设计器无撤销/重做 | lowflow-design | 用户误操作无法恢复 |
| TD-P2-04 | 设计器无节点拖拽排序 | lowflow-design | 无法调整节点位置 |
| TD-P2-05 | 流程模板管理缺失 | 全局 | 无法保存和复用流程模板 |
| TD-P2-06 | 设计器构建需手动复制 | 构建流程 | 易忘记同步到ruoyi-ui |
| TD-P2-07 | 流程版本对比缺失 | 全局 | 无法查看历史版本差异 |
| TD-P2-08 | XSS过滤缺失 | 后端 | processJson/formJson内容未过滤 |

---

## P3 — 低优先级（6项）

| 编号 | 问题 | 位置 | 说明 |
|------|------|------|------|
| TD-P3-01 | 前端ruoyi-ui无TypeScript | ruoyi-ui/ | Vue 2项目缺少类型安全 |
| TD-P3-02 | 高级表单字段占位过多 | FormDesigner.vue | 8/14高级字段为空壳 |
| TD-P3-03 | 任务审批缺少高级功能 | task/ | 无转办/委派/加签/退回 |
| TD-P3-04 | 消息通知未完整实现 | NotifyNode | 邮件/短信发送服务未对接 |
| TD-P3-05 | 流程监控报表缺失 | 全局 | 无效率分析、超时统计 |
| TD-P3-06 | 无移动端适配 | ruoyi-ui | 未做响应式设计 |

---

## 风险统计

```
P0 阻断级:  ████████████████ 5项（全部为安全问题）
P1 高优先级: ████████████ 6项
P2 中优先级: ████████████ 8项
P3 低优先级: ████████ 6项
────────────────────────────────
总计: 25项
```

## 已修复（不再计入统计）

| 编号 | 问题 | 修复者 | 修复日期 |
|------|------|--------|---------|
| TD-P1-01 | ApprovalNode multi空值 | 上一轮开发 | 2026-04-30 |
| BF-013 | 排他网关多end节点NPE | Developer 3 | 2026-04-30 |
| BF-014 | 审批人变量未遍历branches | Developer 3 | 2026-04-30 |
| BF-010 | ConditionNode conditions空值 | 上一轮开发 | 2026-04-30 |
| BF-012 | Activiti 7.x API方法名不兼容 | Developer 1 | 2026-04-30 |
| - | 待办任务查询返回空（taskAssignee） | Developer 2 | 2026-04-30 |
| - | 空表单审批SQL报错 | Developer 2 | 2026-04-30 |
| - | NotifyDelegate缺失 | Developer 3 | 2026-04-30 |

## 修复优先级建议

1. **第一阶段（1-2天）**：修复全部5项P0 — 生产安全底线
2. **第二阶段（2-3天）**：修复P1-01至P1-03 — 核心功能保障
3. **第三阶段（1周）**：修复P1-04至P1-06 + P2-01至P2-03 — 体验优化
4. **第四阶段（持续）**：P2-04至P2-08 + P3 — 迭代改进
