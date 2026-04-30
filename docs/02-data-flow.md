# 数据流转文档

> 版本：1.0 | 更新日期：2026-04-30

## 1. 流程设计保存

```
用户操作四Tab页面
│
├─ ① 基础设置: modelData(code/name/icon/iconColor/groupId/admins/remark)
├─ ② 表单设计: FormDesigner.drawingList → formJson字段
├─ ③ 流程设计: iframe postMessage('save') → processJson字段
├─ ④ 高级设置: withdrawEnabled/withdrawDays/titleType/...
│
↓ model-create.vue handleSave()
│
├─ collectFormData() — 收集各Tab数据
├─ 构建完整 ActFlowDesign 对象
│
↓ saveDesign API — POST /activiti/design/save
│
├─ FlowDesignController.save()
│   ├─ 判断新增还是更新（actFlowDesign.id是否为null）
│   └─ 调用 ActFlowDesignServiceImpl
│       ├─ insertActFlowDesign() — 新增
│       └─ updateActFlowDesign() — 更新
│
↓ ActFlowDesignMapper.xml — SQL执行
│
└─ MySQL act_flow_design 表 — 全字段写入
    ├─ processJson (TEXT) — 流程设计JSON
    ├─ formJson (TEXT) — 表单设计JSON
    └─ 其他20+字段
```

### 关键代码位置

| 步骤 | 文件 | 关键方法/行 |
|------|------|------------|
| 数据收集 | `ruoyi-ui/src/views/flow/model-create.vue` | `collectFormData()` |
| API调用 | `ruoyi-ui/src/api/activiti/flowDesign.js` | `saveDesign(data)` |
| Controller | `ruoyi-backend/ruoyi-activiti/.../controller/FlowDesignController.java` | `save()` :35-45 |
| Service | `ruoyi-backend/ruoyi-activiti/.../ActFlowDesignServiceImpl.java` | `insertActFlowDesign()` |
| Mapper | `ruoyi-backend/ruoyi-activiti/.../ActFlowDesignMapper.xml` | `insertActFlowDesign` |

## 2. 流程发布部署

```
用户点击"发布"按钮
│
├─ FlowDesignTab.vue 监听iframe deploy事件
│   └─ $emit('deploy', processJson)
│
↓ model-create.vue handlePublish(processJson)
│
├─ typeof processJson === 'string' 类型检查
├─ collectFormData() — 收集表单数据
├─ 前端校验（processJson非空、formJson非空）
│
↓ saveDesign API — 先保存最新数据
│
├─ 保存成功后获取 design ID
│
↓ deployDesign API — POST /activiti/design/deploy?id={id}
│
├─ FlowDesignController.deploy()
│   ├─ 校验design存在（id查询）
│   └─ 校验processJson非空
│
↓ ActFlowDesignServiceImpl.deployFlowDesign(id)
│
├─ 1. 从DB加载ActFlowDesign
├─ 2. JSON反序列化 → ProcessModel对象
│   └─ ObjectMapper.readValue(processJson, ProcessModel.class)
├─ 3. 字段补全
│   ├─ code为null → 从design.getCode()补设
│   ├─ name为null → 从design.getName()补设
│   └─ code数字开头 → 自动加"flow_"前缀
├─ 4. processModel.toBpmnModel() — JSON转BPMN模型
│   ├─ 创建BpmnModel + Process对象
│   └─ Node.convert() 递归转换所有节点
├─ 5. BpmnAutoLayout 自动布局
├─ 6. BpmnXMLConverter.convertToXML() → BPMN XML字符串
│
↓ RepositoryService.createDeployment()
│
└─ Activiti引擎部署
    ├─ act_re_deployment — 部署记录
    ├─ act_re_procdef — 流程定义（含版本号）
    └─ act_ge_bytearray — BPMN XML字节资源
```

### 关键代码位置

| 步骤 | 文件 | 关键方法/行 |
|------|------|------------|
| 前端发布入口 | `model-create.vue` | `handlePublish()` :172-201 |
| Controller部署 | `FlowDesignController.java` | `deploy()` :47-63 |
| Service部署 | `ActFlowDesignServiceImpl.java` | `deployFlowDesign()` :74-104 |
| BPMN转换入口 | `ProcessModel.java` | `toBpmnModel()` :37-60 |
| 节点递归转换 | `Node.java` 及所有子类 | `convert()` |
| XML输出 | `BpmnXMLConverter` | `convertToXML()` |

## 3. JSON→BPMN节点转换映射

```
前端JSON节点                    BPMN元素
─────────────────────────────────────────────────────
StartNode                  →   StartEvent
                               + SequenceFlow → 下一节点
EndNode                    →   EndEvent
ApprovalNode               →   UserTask
  .multi = SINGLE          →     （单人审批）
  .multi = SEQUENTIAL      →     + MultiInstanceLoopCharacteristics (串行)
  .multi = JOINT           →     + MultiInstanceLoopCharacteristics (会签)
                               + TaskListener (如有)
                               + SequenceFlow → 下一节点
CcNode                     →   ServiceTask (抄送逻辑)
NotifyNode                 →   ServiceTask (通知逻辑)
ServiceNode                →   ServiceTask (外部调用)
TimerNode                  →   IntermediateCatchEvent
  .type = DURATION         →     + TimerEventDefinition (持续时间)
  .type = DATE             →     + TimerEventDefinition (固定时间)
ExclusiveNode              →   ExclusiveGateway
  ├─ ConditionNode[0]      →     + SequenceFlow (条件1)
  │   .conditions[]        →       conditionExpression = UEL表达式
  ├─ ConditionNode[1]      →     + SequenceFlow (条件2)
  └─ ...                   →     + SequenceFlow (默认分支)
ConditionNode              →   (嵌入到ExclusiveGateway的分支中)
  .conditions[].field      →     ${field}
  .conditions[].operator   →     eq/ne/in/ni/lk/gt/lt/ge/le/bw/empty/notEmpty
  .conditions[].value      →     字面值
```

