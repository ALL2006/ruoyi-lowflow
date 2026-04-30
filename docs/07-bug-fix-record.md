# Bug修复记录

> 版本：1.0 | 更新日期：2026-04-30

## 修复总览

共发现并修复14项Bug，全部已修复。

| 统计 | 数量 |
|------|------|
| ✅ 已修复 | 14 + 5项安全加固 |

---

## 已修复（9项）

### BF-001: iframe deploy按钮未回传processJson

| 属性 | 详情 |
|------|------|
| 严重度 | 阻断级 |
| 状态 | ✅ 已修复 |
| 修复位置 | `lowflow-design/src/views/embed/index.vue:55-57` |
| 影响 | 发布流程时processJson丢失 |

**修复内容**：handleDeploy()函数现在正确发送 `{ process, fields }` 数据到父页面。

```javascript
function handleDeploy() {
  sendToParent('deploy', { process: process.value, fields: fields.value })
}
```

---

### BF-002: handlePublish缺少先save再deploy逻辑

| 属性 | 详情 |
|------|------|
| 严重度 | 阻断级 |
| 状态 | ✅ 已修复 |
| 修复位置 | `ruoyi-ui/src/views/flow/model-create.vue:172-201` |
| 影响 | 发布时processJson未持久化到数据库，后端deploy读到空值 |

**修复内容**：handlePublish方法中先调用saveDesign API保存完整数据，保存成功后再调用deployDesign API部署。同时添加了MouseEvent类型检查。

---

### BF-003: ProcessModel code/name未从design实体补设

| 属性 | 详情 |
|------|------|
| 严重度 | 高 |
| 状态 | ✅ 已修复 |
| 修复位置 | `ruoyi-backend/ruoyi-activiti/.../ActFlowDesignServiceImpl.java:81-90` |
| 影响 | processJson中缺少code/name时转换失败 |

**修复内容**：deployFlowDesign()中反序列化ProcessModel后，检查code/name是否为null，如果为null则从ActFlowDesign实体补设。

---

### BF-004: process ID数字开头导致Activiti异常

| 属性 | 详情 |
|------|------|
| 严重度 | 高 |
| 状态 | ✅ 已修复 |
| 修复位置 | `ruoyi-backend/ruoyi-activiti/.../ActFlowDesignServiceImpl.java:85-87` |
| 影响 | XML规范要求ID不能以数字开头，Activiti部署失败 |

**修复内容**：检查code首字符，如果是数字则自动添加 `flow_` 前缀。

```java
if (code != null && !code.isEmpty() && Character.isDigit(code.charAt(0))) {
    processModel.setCode("flow_" + code);
}
```

---

### BF-005: ProcessModel @JsonIgnoreProperties缺失

| 属性 | 详情 |
|------|------|
| 严重度 | 中 |
| 状态 | ✅ 已修复 |
| 修复位置 | `ruoyi-backend/ruoyi-activiti/.../ProcessModel.java:24` |
| 影响 | processJson包含未知字段时反序列化失败 |

**修复内容**：在ProcessModel类上添加 `@JsonIgnoreProperties(ignoreUnknown = true)` 注解。

---

### BF-006: design.vue使用了不兼容的$modal方法

| 属性 | 详情 |
|------|------|
| 严重度 | 中 |
| 状态 | ✅ 已修复 |
| 修复位置 | `ruoyi-ui/src/views/flow/design.vue:109,124` |
| 影响 | 消息提示无法显示 |

**修复内容**：将 `$modal.msgSuccess` / `$modal.confirm` 替换为 `$message.success` / `$confirm`。

---

### BF-007: 后端save未返回ID / deploy无空值校验

| 属性 | 详情 |
|------|------|
| 严重度 | 高 |
| 状态 | ✅ 已修复 |
| 修复位置 | `FlowDesignController.java:42,54-56` + `model-create.vue:177-179` |
| 影响 | 新增模型后无法获取ID，空processJson导致部署失败 |

