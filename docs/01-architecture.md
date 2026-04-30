# 架构设计文档

> 版本：1.0 | 更新日期：2026-04-30

## 1. 系统架构总览

吕梁野山坡OA系统采用**单体应用+模块化**架构，基于若依(RuoYi-Vue)框架二次开发，集成Activiti工作流引擎和LowFlow低代码流程设计器。

```
┌──────────────────────────────────────────────────────────────┐
│                         用户浏览器                            │
│  ┌─────────────────────────────────────────────────────────┐ │
│  │              ruoyi-ui (Vue 2 + Element UI)              │ │
│  │  ┌─────────┐ ┌──────────┐ ┌──────────────┐ ┌────────┐ │ │
│  │  │ 系统管理 │ │ 流程设计  │ │  任务审批     │ │ 流程定义│ │ │
│  │  └─────────┘ └────┬─────┘ └──────────────┘ └────────┘ │ │
│  │                    │ iframe + postMessage               │ │
│  │            ┌───────┴────────┐                          │ │
│  │            │ lowflow-design │                          │ │
│  │            │ (Vue 3 + EP)   │                          │ │
│  │            └────────────────┘                          │ │
│  └──────────────────────────┬──────────────────────────────┘ │
│                             │ REST API (JWT Token)           │
│  ┌──────────────────────────┴──────────────────────────────┐ │
│  │              ruoyi-backend (Spring Boot 2.2.6)          │ │
│  │  ┌──────────┐ ┌───────────┐ ┌──────────┐ ┌──────────┐ │ │
│  │  │ ruoyi-   │ │ ruoyi-    │ │ ruoyi-   │ │ ruoyi-   │ │ │
│  │  │ admin    │ │ activiti  │ │ workflow │ │ system   │ │ │
│  │  │ (启动+   │ │ (流程引擎)│ │ (业务流) │ │ (系统管理)│ │ │
│  │  │  Controller)│         │ │          │ │          │ │ │
│  │  └──────────┘ └───────────┘ └──────────┘ └──────────┘ │ │
│  │  ┌──────────┐ ┌───────────┐ ┌──────────┐ ┌──────────┐ │ │
│  │  │ ruoyi-   │ │ ruoyi-    │ │ ruoyi-   │ │ ruoyi-   │ │ │
│  │  │ framework│ │ generator │ │ quartz   │ │ common   │ │ │
│  │  │ (安全框架)│ │ (代码生成)│ │ (定时任务)│ │ (公共工具)│ │ │
│  │  └──────────┘ └───────────┘ └──────────┘ └──────────┘ │ │
│  └──────────────────────────┬──────────────────────────────┘ │
│                             │                                 │
│  ┌──────────────┐  ┌───────┴────────┐  ┌──────────────────┐ │
│  │    MySQL     │  │     Redis      │  │    Activiti      │ │
│  │ (业务数据+   │  │  (Token缓存+   │  │   (流程引擎，     │ │
│  │  流程设计)   │  │   字典缓存)    │  │   内嵌模式)      │ │
│  └──────────────┘  └────────────────┘  └──────────────────┘ │
```

## 2. 分层架构

### 2.1 后端分层

```
Controller层 (ruoyi-admin)
    ↓ 接收请求、参数校验、权限控制
Service层 (ruoyi-activiti / ruoyi-workflow)
    ↓ 业务逻辑、流程转换、任务处理
Mapper层 (MyBatis XML)
    ↓ SQL执行、数据持久化
数据库层 (MySQL)
```

### 2.2 前端分层

```
视图层 (views/)
    ↓ 页面组件、用户交互
组件层 (components/)
    ↓ 可复用UI组件
API层 (api/)
    ↓ HTTP请求封装
工具层 (utils/)
    ↓ 通用工具函数
状态层 (store/)
    ↓ Vuex全局状态管理
```

## 3. Vue 2/3 混合架构

### 3.1 为什么混合

- 若依框架基于Vue 2.6，生态成熟但版本较旧
- lowflow-design流程设计器基于Vue 3.4 + TypeScript，功能先进
- 两个Vue版本不兼容，无法组件级集成

### 3.2 集成方案

采用**iframe嵌入**策略：

| 维度 | 实现 |
|------|------|
| 宿主页面 | `ruoyi-ui` Vue 2主框架 |
| 嵌入内容 | `lowflow-design` Vue 3独立应用 |
| 加载方式 | `<iframe src="/lowflow/index.html#/embed">` |
| 通信协议 | `window.postMessage()` 双向通信 |
| 认证共享 | Cookie中的 `Admin-Token` 自动携带 |

