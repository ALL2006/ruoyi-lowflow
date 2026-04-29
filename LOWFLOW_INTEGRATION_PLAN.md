# LowFlow 流程设计器集成计划

> 本文档是完整的技术交接文档，供下一个 AI 会话直接接手开发。

---

## 一、项目背景

### 目标
在现有的若依(RuoYi) + Activiti 工作流项目中，集成 lowflow-design 低代码流程设计器，**完全替代**现有的 bpmn-js 设计器。

### 用户决策（已确认）
- **方案选择**：方案A — lowflow-design 独立编译，iframe 全屏嵌入若依
- **Activiti 版本**：若依从 7.1.0.M4 **升级到 7.1.0.M6**（匹配 converter）
- **设计器定位**：完全替代 bpmn-js，不保留旧设计器
- **嵌入形态**：若依侧边栏新增独立菜单页，iframe 全屏加载设计器

---

## 二、涉及的项目和目录

所有项目都在 `E:/newProject/` 下：

| 目录 | 说明 |
|------|------|
| `ruoyi-vue-activiti-master-master-21ab2cd91b9bb0f1fe0d131c6339b61e0f8da8e6/` | 若依后端（Java） |
| `ruoyi-ui-main-dc9a5ec4956744b170fcd867301f7e925ab2cc7c/` | 若依前端（Vue 2） |
| `ruoyi-uniapp-master-master-0f957ff295ed3923f49a2346769ad57f3f11cb56/` | 小程序（不涉及） |
| `lowflow-design/` | lowflow-design 前端源码（Vue 3） |
| `lowflow-design-converter/` | JSON→BPMN XML 转换器（Java，Activiti 分支） |

### 若依后端关键路径
```
ruoyi-vue-activiti-.../
├── pom.xml                          # 根 pom，管理 Spring Boot 2.2.6 + Java 8
├── ruoyi-admin/                     # 启动模块，application.yml 在这里
├── ruoyi-activiti/                  # Activiti 集成模块 ★ 重点改造
│   └── pom.xml                      # 当前 Activiti 7.1.0.M4
├── ruoyi-workflow/                  # 工作流业务（请假流程）
├── ruoyi-system/                    # 系统管理
├── ruoyi-framework/                 # 安全/拦截器等基础
├── ruoyi-common/                    # 工具类
├── ruoyi-quartz/                    # 定时任务
└── ruoyi-generator/                 # 代码生成
```

### 若依前端关键路径
```
ruoyi-ui-main-.../
├── src/
│   ├── api/activiti/               # Activiti API 调用
│   │   ├── definition.js           # 流程定义 API
│   │   ├── task.js                 # 任务 API
│   │   └── historyFormdata.js      # 历史数据 API
│   ├── api/workflow/leave.js       # 请假业务 API
│   ├── views/workflow/             # 工作流页面
│   ├── router/index.js             # 路由（动态菜单从后端加载）
│   └── store/modules/permission.js # 动态路由加载
├── ruoyi-bpmnjs/                   # ★ 旧的 bpmn-js 设计器（将被删除）
└── vue.config.js
```

### lowflow-design 前端关键路径
```
lowflow-design/
├── src/
│   ├── views/flowDesign/           # ★ 核心设计器
│   │   ├── index.vue               # 主组件（接收 process/fields/props）
│   │   ├── nodes/                  # 节点组件（TreeNode.vue 等）
│   │   │   └── type.ts             # 节点类型定义
│   │   └── panels/                 # 属性面板（审批/抄送/条件/计时等）
│   ├── components/                 # 通用组件
│   │   ├── Render/type.ts          # 表单字段类型定义
│   │   ├── UserSelector/           # 用户选择器
│   │   ├── RoleSelector/           # 角色选择器
│   │   └── AdvancedFilter/         # 高级筛选（条件分支用）
│   ├── hooks/useDraggableScroll.ts # 拖拽滚动
│   ├── api/index.ts                # Axios 配置，代理到 localhost:8084
│   ├── stores/                     # Pinia 状态管理
│   ├── typings/                    # TypeScript 类型
│   ├── mock/                       # Mock 数据
│   └── router/                     # Vue Router
├── package.json                    # Vue 3 + Vite + Element Plus + TypeScript
└── vite.config.ts                  # 代理 /api → localhost:8084
```