## 4. 条件表达式转换逻辑

ConditionNode将前端条件转换为Activiti UEL表达式：

| 操作符 | 前端值 | UEL表达式 |
|--------|--------|----------|
| eq (等于) | `"张三"` | `${field == '张三'}` |
| ne (不等于) | `"李四"` | `${field != '李四'}` |
| gt (大于) | `100` | `${field > 100}` |
| lt (小于) | `50` | `${field < 50}` |
| in (包含) | `["A","B"]` | `${field == 'A' or field == 'B'}` |
| lk (包含) | `"关键词"` | `${field.indexOf('关键词') != -1}` |
| empty (为空) | — | `${empty field}` |
| notEmpty (不为空) | — | `${!empty field}` |

条件组间支持 AND / OR 组合。

**代码位置**：`ConditionNode.java:64-106`（`toConditionExpression()`方法）

## 5. 任务审批数据流

```
流程实例已创建（通过部署+发起）
│
↓ 用户登录系统，进入待办任务
│
├─ TaskController GET /task
│   ├─ taskRuntime.tasks() — 获取当前用户待办
│   └─ 查询关联的流程定义信息
│
↓ task/index.vue 展示任务列表
│
├─ 用户点击"处理"按钮
│
↓ GET /task/formDataShow/{taskID}
│
├─ ActTaskServiceImpl.formDataShow()
│   ├─ taskRuntime.task(taskID) — 获取任务信息
│   ├─ 获取Task的formKey — 找到关联的ActFlowDesign
│   ├─ 从act_flow_design读取formJson
│   └─ 从act_workflow_formdata读取已填写的表单数据
│
↓ 渲染表单供用户填写
│
├─ 用户填写表单，点击提交
│
↓ POST /task/formDataSave/{taskID}
│
├─ ActTaskServiceImpl.formDataSave()
│   ├─ 解析表单数据（fieldId → fieldName → fieldValue）
│   ├─ 写入act_workflow_formdata表
│   └─ taskRuntime.complete(taskID) — 完成任务
│
↓ Activiti引擎自动流转
│
└─ 根据BPMN定义：
    ├─ 有条件分支 → 计算表达式，走对应分支
    ├─ 有会签 → 等待所有人审批
    └─ 到达EndEvent → 流程结束
```

### 关键代码位置

| 步骤 | 文件 | 方法 |
|------|------|------|
| 任务列表 | `TaskController.java` | `list()` |
| 表单查看 | `ActTaskServiceImpl.java` | `formDataShow()` :64-88 |
| 表单保存 | `ActTaskServiceImpl.java` | `formDataSave()` :91-124 |
| 前端任务页 | `ruoyi-ui/src/views/activiti/task/index.vue` | — |

## 6. iframe postMessage通信时序

```
ruoyi-ui (父页面)                           lowflow-design (iframe)
─────────────────                           ────────────────────────
FlowDesignTab.vue                           embed/index.vue
    │                                              │
    │  1. iframe加载 /lowflow/index.html#/embed    │
    │─────────────────────────────────────────────→│
    │                                              │
    │  2. 设计器初始化完成                          │
    │←────── { type: 'ready' } ────────────────────│
    │                                              │
    │  3. 编辑模式：发送已有流程数据                 │
    │────── { type: 'loadProcess',                 │
    │          data: { process, fields } } ───────→│
    │                                              │
    │         ... 用户设计流程 ...                  │
    │                                              │
    │  4a. 用户点保存                               │
    │←────── { type: 'save',                       │
    │          data: { process, fields } } ────────│
    │                                              │
    │  4b. 用户点部署                               │
    │←────── { type: 'deploy',                     │
    │          data: { process, fields } } ────────│
    │                                              │
    │  5. 父页面请求数据                            │
    │────── { type: 'getProcess' } ───────────────→│
    │←────── { type: 'processData',                │
    │          data: process } ────────────────────│
```

### 序列化处理

由于Vue 3的Proxy对象无法通过postMessage传递（Structured Clone Algorithm不支持），发送前必须序列化：

```javascript
// embed/index.vue:46-48
const plain = JSON.parse(JSON.stringify(data ?? {}))
window.parent.postMessage({ type, data: plain }, '*')
```

```javascript
// FlowDesignTab.vue:50
const processJson = JSON.stringify({ process: data.process, fields: data.fields })
```

## 7. 数据存储格式

### 7.1 processJson结构

```json
{
  "id": "node_xxxx",
  "name": "流程名称",
  "type": "start",
  "next": {
    "id": "node_yyyy",
    "name": "审批人",
    "type": "approval",
    "multi": "SINGLE",
    "assignee": [...],
    "next": {
      "id": "node_zzzz",
      "type": "end"
    }
  }
}
```

### 7.2 formJson结构

```json
{
  "drawingList": [
    {
      "layout": "colFormItem",
      "tag": "el-input",
      "label": "请假原因",
      "vModel": "field_1",
      "required": true,
      "regList": []
    }
  ],
  "formConf": {
    "formRef": "elForm",
    "labelWidth": 100,
    "size": "medium"
  }
}
```