### 3.3 优缺点分析

| 优点 | 缺点 |
|------|------|
| Vue 2/3完全隔离，无版本冲突 | iframe加载有延迟（约500ms-1s） |
| 设计器可独立开发、独立构建 | postMessage通信有序列化开销 |
| 设计器升级不影响主框架 | 无法共享Vue组件和状态 |
| 认证通过Cookie天然共享 | 跨域调试复杂 |

## 4. 后端模块职责

| Maven模块 | 职责 | 关键依赖 |
|-----------|------|---------|
| ruoyi-admin | 启动入口、所有REST Controller | 所有业务模块 |
| ruoyi-framework | Spring Security配置、JWT Token、权限校验 | ruoyi-system |
| ruoyi-system | 用户/角色/菜单/部门管理 | ruoyi-common |
| ruoyi-activiti | Activiti引擎集成、流程设计CRUD、JSON→BPMN转换、任务管理 | Activiti 7.1.0.M6 |
| ruoyi-workflow | 业务工作流（请假示例） | ruoyi-activiti |
| ruoyi-common | 通用工具、常量、异常定义 | 无 |
| ruoyi-generator | 代码生成器 | ruoyi-system |
| ruoyi-quartz | 定时任务管理 | Quartz |

## 5. 数据库设计

### 5.1 核心表

| 表名 | 用途 | 关键字段 |
|------|------|---------|
| act_flow_design | 流程设计存储 | processJson, formJson, code, name |
| act_workflow_formdata | 动态表单数据 | business_key, control_id, control_value |
| workflow_leave | 请假业务表 | instance_id, type, start_time, end_time |

### 5.2 Activiti引擎表（自动创建）

| 表前缀 | 用途 |
|--------|------|
| ACT_RE_* | 流程定义和部署信息 |
| ACT_RU_* | 运行时数据（流程实例、任务、变量） |
| ACT_HI_* | 历史数据（已完成的流程和任务） |
| ACT_GE_* | 通用数据（字节资源等） |
| ACT_ID_* | 用户身份信息（未使用，使用若依自带的） |

## 6. 安全架构

### 6.1 认证机制

```
用户登录 → Spring Security验证
    → JWT Token生成（含用户ID、过期时间）
    → Token存入Redis（支持踢出和续期）
    → 前端存入Cookie（Admin-Token）
    → 每次请求通过Header携带Token
    → TokenFilter验证Token有效性
```

### 6.2 权限控制

- **菜单权限**：基于RBAC，用户→角色→菜单/权限
- **数据权限**：通过 `@DataScope` 注解实现行级数据隔离
- **接口权限**：`@PreAuthorize("@ss.hasPermi('xxx:xxx:xxx')")`（注：FlowDesign Controller目前缺失）

## 7. 设计器通信协议

### 7.1 postMessage消息格式

```javascript
// 统一消息格式
{
  type: '消息类型',
  data: { /* 业务数据 */ }
}
```

### 7.2 消息类型

| 方向 | type | data | 触发场景 |
|------|------|------|---------|
| 父→设计器 | `loadProcess` | `{ process, fields }` | 编辑模式加载已有设计 |
| 父→设计器 | `setReadOnly` | `boolean` | 设置只读模式 |
| 设计器→父 | `ready` | — | iframe加载完成 |
| 设计器→父 | `processData` | `processJson` | 返回当前设计数据 |
| 设计器→父 | `save` | `{ process, fields }` | 用户点击保存 |
| 设计器→父 | `deploy` | `{ process, fields }` | 用户点击部署 |

## 8. 架构决策记录

| 决策 | 选择 | 原因 | 替代方案 |
|------|------|------|---------|
| Vue2/3集成方式 | iframe嵌入 | 版本不兼容，iframe是最简方案 | Web Components、微前端(qiankun) |
| 流程数据存储 | JSON longtext | 灵活、前端直接序列化/反序列化 | 关系型表结构 |
| BPMN转换位置 | 后端Java | Activiti Java API成熟 | 前端JavaScript转换 |
| 认证方式 | JWT + Redis | 无状态+可控过期 | Session + Cookie |
| 流程引擎 | Activiti 7 | 开源、Java生态成熟、社区活跃 | Flowable、Camunda |
