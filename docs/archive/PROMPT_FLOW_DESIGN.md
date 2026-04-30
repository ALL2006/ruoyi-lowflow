# 流程设计模块完善 — 接续开发提示词

## 你的任务

完善 ruoyi-lowflow 项目中「流程菜单 → 流程设计 → 新增流程」这一整条功能链路。当前四Tab页面（基础设置/表单设计/流程设计/高级设置）的骨架已搭建完成，但存在较多bug和体验问题，需要你逐一排查并修复，最终达到可用状态。

## 项目基本信息

- **项目名称**: 吕梁野山坡OA系统（吕梁野山坡沙棘汁公司的OA）
- **仓库**: https://gitee.com/haobinjun/ruoyi-lowflow
- **本地路径**: `E:\newProject\ruoyi-lowflow\`
- **开发者**: 大二学生，Java企业级开发方向，多线程并行工作者

## 技术栈

| 组件 | 技术 | 版本 | 目录 |
|------|------|------|------|
| 后端 | Spring Boot + Activiti + MyBatis | 2.2.6 + 7.1.0.M6 | `ruoyi-backend/` |
| 前端主框架 | Vue + Element UI | 2.6.10 + 2.13.2 | `ruoyi-ui/` |
| 流程设计器 | Vue 3 + Element Plus + Vite | 3.4.21 + 2.7.2 | `lowflow-design/`（iframe嵌入） |
| JSON→BPMN转换器 | Java Spring Boot | - | `lowflow-design-converter/` |
| 数据库 | MySQL + Redis | - | `sql/` |

## 启动方式

### 后端（端口8080）
```bash
cd E:\newProject\ruoyi-lowflow\ruoyi-backend
# 数据库: MySQL localhost:3306/ruoyi-vue-activiti7
# Redis: localhost:6379
# 启动: 运行 RuoYiApplication.main()
```

### 前端（端口80）
```bash
cd E:\newProject\ruoyi-lowflow\ruoyi-ui
npm run dev
# API代理: /dev-api → http://localhost:8080
```

**前后端当前都已启动在运行中，可以直接在浏览器 http://localhost 访问测试。**

## 当前功能状态

### 已完成的功能骨架

新增流程的四Tab页面结构已搭建完成：

```
flow/design.vue（列表页）
  └─ 点击"新增流程"按钮 → 全屏弹窗打开 model-create.vue
       ├─ ① 基础设置 Tab → BasicSettings.vue
       ├─ ② 表单设计 Tab → FormDesigner.vue + DraggableItem.vue
       ├─ ③ 流程设计 Tab → FlowDesignTab.vue（iframe嵌入lowflow-design）
       └─ ④ 高级设置 Tab → AdvancedSettings.vue
