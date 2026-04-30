# 前端代码导航 — ruoyi-ui

> 本文档由代码扫描生成，供AI快速定位前端代码。修改前端代码后请同步更新本文档。

## 技术栈

- **Vue**: 2.6.10 | **Element UI**: 2.13.2 | **Vue Router**: 3.0.2 | **Vuex**: 3.1.0
- **Axios**: 0.18.1 | **构建工具**: Vue CLI (Webpack)
- **开发端口**: 80 | **API代理**: `/dev-api` → `http://localhost:8080`

## 目录结构

```
ruoyi-ui/src/
├── api/                  # API接口定义
├── assets/               # 静态资源
├── components/           # 公共组件
├── directive/            # 自定义指令（权限等）
├── layout/               # 布局组件
├── router/               # 路由配置
├── store/                # Vuex状态管理
├── utils/                # 工具函数
├── views/                # 页面视图
├── App.vue               # 根组件
├── main.js               # 入口文件
└── permission.js         # 路由守卫（权限控制）
```

## API层 — src/api/

### ⭐ 工作流API

#### activiti/flowDesign.js — 流程设计（最关键）
```javascript
listDesign(query)        // GET  /activiti/design/list
getDesign(id)            // GET  /activiti/design/load/{id}
saveDesign(data)         // POST /activiti/design/save
deployDesign(id)         // POST /activiti/design/deploy
delDesign(id)            // DELETE /activiti/design/{id}
```

#### activiti/task.js — 任务管理
```javascript
listTask(query)          // GET  /task/list
formDataShow(taskID)     // GET  /task/formDataShow/{taskID}
formDataSave(taskID, data) // POST /task/formDataSave/{taskID}
```

#### activiti/definition.js — 流程定义
```javascript
listDefinition(query)    // GET  /processDefinition/list
getDefinitionsByInstanceId(instanceId) // GET
suspendOrActiveApply(data) // POST
delDefinition(id)        // DELETE
```

#### activiti/historyFormdata.js — 表单历史
```javascript
historyFromData(instanceId) // GET /historyFromData/ByInstanceId/{instanceId}
```

#### workflow/leave.js — 请假工作流
```javascript
listLeave(query)         // GET  /workflow/leave/list
listLeaveAll(query)      // GET  /workflow/leave/listAll
getLeave(id)             // GET  /workflow/leave/{id}
addLeave(data)           // POST /workflow/leave
updateLeave(data)        // PUT  /workflow/leave
delLeave(id)             // DELETE /workflow/leave/{id}
exportLeave(query)       // GET  /workflow/leave/export
```

### 系统API

| 文件 | 路径前缀 | 说明 |
|------|---------|------|
| login.js | `/login`, `/getInfo`, `/logout`, `/captchaImage` | 登录认证 |
| system/user.js | `/system/user` | 用户管理 |
| system/role.js | `/system/role` | 角色管理 |
| system/menu.js | `/system/menu` | 菜单管理 |
| system/dept.js | `/system/dept` | 部门管理 |
| system/dict/data.js | `/system/dict/data` | 字典数据 |
| system/dict/type.js | `/system/dict/type` | 字典类型 |
| system/config.js | `/system/config` | 系统配置 |
| system/post.js | `/system/post` | 岗位管理 |
| system/notice.js | `/system/notice` | 通知公告 |

## 视图层 — src/views/

### ⭐ 工作流视图（核心）

| 视图文件 | 说明 |
|---------|------|
| `flow/design.vue` | ⭐ 流程设计列表页（新增/编辑跳转到model-create） |
| `flow/model-create.vue` | ⭐ 新建模型四Tab容器页面（基础设置+表单设计+流程设计+高级设置） |
| `flow/components/BasicSettings.vue` | Tab① 基础设置表单 |
| `flow/components/FormDesigner.vue` | Tab② 三栏拖拽表单设计器（基于vuedraggable） |
| `flow/components/DraggableItem.vue` | Tab② 画布拖拽组件渲染器（JSX） |
| `flow/components/FlowDesignTab.vue` | Tab③ iframe封装（postMessage通信） |
| `flow/components/AdvancedSettings.vue` | Tab④ 高级设置 |
| `flow/components/IconColorPicker.vue` | 图标+颜色选择器组件 |
| `flow/components/UserSelector.vue` | 用户多选组件（头像+姓名+删除） |
| `activiti/task/index.vue` | 任务列表，显示待办/已办任务 |
| `activiti/definition/index.vue` | 流程定义管理，部署/挂起/删除 |
| `workflow/leave/index.vue` | 请假申请列表 |
| `workflow/leave/leaveAll.vue` | 所有请假记录 |
| `workflow/leave/leaveHistoryForm.vue` | 请假历史表单 |

### flow/design.vue — 流程设计列表页

列表页面，展示所有流程设计记录。核心交互：

- `handleAdd()` → 路由跳转到 `/flow/model-create`（新建模式）
- `handleEdit(row)` → 路由跳转到 `/flow/model-create?id={row.id}`（编辑模式）
- `handleDeploy(row)` — 部署设计到Activiti引擎
- `handleDelete(row)` — 删除设计

### flow/model-create.vue — 新建模型四Tab主容器