### lowflow-design-converter 关键路径
```
lowflow-design-converter/
├── pom.xml                         # Spring Boot 2.3.12 + Activiti 7.1.0.M6
└── src/main/java/com/lowflow/
    ├── LowflowApplication.java     # 启动类（不需要，只取 pojo 包）
    ├── controller/
    │   └── ProcessModelController.java  # 唯一接口：POST /model/download
    └── pojo/                       # ★ 核心类，需要复制到若依
        ├── ProcessModel.java       # 根对象，包含 toBpmnModel() 转换方法
        ├── node/                   # 各种节点类型
        │   ├── Node.java           # 抽象基类，convert() 递归转换
        │   ├── StartNode.java      # → StartEvent
        │   ├── EndNode.java        # → EndEvent
        │   ├── ApprovalNode.java   # → UserTask（含多实例）
        │   ├── ExclusiveNode.java  # → ExclusiveGateway
        │   ├── ConditionNode.java  # → SequenceFlow（带条件）
        │   ├── TimerNode.java      # → IntermediateCatchEvent
        │   ├── NotifyNode.java     # → ServiceTask（通知）
        │   ├── CcNode.java         # → ServiceTask（抄送）
        │   ├── ServiceNode.java    # → ServiceTask
        │   ├── BranchNode.java     # 分支基类
        │   └── AssigneeNode.java   # 审批人基类
        ├── condition/
        │   ├── Condition.java      # 条件组
        │   └── FilterRules.java    # 过滤规则
        └── enums/                  # 各种枚举
            ├── AssigneeTypeEnum.java     # 审批人类型
            ├── ApprovalMultiEnum.java    # 多人审批模式
            ├── ApprovalNobodyEnum.java   # 空审批处理
            ├── NotifyTypeEnum.java       # 通知类型
            └── TimerWaitType.java        # 计时类型
```

---

## 三、技术栈对比与冲突

### 前端（iframe 方案规避了冲突）

| | 若依前端 | lowflow-design |
|--|----------|----------------|
| Vue | 2.6.10 | 3.x |
| UI | Element UI 2.13.2 | Element Plus |
| 构建 | Vue CLI 4 | Vite |
| 状态管理 | Vuex 3 | Pinia |
| 语言 | JavaScript | TypeScript |

→ iframe 嵌入，两套前端互不干扰。

### 后端（需要处理版本升级）

| 依赖 | 若依当前 | converter 需要 | 决策 |
|------|----------|---------------|------|
| Activiti | 7.1.0.M4 | 7.1.0.M6 | **升级到 M6** |
| Spring Boot | 2.2.6 | 2.3.12 | 保持 2.2.6，converter 代码不依赖高版本特性 |
| activiti-bpmn-model | 无 | 有 | **新增依赖** |
| activiti-bpmn-converter | 无 | 有 | **新增依赖** |
| activiti-bpmn-layout | 无 | 有 | **新增依赖** |

---

## 四、详细实施步骤

### 第一阶段：后端改造

#### 步骤 1：Activiti 升级 M4 → M6
- 文件：`ruoyi-vue-activiti-.../ruoyi-activiti/pom.xml`
- 改 `<activiti.version>7.1.0.M4</activiti.version>` → `7.1.0.M6`
- 编译运行，检查现有请假流程是否正常（重点关注 Activiti API 是否有 breaking change）

#### 步骤 2：新增 BPMN 转换依赖
- 文件：`ruoyi-vue-activiti-.../ruoyi-activiti/pom.xml`
- 在 `<dependencyManagement>` 或直接在模块中添加：
```xml
<dependency>
    <groupId>org.activiti</groupId>
    <artifactId>activiti-bpmn-model</artifactId>
    <version>7.1.0.M6</version>
</dependency>
<dependency>
    <groupId>org.activiti</groupId>
    <artifactId>activiti-bpmn-converter</artifactId>
    <version>7.1.0.M6</version>
</dependency>
<dependency>
    <groupId>org.activiti</groupId>
    <artifactId>activiti-bpmn-layout</artifactId>
    <version>7.1.0.M6</version>
</dependency>
```