```

**辅助组件**: `IconColorPicker.vue`（图标颜色选择）、`UserSelector.vue`（用户多选）

### 已知问题清单（需要你修复）

#### 阻断级（功能不可用）

1. **表单设计器②Tab体验差**: 
   - 拖拽组件到画布后，右侧属性面板显示不全或没有响应
   - 组件库30种字段中有部分（明细表、计算公式、关联审批单、手写签名等高级字段）只是占位div，没有实际交互
   - 画布区的组件缺少选中态高亮和删除/复制操作的正确触发

2. **流程设计器③Tab iframe通信问题**:
   - FlowDesignTab.vue 通过 iframe 嵌入 lowflow-design
   - 编辑模式下加载已有流程设计时，postMessage 可能时序不对（iframe还没ready就发了消息）
   - 保存/发布的按钮行为需要与父容器联动

3. **保存功能后端未完全对齐**:
   - 前端发送的字段（iconColor、formJson、admins、withdrawEnabled等9个新字段）需要后端 FlowDesignController 和 ActFlowDesign 实体类支持
   - 数据库迁移脚本 `sql/act_flow_design_v2.sql` 需要确认已执行
   - 如果后端实体类缺少新字段，保存会丢数据

#### 体验级（功能可用但不完善）

4. **基础设置①Tab**: 
   - 图标选择器只有 Element UI 内置图标，种类少
   - 分组下拉依赖字典 `flow_group`，如果字典数据没导入就是空的
   - 流程管理员 UserSelector 需要调用后端用户列表接口

5. **高级设置④Tab**:
   - 自定义标题表达式的编辑器是个简单输入框，应该提供变量选择
   - 所有开关/输入的初始值加载和回显可能不对

6. **路由重复警告**: Console报 `Duplicate named routes: Design, Task`，原因是菜单SQL可能注册了两条同名路由

## 架构关键决策

### Vue 2/3 混合架构
- 前端主框架 Vue 2（若依），流程设计器 Vue 3（lowflow-design）
- 通过 **iframe + postMessage** 通信，不是组件级集成
- lowflow-design 构建产物放在 `ruoyi-ui/public/lowflow/`

### 弹窗模式（非路由）
- `design.vue` 列表页的"新增/编辑"按钮以**全屏 el-dialog** 打开 model-create.vue
- model-create.vue 通过 `props.editId` 接收编辑ID，通过 `$emit('back')` 返回列表
- 不要改成路由跳转方式

### 消息提示
- 使用 `this.$message.success/error/warning`（Element UI 原生）
- **不要用** `this.$modal.msgSuccess`（弹窗模式下拿不到RuoYi插件）

## 关键文件索引

| 用途 | 路径 |
|------|------|
| 流程设计列表页 | `ruoyi-ui/src/views/flow/design.vue` |
| 新建模型四Tab页面 | `ruoyi-ui/src/views/flow/model-create.vue` |
| Tab组件目录 | `ruoyi-ui/src/views/flow/components/` |
| API接口定义 | `ruoyi-ui/src/api/activiti/flowDesign.js` |
| 后端Controller | `ruoyi-backend/ruoyi-activiti/.../controller/FlowDesignController.java` |
| 后端实体类 | `ruoyi-backend/ruoyi-activiti/.../domain/ActFlowDesign.java` |
| Mapper XML | `ruoyi-backend/ruoyi-activiti/.../mapper/ActFlowDesignMapper.xml` |
| 数据库迁移SQL | `sql/act_flow_design_v2.sql` |
| 设计器源码 | `lowflow-design/src/` |
| 组件渲染器 | `ruoyi-ui/src/utils/generator/render.js` |

## 详细代码导航文档

项目根目录下有4份活文档，遇到具体代码问题时查阅：

| 文档 | 用途 |
|------|------|
| `CLAUDE.md` | 项目全貌、进度、架构 |
| `CODEMAP_BACKEND.md` | 后端Controller/Service/Mapper/数据库表定位 |
| `CODEMAP_FRONTEND.md` | 前端视图/API/组件/路由定位 |
| `CODEMAP_DESIGNER.md` | 设计器节点体系/嵌入模式/转换器逻辑/数据流转 |

**强制规则：修改代码后必须同步更新对应的CODEMAP文档和CLAUDE.md的变更日志。**

## 开发完成后

```bash
cd E:\newProject\ruoyi-lowflow
git add .
git commit -m "feat/fix: 你的修改描述"
git push origin master
```

## 你应该按这个顺序工作

1. **先读 CLAUDE.md** 了解项目全貌
2. **确认后端状态** — 检查 ActFlowDesign.java 实体是否有9个新字段、Mapper XML是否更新、迁移SQL是否已执行
3. **浏览器实际测试** — 登录 http://localhost（admin/admin123），走一遍新增流程的完整流程，记录所有报错
4. **按优先级修复** — 先修阻断级bug（保存失败、组件渲染报错），再修体验问题
5. **每次修完都浏览器验证** — 不要只改代码不测试
6. **更新文档** — 改了代码就更新 CLAUDE.md 和对应的 CODEMAP
7. **提交推送**
