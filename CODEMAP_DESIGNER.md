# 流程设计器 & 转换器代码导航

> 本文档由代码扫描生成，供AI快速定位设计器和转换器代码。修改后请同步更新本文档。

## 一、lowflow-design（流程设计器前端）

### 基本信息
- **框架**: Vue 3.4.21 + Element Plus 2.7.2 + TypeScript + Vite
- **状态管理**: Pinia
- **路由**: Vue Router 4（Hash模式）
- **CSS**: UnoCSS + SCSS
- **位置**: `lowflow-design/src/`

### 目录结构

```
lowflow-design/src/
├── main.ts                    # 入口：注册Vue3/Pinia/Router/ElementPlus
├── App.vue                    # 根组件（中文locale配置）
├── router/index.ts            # 两个路由：/ (首页), /embed (嵌入模式)
│
├── views/
│   ├── home/index.vue         # 首页
│   ├── embed/index.vue        # ⭐ 嵌入模式（被iframe使用）
│   └── flowDesign/            # ⭐ 流程设计器核心
│       ├── index.vue          # 主容器（画布+缩放控制）
│       ├── nodes/             # 节点组件
│       │   ├── type.ts        # ⭐ 节点类型定义（TypeScript接口）
│       │   ├── Node.vue       # 基础节点组件
│       │   ├── StartNode.vue  # 发起人节点
│       │   ├── EndNode.vue    # 结束节点
│       │   ├── ApprovalNode.vue # 审批人节点
│       │   ├── CcNode.vue     # 抄送人节点
│       │   ├── TimerNode.vue  # 计时等待节点
│       │   ├── NotifyNode.vue # 消息通知节点
│       │   ├── ServiceNode.vue # 服务节点
│       │   ├── ConditionNode.vue # 条件分支节点
│       │   ├── ExclusiveNode.vue # 互斥分支节点
│       │   └── TreeNode.vue   # 递归节点渲染器
│       └── panels/            # 节点属性面板
│           ├── index.vue      # 面板容器（根据节点类型切换）
│           ├── StartPanel.vue # 发起人设置
│           ├── ApprovalPanel.vue # 审批人设置
│           ├── CcPanel.vue    # 抄送人设置
│           ├── TimerPanel.vue # 计时器设置
│           ├── NotifyPanel.vue # 通知设置
│           ├── ServicePanel.vue # 服务节点设置
│           ├── ConditionPanel.vue # 条件表达式编辑
│           ├── AssigneePanel.vue # 审批人分配设置
│           ├── ExecutionListeners.vue # 执行监听器
│           └── TaskListeners.vue     # 任务监听器
│
├── components/
│   ├── UserSelector/          # 用户选择器（Picker+Tag+入口）
│   ├── RoleSelector/          # 角色选择器
│   ├── AdvancedFilter/        # 高级筛选（条件表达式构建）
│   ├── Render/                # 表单字段渲染器（.tsx）
│   └── SvgIcon/               # SVG图标组件
│
├── api/
│   ├── index.ts               # Axios封装、XML下载
│   └── modules/
│       ├── user.ts            # GET /user/info, POST /user/list
│       ├── role.ts            # GET /role/info, POST /role/list
│       └── model.ts           # POST download BPMN XML
│
├── hooks/
│   └── useDraggableScroll.ts  # 画布拖拽滚动hook
│
├── mock/                      # Mock数据（开发用）
├── styles/                    # 全局样式
└── typings/                   # TypeScript类型定义
```

### ⭐ 节点类型体系 — nodes/type.ts

```typescript
// 支持的节点类型
type NodeType = 'start' | 'approval' | 'cc' | 'exclusive'
              | 'timer' | 'notify' | 'service' | 'condition' | 'end'

// 核心接口
FlowNode          // 基础节点: { id, name, type, next }
StartNode         // 发起人: 含表单属性
ApprovalNode      // 审批人: 多实例(会签/或签)、权限
CcNode            // 抄送人: 分配规则
TimerNode         // 计时: 延时类型和时长
NotifyNode        // 通知: 消息类型和接收人
ServiceNode       // 服务: 外部服务调用
ConditionNode     // 条件: 表达式组(AND/OR)
ExclusiveNode     // 互斥分支: 多条件分支
EndNode           // 结束
```

### ⭐ 嵌入模式 — views/embed/index.vue

这是被ruoyi-ui通过iframe加载的页面。

**postMessage通信协议**:

| 方向 | 事件类型 | 数据 | 说明 |
|------|---------|------|------|
| 父→设计器 | `loadProcess` | `{ processJson, fields }` | 加载已有流程设计 |
| 父→设计器 | `setReadOnly` | `boolean` | 设置只读模式 |
| 设计器→父 | `ready` | - | 设计器加载完成 |
| 设计器→父 | `processData` | `processJson` | 返回当前设计数据 |
| 设计器→父 | `save` | `processJson` | 触发保存 |
| 设计器→父 | `deploy` | `processJson` | 触发部署 |

### 构建与部署

```bash
pnpm dev       # 开发模式
pnpm build     # 构建 → dist/
# 构建后需复制到 ruoyi-ui/public/lowflow/ 才能在主项目中使用
```

---

## 二、lowflow-design-converter（JSON→BPMN转换器）

### 基本信息
- **框架**: Spring Boot 2.3.12 + Activiti 7.1.0.M6
- **Java版本**: 8
- **位置**: `lowflow-design-converter/src/`
- **端口**: 8080, 上下文: `/lowflow`

### 目录结构

```
lowflow-design-converter/src/main/java/com/lowflow/
├── controller/
│   └── ProcessModelController.java  # REST入口
├── model/
│   ├── ProcessModel.java     # ⭐ 流程模型（JSON根对象）
│   ├── Node.java             # ⭐ 节点基类（递归树结构）
│   ├── ApprovalNode.java     # 审批节点
│   ├── AssigneeNode.java     # 分配节点（审批/抄送的父类）
│   ├── CcNode.java           # 抄送节点
│   ├── ConditionNode.java    # 条件节点
│   ├── ExclusiveNode.java    # 互斥分支节点
│   ├── ServiceNode.java      # 服务节点
│   ├── TimerNode.java        # 计时节点
│   ├── NotifyNode.java       # 通知节点
│   ├── StartNode.java        # 开始节点
│   ├── EndNode.java          # 结束节点
│   ├── Trigger.java          # 条件表达式
│   ├── FilterRule.java       # 筛选规则
│   ├── UserOrGroup.java      # 用户/组引用
│   └── Listener.java         # 监听器
└── resources/
    └── application.yml       # 配置
```

### ⭐ 转换流程

```
前端JSON → ProcessModelController.downloadXml()
         → ProcessModel.toBpmnModel()
         → Node.convert() [递归]
         → 各子类Node.convert() [生成BPMN元素]
         → BpmnXMLConverter.convertToXML() [输出XML]
```

### JSON输入结构

```java
ProcessModel {
    Long id
    String code          // 流程编码
    String name          // 流程名称
    Node process         // ⭐ 根节点（递归树）
    Integer version
    Integer sort
    Long groupId
    String remark
}
```

### 核心转换逻辑

| 方法 | 所在类 | 作用 |
|------|--------|------|
| `toBpmnModel()` | ProcessModel | 创建BpmnModel和Process对象 |
| `convert(process, ...)` | Node | 递归入口，按type分派到子类 |
| `convert(...)` | ApprovalNode | 生成UserTask + 多实例配置 |
| `convert(...)` | ExclusiveNode | 生成ExclusiveGateway + 分支 |
| `buildSequence()` | Node | 创建SequenceFlow连线 |
| `toConditionExpression()` | ConditionNode | 条件→UEL表达式 |
| `buidEventListener()` | Node | 挂载执行/任务监听器 |

### 输出格式

标准 Activiti BPMN 2.0 XML:
- 命名空间: `https://activiti.org/bpmn20`
- 自动布局: `BpmnAutoLayout`
- 支持多实例(会签/或签)、执行监听器、任务监听器

---

## 三、数据流转全景

```
用户在四Tab页面操作
    ↓
① 基础设置: modelData(code/name/icon/iconColor/groupId/admins/remark)
② 表单设计: FormDesigner.drawingList → formJson字段
③ 流程设计: iframe postMessage('save') → processJson字段
④ 高级设置: withdrawEnabled/withdrawDays/titleType/titleExpression/printEnabled/duplicateHandler
    ↓ model-create.vue 点击保存
saveDesign() API → FlowDesignController → act_flow_design 全字段
    ↓ 点击发布时
设计器JSON → lowflow-design-converter → BPMN XML → Activiti引擎部署
    ↓
流程实例运行（任务分配/审批/流转）
```

**列表页入口**: `flow/design.vue` → 新增/编辑跳转 `flow/model-create.vue`
**iframe封装**: `flow/components/FlowDesignTab.vue`（从原design.vue的iframe逻辑提取）

## 变更日志

| 日期 | 变更 |
|------|------|
| 2026-04-30 | 初始创建 |
| 2026-04-30 | 数据流转更新：新增四Tab页面数据流，iframe通信从design.vue迁移到FlowDesignTab.vue |
