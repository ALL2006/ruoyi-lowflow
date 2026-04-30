# 流程设计模块 — 部署Bug修复接续提示词

## 你的任务

修复 ruoyi-lowflow 项目中「流程设计 → 新增流程 → 保存 → 发布/部署」链路上剩余的3个bug。前一个AI已完成了大量修复工作，现在只剩最后3个问题。

## 项目基本信息

- **项目名称**: 吕梁野山坡OA系统
- **仓库**: https://gitee.com/haobinjun/ruoyi-lowflow
- **本地路径**: `E:\newProject\ruoyi-lowflow\`
- **开发者**: 大二学生，Java企业级开发方向

## 技术栈

| 组件 | 技术 | 版本 | 目录 |
|------|------|------|------|
| 后端 | Spring Boot + Activiti + MyBatis | 2.2.6 + 7.1.0.M6 | `ruoyi-backend/` |
| 前端主框架 | Vue + Element UI | 2.6.10 + 2.13.2 | `ruoyi-ui/` |
| 流程设计器 | Vue 3 + Element Plus + Vite | 3.4.21 + 2.7.2 | `lowflow-design/`（iframe嵌入） |
| JSON→BPMN转换器 | Java（在ruoyi-activiti模块内） | - | `com.lowflow.pojo.*` |
| 数据库 | MySQL + Redis | - | `sql/` |

## 启动方式

```bash
# 1. 启动Redis（必须先启动）
D:/Redis-x64-3.0.504/redis-server.exe D:/Redis-x64-3.0.504/redis.windows.conf

# 2. 启动后端（端口8080）
cd E:\newProject\ruoyi-lowflow\ruoyi-backend
"C:/Program Files/Java/jdk-17/bin/java.exe" -jar ruoyi-admin/target/ruoyi-admin.jar --spring.devtools.restart.enabled=false

# 3. 启动前端（端口80）
cd E:\newProject\ruoyi-lowflow\ruoyi-ui
npm run dev

# 访问 http://localhost 账号 admin/admin123
```

## 架构说明（关键！）

流程设计的部署涉及三层：

```
ruoyi-ui (Vue2)
  └─ model-create.vue (四Tab页：基础设置/表单设计/流程设计/高级设置)
       └─ FlowDesignTab.vue (iframe容器)
            └─ lowflow-design iframe (Vue3, 独立Vite构建产物，在 public/lowflow/)
                 └─ embed/index.vue (流程设计器入口，通过postMessage与父页面通信)

ruoyi-backend (Spring Boot)
  └─ FlowDesignController.java
       └─ ActFlowDesignServiceImpl.deployFlowDesign()
            └─ ProcessModel.toBpmnModel() → Node.convert() 递归 → BpmnXMLConverter → BPMN XML