**数据管理**: 拥有 `modelData` 对象（包含所有字段），通过 props 传递给各 Tab 组件。

**核心方法**:
- `loadModel(id)` — 编辑模式下从后端加载模型数据
- `handleSave()` — 收集所有Tab数据（含表单设计器的formJson），调用 saveDesign API
- `handlePublish()` — 先保存再调用 deployDesign API
- `goNext()` — 切换到下一个Tab

**Tab组件数据流**:
- BasicSettings: 接收 modelData prop，emit update/save/next 事件
- FormDesigner: 接收 formJson prop，提供 getFormData() 方法
- FlowDesignTab: 接收 designId prop，emit save/deploy 事件
- AdvancedSettings: 接收 modelData prop，emit update 事件

### flow/components/FormDesigner.vue — 表单设计器

**架构**: 三栏布局，基于 vuedraggable 实现拖拽
- 左栏: 组件库（16基础字段 + 14高级字段，两列grid布局）
- 中栏: 画布区（el-form + vuedraggable drawingList）
- 右栏: 属性面板（组件属性/表单属性两个Tab）

**组件定义**: `basicFieldTemplates` 和 `advancedFieldTemplates` 数组（在组件data中定义）

**自定义标签渲染** (在 DraggableItem.vue 的 customTagRenderers 中):
- `flow-user-select` → el-select（用户选择）
- `flow-org-select` → el-select（组织选择）
- `flow-role-select` → el-select（角色选择）
- `flow-detail-table` → 占位div
- `flow-formula/flow-serial-number` → el-input(readonly)
- `flow-signature/flow-iframe/flow-related-*` → 占位div
- 标准Element UI标签使用 `@/utils/generator/render.js` 渲染（vModel始终绑定value，internalKeys过滤内部属性）

**数据格式**: formJson = `{ drawingList: [], formConf: {} }`

**postMessage协议**（FlowDesignTab与lowflow-design通信）:
- 父→iframe: `{ type: 'loadProcess', data: { process, fields } }`
- iframe→父: `{ type: 'save', data: { process, fields } }`
- iframe→父: `{ type: 'deploy' }`

### 系统管理视图

| 视图 | 说明 |
|------|------|
| `system/user/` | 用户管理 |
| `system/role/` | 角色管理 |
| `system/menu/` | 菜单管理 |
| `system/dept/` | 部门管理 |
| `system/dict/` | 字典管理 |
| `system/config/` | 参数设置 |
| `system/notice/` | 通知公告 |
| `system/post/` | 岗位管理 |
| `tool/gen/` | 代码生成 |
| `tool/build/` | 表单构建 |
| `tool/swagger/` | 系统API |

## 公共组件 — src/components/

| 组件 | 说明 |
|------|------|
| `Pagination/` | 分页组件（表格分页） |
| `RightToolbar/` | 右侧工具栏（刷新/显隐列） |
| `RightPanel/` | 右侧面板 |
| `Editor/` | 富文本编辑器（Quill） |
| `IconSelect/` | 图标选择器（系统菜单用） |
| `SvgIcon/` | SVG图标组件 |
| `Breadcrumb/` | 面包屑导航 |
| `HeaderSearch/` | 顶部搜索 |
| `Hamburger/` | 侧边栏折叠按钮 |
| `Screenfull/` | 全屏切换 |
| `ThemePicker/` | 主题选择 |

## 状态管理 — src/store/

| 模块 | 文件 | 说明 |
|------|------|------|
| user | `modules/user.js` | 用户信息、Token |
| app | `modules/app.js` | 侧边栏状态、设备类型 |
| permission | `modules/permission.js` | 动态路由权限 |
| settings | `modules/settings.js` | UI设置 |
| tagsView | `modules/tagsView.js` | 标签页视图 |
| getters | `getters.js` | 全局getters |

## 工具函数 — src/utils/

| 文件 | 说明 |
|------|------|
| `request.js` | ⭐ Axios封装（Token注入、错误拦截、401跳转） |
| `auth.js` | Token存取（Cookie操作） |
| `validate.js` | 表单验证规则 |
| `permission.js` | 权限判断工具 |
| `ruoyi.js` | 通用工具（解析时间、重置表单等） |
| `jsencrypt.js` | RSA加密 |
| `errorCode.js` | HTTP错误码映射 |
| `generator/` | 代码生成工具 |

## 路由 — src/router/index.js

- **静态路由**: login, 404, 401, dashboard
- **动态路由**: 从后端 `/getRouters` 获取，基于用户权限动态添加
- **路由守卫**: `src/permission.js` 处理白名单和Token校验

## 配置文件

| 文件 | 关键配置 |
|------|---------|
| `vue.config.js` | 代理: `/dev-api` → `http://localhost:8080` |
| `.env.development` | `VUE_APP_BASE_API = '/dev-api'` |
| `.env.production` | `VUE_APP_BASE_API = '/prod-api'` |

## 变更日志

| 日期 | 变更 |
|------|------|
| 2026-04-30 | 初始创建 |
| 2026-04-30 | 新增model-create.vue四Tab页面及7个组件(flow/components/下)，design.vue改为路由跳转模式，FormDesigner基于vuedraggable实现30种组件拖拽 |