**修复内容**：
- Controller的save方法在新增时返回 `actFlowDesign.getId()`
- Controller的deploy方法增加processJson非空校验
- 前端handlePublish增加processJson和formJson非空校验

---

### BF-008: postMessage Vue Proxy序列化失败

| 属性 | 详情 |
|------|------|
| 严重度 | 阻断级 |
| 状态 | ✅ 已修复 |
| 修复位置 | `embed/index.vue:46-48` + `FlowDesignTab.vue:50,53` |
| 影响 | Vue 3的Proxy对象无法通过Structured Clone Algorithm传递，postMessage抛异常 |

**修复内容**：发送前使用 `JSON.parse(JSON.stringify())` 去除Proxy包装。

---

### BF-009: lowflow-design API未适配若依后端

| 属性 | 详情 |
|------|------|
| 严重度 | 高 |
| 状态 | ✅ 已修复 |
| 修复位置 | `lowflow-design/src/api/modules/user.ts` + `role.ts` |
| 影响 | 设计器中无法加载用户列表和角色列表 |

**修复内容**：API路径改为若依标准接口（`/system/user/list`、`/system/role/list`），axios拦截器添加Cookie Token读取。

---

### BF-010: ConditionNode conditions空值防护

| 属性 | 详情 |
|------|------|
| 严重度 | 中 |
| 状态 | ✅ 已修复 |
| 修复位置 | `ruoyi-backend/ruoyi-activiti/.../ConditionNode.java:116` |
| 影响 | conditions为null时NPE |

**修复内容**：convert()方法中已添加 `if (this.getConditions() != null)` 检查，null时跳过条件表达式设置，使用默认分支。

---

### BF-011: ApprovalNode multi属性空值

| 属性 | 详情 |
|------|------|
| 严重度 | P1 高 |
| 状态 | ✅ 已修复 |
| 修复位置 | `ruoyi-backend/ruoyi-activiti/.../ApprovalNode.java:62-64` |
| 影响 | multi为null时审批节点无多实例配置 |

**修复内容**：在 if-else 链最前面增加了 null 分支处理，默认退化为或签（SINGLE）行为：

```java
if (this.getMulti() == null) {
    multiInstanceLoopCharacteristics.setSequential(false);
    multiInstanceLoopCharacteristics.setCompletionCondition("${nrOfCompletedInstances > 0}");
}
```

---

### BF-012: Activiti 7.x API方法名不兼容

| 属性 | 详情 |
|------|------|
| 严重度 | 阻断级 |
| 状态 | ✅ 已修复 |
| 修复位置 | `ProcessStartServiceImpl.java` |
| 影响 | orderByStartTime() 方法不存在，查询失败 |

**修复内容**：`orderByStartTime()` → `orderByProcessInstanceStartTime()`，适配 Activiti 7.x API。

---

### BF-013: 排他网关(ExclusiveNode)多end节点NPE

| 属性 | 详情 |
|------|------|
| 严重度 | 阻断级 |
| 状态 | ✅ 已修复 |
| 修复位置 | `ExclusiveNode.java`（+62行重写） |
| 影响 | 条件分支流程无法部署 |

**修复内容**：
- 创建 merge ExclusiveGateway，标准菱形结构（fork → branches → merge）
- 补齐条件节点 pid（`branch.setPid(this.getId())`）
- removeBranchEndNodes() 移除分支末尾 end 节点，由 branchId 机制连到 merge 网关

---

### BF-014: 审批人变量提取未遍历branches

| 属性 | 详情 |
|------|------|
| 严重度 | 高 |
| 状态 | ✅ 已修复 |
| 修复位置 | `ProcessStartServiceImpl.java` (+6行) |
| 影响 | 排他网关分支内的审批节点 assignee 变量未注册，运行时报 ${xxCollection} 未定义 |

**修复内容**：collectAssigneeVariables() 方法增加 branches 数组遍历，递归提取排他网关分支内审批节点的用户变量。
