# 工作流引擎模块详解

> 版本：1.0 | 更新日期：2026-04-30

## 1. 模块概述

工作流引擎模块基于Activiti 7.1.0.M6，负责流程的部署、运行、任务分配和状态管理。集成在 `ruoyi-activiti` Maven模块中，通过Spring Boot自动配置内嵌Activiti引擎。

## 2. 核心类清单

### 2.1 Controller层

| Controller | 路径前缀 | 职责 |
|-----------|---------|------|
| FlowDesignController | `/activiti/design` | 流程设计CRUD + 部署 |
| TaskController | `/task` | 任务查询 + 表单审批 |
| ProcessDefinitionController | `/processDefinition` | 流程定义管理 |
| ActivitiHistoryController | `/activitiHistory` | 流程历史 + 高亮图 |
| HistoryFormDataController | `/historyFromData` | 表单历史查询 |

### 2.2 Service层

| Service | 实现 | 核心方法 |
|---------|------|---------|
| IActFlowDesignService | ActFlowDesignServiceImpl | insertDesign, updateDesign, deployFlowDesign |
| IActTaskService | ActTaskServiceImpl | formDataShow, formDataSave |
| IProcessDefinitionService | ProcessDefinitionServiceImpl | uploadStreamAndDeployment, suspendOrActiveApply, getProcessDefineXML |
| IActivitiHistoryService | ActivitiHistoryServiceImpl | gethighLine |
| IActWorkflowFormDataService | ActWorkflowFormDataServiceImpl | 动态表单数据CRUD |
| IFormHistoryDataService | FormHistoryDataServiceImpl | 表单历史版本 |
| IWorkflowLeaveService | WorkflowLeaveServiceImpl | 请假业务CRUD |

### 2.3 JSON→BPMN转换类

| 类 | 位置 | 职责 |
|----|------|------|
| ProcessModel | `com.lowflow.pojo.ProcessModel` | 流程模型根对象，toBpmnModel()入口 |
| Node | `com.lowflow.pojo.node.Node` | 节点抽象基类，convert()递归分派 |
| StartNode | `com.lowflow.pojo.node.StartNode` | StartEvent生成 |
| EndNode | `com.lowflow.pojo.node.EndNode` | EndEvent生成 |
| ApprovalNode | `com.lowflow.pojo.node.ApprovalNode` | UserTask + 多实例 |
| CcNode | `com.lowflow.pojo.node.CcNode` | 抄送ServiceTask |
| NotifyNode | `com.lowflow.pojo.node.NotifyNode` | 通知ServiceTask |
| ServiceNode | `com.lowflow.pojo.node.ServiceNode` | 外部服务ServiceTask |
| TimerNode | `com.lowflow.pojo.node.TimerNode` | IntermediateCatchEvent |
| ExclusiveNode | `com.lowflow.pojo.node.ExclusiveNode` | ExclusiveGateway + 分支 |
| ConditionNode | `com.lowflow.pojo.node.ConditionNode` | UEL条件表达式转换 |
| AssigneeNode | `com.lowflow.pojo.node.AssigneeNode` | 审批人分配基类 |
| BranchNode | `com.lowflow.pojo.node.BranchNode` | 分支基类 |

## 3. 部署流程详解

### 3.1 deployFlowDesign() 核心逻辑

```java
// ActFlowDesignServiceImpl.java:74-104
public void deployFlowDesign(Long id) {
    // 1. 从DB查询流程设计
    ActFlowDesign design = actFlowDesignMapper.selectActFlowDesignById(id);

    // 2. JSON反序列化
    ProcessModel processModel = objectMapper.readValue(
        design.getProcessJson(), ProcessModel.class
    );

    // 3. 字段补全
    if (processModel.getCode() == null)
        processModel.setCode(design.getCode());
    if (processModel.getName() == null)
        processModel.setName(design.getName());

    // 4. 数字开头加前缀
    String code = processModel.getCode();
    if (code != null && !code.isEmpty() && Character.isDigit(code.charAt(0))) {
        processModel.setCode("flow_" + code);
    }

    // 5. JSON → BPMN模型
    BpmnModel bpmnModel = processModel.toBpmnModel();

    // 6. BPMN模型 → XML
    byte[] xmlBytes = new BpmnXMLConverter().convertToXML(bpmnModel);

    // 7. 部署到Activiti
    repositoryService.createDeployment()
        .name(design.getName())
        .addBytes(design.getCode() + ".bpmn", xmlBytes)
        .deploy();
}
```

### 3.2 BPMN转换递归逻辑