#### 步骤 3：集成 converter 的 pojo 类
- 将 `lowflow-design-converter/src/main/java/com/lowflow/pojo/` 整个包
- 复制到 `ruoyi-vue-activiti-.../ruoyi-activiti/src/main/java/com/lowflow/pojo/`
- 包名保持 `com.lowflow.pojo` 不变
- 排除 `LowflowApplication.java` 和 `controller/ProcessModelController.java`（不需要）

#### 步骤 4：新增流程设计器后端 API
在 `ruoyi-activiti` 模块中新建 Controller，提供以下接口：

```
POST /activiti/design/save        # 保存流程定义 JSON 到数据库
GET  /activiti/design/load/{id}   # 加载流程定义 JSON
POST /activiti/design/deploy      # JSON → BPMN XML → 部署到 Activiti 引擎
GET  /activiti/design/list        # 流程定义列表（含设计器版本）
DELETE /activiti/design/{id}      # 删除流程定义
```

核心转换逻辑：
```java
// 接收前端 JSON
ProcessModel processModel = objectMapper.readValue(jsonString, ProcessModel.class);
// 转为 BpmnModel
BpmnModel bpmnModel = processModel.toBpmnModel();
// 生成 XML
byte[] xmlBytes = new BpmnXMLConverter().convertToXML(bpmnModel);
// 部署到 Activiti
repositoryService.createDeployment()
    .addString(processModel.getName() + ".bpmn20.xml", new String(xmlBytes))
    .deploy();
```

#### 步骤 5：新增数据库表
用于存储流程设计器的 JSON 定义：
```sql
CREATE TABLE act_flow_design (
    id          BIGINT PRIMARY KEY AUTO_INCREMENT,
    code        VARCHAR(64)  NOT NULL COMMENT '流程编码',
    name        VARCHAR(128) NOT NULL COMMENT '流程名称',
    icon        VARCHAR(255) COMMENT '图标配置JSON',
    process_json TEXT         NOT NULL COMMENT '流程设计器JSON',
    enable      TINYINT(1)   DEFAULT 1 COMMENT '是否启用',
    version     INT          DEFAULT 1 COMMENT '版本号',
    sort        INT          DEFAULT 0 COMMENT '排序',
    group_id    VARCHAR(64)  COMMENT '分组ID',
    remark      VARCHAR(500) COMMENT '备注',
    create_by   VARCHAR(64)  COMMENT '创建者',
    create_time DATETIME     COMMENT '创建时间',
    update_by   VARCHAR(64)  COMMENT '更新者',
    update_time DATETIME     COMMENT '更新时间',
    del_flag    TINYINT(1)   DEFAULT 0 COMMENT '删除标志'
) ENGINE=InnoDB COMMENT='流程设计器定义表';
```

---

### 第二阶段：前端部署

#### 步骤 6：改造 lowflow-design 构建为独立组件
- 修改 `lowflow-design/` 的入口，去掉登录页和多余路由
- 新建一个 `embed.html` 作为 iframe 入口页面，只渲染设计器组件
- 添加 postMessage 通信层：
  - 监听 `message` 事件接收父页面指令（加载流程、保存、部署）
  - 设计器 JSON 变化时通过 `parent.postMessage()` 通知父页面
- 修改 `vite.config.ts` 的 proxy 指向若依后端（`/dev-api` 或 `/prod-api`）

#### 步骤 7：编译并部署到若依静态资源
- `npm run build` 编译 lowflow-design
- 将产物放到 `ruoyi-ui-main-.../public/lowflow/` 目录
- 类似现有的 `ruoyi-bpmnjs/` 放在 `public/bpmnjs/` 的方式