```

**通信机制**：iframe通过 `window.parent.postMessage` 与父页面通信，消息格式 `{ type, data }`。
**部署流程**：前端 save processJson 到后端 → 调 deploy 接口 → 后端读 processJson → 反序列化为 ProcessModel → 转BpmnModel → 转XML → 部署到Activiti引擎。

---

## 前一个AI已完成的修复（不需要再动）

1. ✅ **后端 save 返回ID** — `FlowDesignController.java` insert成功后返回 `actFlowDesign.getId()`
2. ✅ **后端 deploy 空值校验** — Controller层增加 processJson 非空判断
3. ✅ **前端发布校验** — `model-create.vue` handlePublish 检查 processJson 非空
4. ✅ **sockjs-node超时** — `vue.config.js` 添加 `public: 'localhost:80'`
5. ✅ **lowflow-design API适配** — `user.ts`/`role.ts` 适配若依 `/system/user/list`，axios拦截器加Cookie Token
6. ✅ **postMessage序列化** — `embed/index.vue` 用 `JSON.parse(JSON.stringify())` 解决Vue Proxy无法克隆
7. ✅ **lowflow-design重新构建** — 已 `npm run build-only` 并复制到 `ruoyi-ui/public/lowflow/`

---

## 你需要修复的3个Bug

### Bug 1：iframe部署按钮没有回传processJson（必修）

**现象**：在③流程设计Tab里设计好流程后，点iframe内的"部署"按钮报错"请先保存后再发布"或"No content to map"

**根因**：`FlowDesignTab.vue` 第52-53行：
```js
} else if (type === 'deploy') {
  this.$emit('deploy')  // ← 只emit了deploy事件，没有先把processJson传回去！
}
```
对比 save 事件（第49-51行）是正确传了 processJson 的：
```js
if (type === 'save') {
  const processJson = JSON.stringify({ process: data.process, fields: data.fields })
  this.$emit('save', processJson)  // ✅ 有传数据
}
```

**修法**：deploy 时先构造 processJson 并 emit save，再 emit deploy。或者让 model-create.vue 的 handlePublish 在发布前先保存。

### Bug 2：发布前未保存processJson到后端（必修）

**现象**：即使修了Bug1，用户点"发布"时 processJson 只存在于前端 modelData 中，没有保存到数据库。后端 deploy 接口是从数据库读 processJson 的，所以读到的还是空的。

**根因**：`model-create.vue` 的 `handlePublish` 直接调 `deployDesign(this.modelData.id)`，没有先调 `saveDesign` 把最新的 processJson 持久化。

**修法**：`handlePublish` 方法中，在调 deployDesign 之前，先调用 saveDesign 保存完整数据（包含 processJson），等保存成功后再调 deployDesign。

### Bug 3：BPMN XML转换失败（核心bug，需要调试）

**现象**：processJson 非空时部署报 `Error writing BPMN XML`

**根因分析**：后端转换链路 `ProcessModel.toBpmnModel()` → `Node.convert()` 递归 → `BpmnAutoLayout` → `BpmnXMLConverter`，某个环节出错。具体原因需要：
1. 先修好 Bug1+2，让 processJson 能正确保存到数据库
2. 在数据库或后端日志中拿到实际保存的 processJson 内容
3. 在 `ActFlowDesignServiceImpl.deployFlowDesign()` 中加详细日志，定位是 `toBpmnModel()` 还是 `BpmnAutoLayout` 还是 `convertToXML` 报的错

**后端关键文件**：
- 转换入口：`ruoyi-backend/ruoyi-activiti/src/main/java/com/ruoyi/activiti/service/impl/ActFlowDesignServiceImpl.java` 第74-93行
- ProcessModel：`ruoyi-backend/ruoyi-activiti/src/main/java/com/lowflow/pojo/ProcessModel.java`
- Node基类和子类：`ruoyi-backend/ruoyi-activiti/src/main/java/com/lowflow/pojo/node/`
  - `Node.java`（基类，convert() 抽象方法，buildSequence() 构建连线）
  - `StartNode.java`、`EndNode.java`、`ApprovalNode.java`、`ConditionNode.java`、`ExclusiveNode.java`、`TimerNode.java`、`ServiceNode.java`、`NotifyNode.java`、`CcNode.java`
  - `BranchNode.java`（分支基类）、`AssigneeNode.java`（审批人基类）

**前端关键文件**：
- 列表页：`ruoyi-ui/src/views/flow/design.vue`
- 新建/编辑页：`ruoyi-ui/src/views/flow/model-create.vue`
- iframe容器：`ruoyi-ui/src/views/flow/components/FlowDesignTab.vue`
- lowflow iframe入口：`lowflow-design/src/views/embed/index.vue`

## 调试建议

1. **先修Bug1+2**（纯前端修改，不需要重编译后端）
2. 修好后，在浏览器中实际设计一个简单流程（发起人→审批人→流程结束），点保存，检查数据库 `act_flow_design` 表中 `process_json` 字段是否有值
3. 再点发布，看后端日志报错的具体位置
4. 如果是 Node.convert() 递归问题，检查前端 lowflow-design 生成的 JSON 结构是否与后端 Node 类字段名匹配（尤其是 type 字段值，如 "start"/"end"/"approver"/"condition"/"exclusive" 等）
5. 如果 BPMN 转换本身有问题（比如 BpmnAutoLayout 对某些流程结构不支持），可能需要在 ProcessModel.toBpmnModel() 中加 try-catch 和降级逻辑

## 注意事项

- lowflow-design 是独立 Vite 项目，修改其源码后需要 `cd lowflow-design && npm run build-only`，然后把 `dist/` 内容复制到 `ruoyi-ui/public/lowflow/`
- 后端改了 Java 代码需要 `cd ruoyi-backend && mvn package -pl ruoyi-admin -am -DskipTests`，然后杀掉旧Java进程重启
- 前端改了 vue.config.js 需要重启 `npm run dev`
- Redis 必须先启动（`D:/Redis-x64-3.0.504/redis-server.exe`），否则后端启动失败
- 改完代码必须立即测试，不要攒着