```
ProcessModel.toBpmnModel()
│
├─ 创建 BpmnModel + Process
├─ 设置 process.setId(code), process.setName(name)
│
└─ root.convert() — 递归入口
    │
    ├─ type="start" → StartNode.convert()
    │   ├─ new StartEvent → setId/setName
    │   ├─ buildSequence(next) → SequenceFlow
    │   └─ next.convert() → 递归
    │
    ├─ type="approval" → ApprovalNode.convert()
    │   ├─ new UserTask → setId/setName
    │   ├─ 多实例配置：
    │   │   ├─ SEQUENTIAL → 串行会签
    │   │   ├─ JOINT → 并行会签（含通过百分比）
    │   │   └─ SINGLE → 单人审批（无多实例）
    │   ├─ 任务监听器 → TaskListener
    │   ├─ buildSequence(next) → SequenceFlow
    │   └─ next.convert() → 递归
    │
    ├─ type="exclusive" → ExclusiveNode.convert()
    │   ├─ new ExclusiveGateway
    │   ├─ 遍历 branches[]：
    │   │   ├─ ConditionNode → toConditionExpression() → UEL
    │   │   ├─ buildSequence(branch.children) → 分支SequenceFlow
    │   │   └─ children.convert() → 递归分支内节点
    │   ├─ 默认分支（第一个条件）
    │   └─ 所有分支汇聚到同一出口
    │
    ├─ type="timer" → TimerNode.convert()
    │   ├─ new IntermediateCatchEvent
    │   ├─ TimerEventDefinition：
    │   │   ├─ DURATION → timeDuration
    │   │   └─ DATE → timeDate
    │   └─ next.convert() → 递归
    │
    ├─ type="cc" → CcNode.convert() → ServiceTask
    ├─ type="notify" → NotifyNode.convert() → ServiceTask
    ├─ type="service" → ServiceNode.convert() → ServiceTask
    │
    └─ type="end" → EndNode.convert() → EndEvent（终止递归）
```

## 4. 任务审批流程

### 4.1 任务查询

```java
// ActTaskServiceImpl.java:45-61
// 通过Activiti TaskRuntime API查询当前用户任务
// 关联查询：任务 → 流程定义 → 流程设计（获取formJson）
```

### 4.2 表单数据展示

```java
// ActTaskServiceImpl.java:64-88
public Map<String, Object> formDataShow(String taskID) {
    // 1. 获取Task信息
    Task task = taskRuntime.task(taskID);
    // 2. 获取formKey → 关联到act_flow_design
    // 3. 读取formJson（表单定义）
    // 4. 读取act_workflow_formdata（已填数据）
    // 5. 合并返回
}
```

### 4.3 表单数据保存与任务完成

```java
// ActTaskServiceImpl.java:91-124
public void formDataSave(String taskID, List<Map<String, Object>> formData) {
    // 1. 解析表单数据
    // 2. 写入act_workflow_formdata表
    // 3. 调用 taskRuntime.complete(taskID) 完成任务
    // 4. Activiti引擎自动流转到下一节点
}
```

## 5. 流程定义管理

| 操作 | 方法 | API |
|------|------|-----|
| 列表查询 | selectProcessDefinitionList | GET /processDefinition/list |
| 文件部署 | uploadStreamAndDeployment | POST /processDefinition/uploadStreamAndDeployment |
| 挂起/激活 | suspendOrActiveApply | POST /processDefinition/suspendOrActiveApply |
| 删除定义 | removeDefinition | DELETE /processDefinition/remove/{id} |
| 导出XML | getProcessDefineXML | GET /processDefinition/getProcessDefineXML |

## 6. 请假业务流（示例）

### 6.1 数据库表

```sql
-- workflow_leave
CREATE TABLE workflow_leave (
    id          BIGINT PRIMARY KEY AUTO_INCREMENT,
    instance_id VARCHAR(64),    -- 关联Activiti流程实例ID
    type        VARCHAR(32),     -- 请假类型
    title       VARCHAR(128),    -- 标题
    reason      VARCHAR(500),    -- 原因
    start_time  DATETIME,        -- 开始时间
    end_time    DATETIME,        -- 结束时间
    state       VARCHAR(32)      -- 状态
);
```

### 6.2 API

| 接口 | 方法 | 说明 |
|------|------|------|
| /workflow/leave/list | GET | 我的请假列表 |
| /workflow/leave/listAll | GET | 所有请假列表 |
| /workflow/leave/{id} | GET | 请假详情 |
| /workflow/leave | POST | 新增请假 |
| /workflow/leave | PUT | 更新请假 |
| /workflow/leave/{id} | DELETE | 删除请假 |

## 7. Activiti配置

```yaml
# application.yml
activiti:
  check-process-definitions: false   # 启动时不检查流程定义
  database-schema-update: true       # 自动更新数据库schema
  history-level: full                # 记录完整历史
```

## 8. 已知问题

| 问题 | 严重度 | 位置 | 说明 |
|------|--------|------|------|
| 无权限注解 | P0 | FlowDesignController | 所有接口无权限校验 |
| 任务并发控制缺失 | P1 | ActTaskServiceImpl | 任务认领无锁 |
| 文件上传仅校验扩展名 | P1 | ProcessDefinitionServiceImpl:125 | 可上传恶意文件 |
| InputStream资源泄露 | P1 | ProcessDefinitionServiceImpl:166-173 | 未使用try-with-resources |
| ApprovalNode multi空值 | P1 | ApprovalNode.java:64 | multi为null时不设置多实例 |
| ConditionNode conditions空值 | P2 | ConditionNode.java:118 | conditions为null时NPE |
| 递归无深度限制 | P2 | Node.java:convert() | 复杂流程可能栈溢出 |