#### 步骤 8：若依新增菜单页
- 在若依数据库 `sys_menu` 表插入新菜单项「流程设计」
- 对应的 Vue 页面 `src/views/flow/design.vue`：
  - 全屏 iframe 加载 `/lowflow/embed.html`
  - 通过 postMessage 传递 token、用户信息
  - 监听 iframe 的保存/部署消息，调用若依 API

---

### 第三阶段：清理与测试

#### 步骤 9：删除 bpmn-js
- 删除 `ruoyi-ui-main-.../ruoyi-bpmnjs/` 目录
- 删除 `package.json` 中 bpmn 相关依赖
- 清理引用 bpmnjs 的页面代码

#### 步骤 10：全流程测试
- 打开流程设计器，创建新流程
- 添加审批节点、条件分支、抄送节点
- 保存 → 部署到 Activiti
- 发起流程实例 → 审批 → 完成

---

## 五、关键代码片段

### lowflow-design 组件接口（供 iframe 通信参考）

设计器主组件接收的 props：
```typescript
interface Props {
  process: FlowNode    // 流程数据（JSON 树形结构）
  fields: Field[]      // 表单字段定义
  readOnly?: boolean   // 只读模式（默认 false）
  defaultZoom?: number // 初始缩放（默认 100）
  bgColor?: string     // 背景色
}
```

设计器暴露的方法：
```typescript
defineExpose({
  validate()  // 验证流程配置是否合法
})
```

流程 JSON 的基本结构（递归节点树）：
```typescript
interface FlowNode {
  id: string
  pid?: string
  name: string
  type: 'start' | 'approval' | 'cc' | 'exclusive' | 'condition' | 'timer' | 'notify' | 'service' | 'end'
  next?: FlowNode  // 下一个节点
}
```

### 若依现有的 iframe bpmn-js 加载模式（参考）

```javascript
// 在 views/workflow/leave/index.vue 中
checkTheSchedule(row) {
  getDefinitionsByInstanceId(row.instanceId).then(response => {
    this.modelerUrl = '/bpmnjs/index.html?type=lookBpmn&instanceId=' +
                     row.instanceId +
                     '&deploymentFileUUID=' + data.deploymentID +
                     '&deploymentName=' + encodeURI(data.resourceName);
    this.modelVisible = true
  })
}
```

### 若依菜单添加方式

若依的菜单是从后端数据库 `sys_menu` 表动态加载的，不在前端写路由。添加菜单需要：
1. 在 `sys_menu` 表插入菜单记录
2. 配置 `component` 字段指向 `views/` 下的 Vue 文件路径
3. 配置 `perms` 字段设置权限标识（如 `flow:design:list`）

---

## 六、风险与注意事项

1. **Activiti M4→M6 升级**：同版本线的里程碑升级，破坏性变更不大，但仍需测试现有请假流程
2. **Spring Boot 2.2.6 vs 2.3.12**：converter 代码实际只用到了 BPMN model/converter/layout 的纯 POJO 操作，不依赖 Spring Boot 高版本特性，保持 2.2.6 应该没问题
3. **postMessage 通信**：需要处理好跨域（虽然同源应该没问题）和 token 传递
4. **lowflow-design 的 UserSelector/RoleSelector**：这两个组件需要对接若依的用户/角色 API，不能直接用 mock 数据
5. **流程查看**：流程实例的执行路径高亮查看，可能还需要保留一个轻量的 BPMN 渲染器（只读），或者用 lowflow-design 的只读模式

---

## 七、lowflow-design 设计器支持的节点类型

| 节点类型 | 说明 | BPMN 映射 |
|----------|------|-----------|
| start | 发起人节点 | StartEvent |
| approval | 审批人节点（支持多人/角色/部门/上级等） | UserTask + MultiInstance |
| cc | 抄送人节点 | ServiceTask |
| exclusive | 独占网关（条件分支） | ExclusiveGateway |
| condition | 条件节点（分支上的条件） | SequenceFlow + Condition |
| timer | 计时等待 | IntermediateCatchEvent (Timer) |
| notify | 消息通知（站内信/邮件/微信/钉钉/飞书） | ServiceTask |
| service | 服务节点（自定义逻辑） | ServiceTask |
| end | 结束节点 | EndEvent |
