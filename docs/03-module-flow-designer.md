# 流程设计器模块详解

> 版本：1.0 | 更新日期：2026-04-30

## 1. 模块概述

流程设计器是本系统的核心卖点，提供可视化拖拽式流程设计能力。基于开源项目 [lowflow-design](https://gitee.com/cai_xiao_feng/lowflow-design) 二次开发，通过iframe嵌入若依主框架。

## 2. 技术栈

| 技术 | 版本 | 用途 |
|------|------|------|
| Vue | 3.4.21 | 前端框架 |
| Element Plus | 2.7.2 | UI组件库 |
| TypeScript | 5.4.0 | 类型安全 |
| Vite | 5.x | 构建工具 |
| Pinia | — | 状态管理 |
| UnoCSS | — | 原子化CSS |
| SCSS | — | 样式预处理 |

## 3. 目录结构

```
lowflow-design/src/
├── main.ts                    # 入口：注册Vue3/Pinia/Router/ElementPlus
├── App.vue                    # 根组件（中文locale配置）
├── router/index.ts            # 路由：/ (首页), /embed (嵌入模式)
├── views/
│   ├── home/index.vue         # 首页（独立使用时）
│   ├── embed/index.vue        # ⭐ 嵌入模式入口（被iframe使用）
│   └── flowDesign/            # ⭐ 设计器核心
│       ├── index.vue          # 主容器（画布+缩放控制）
│       ├── nodes/             # 节点组件（9种）
│       │   ├── type.ts        #   节点类型定义（TypeScript接口）
│       │   ├── Node.vue       #   基础节点组件（通用UI）
│       │   ├── StartNode.vue  #   发起人节点
│       │   ├── EndNode.vue    #   结束节点
│       │   ├── ApprovalNode.vue # 审批人节点
│       │   ├── CcNode.vue     #   抄送人节点
│       │   ├── TimerNode.vue  #   计时等待节点
│       │   ├── NotifyNode.vue #   消息通知节点
│       │   ├── ServiceNode.vue # 服务节点
│       │   ├── ConditionNode.vue # 条件分支节点
│       │   ├── ExclusiveNode.vue # 互斥分支节点
│       │   └── TreeNode.vue   #   递归节点渲染器
│       └── panels/            # 节点属性面板
│           ├── index.vue      #   面板容器（Drawer + 动态渲染）
│           ├── StartPanel.vue #   发起人面板（表单权限）
│           ├── ApprovalPanel.vue # 审批人面板
│           ├── CcPanel.vue    #   抄送人面板
│           ├── TimerPanel.vue #   计时器面板
│           ├── NotifyPanel.vue #  通知面板
│           ├── ServicePanel.vue # 服务面板
│           ├── ConditionPanel.vue # 条件编辑面板
│           ├── AssigneePanel.vue # 审批人分配面板
│           ├── ExecutionListeners.vue # 执行监听器
│           └── TaskListeners.vue     # 任务监听器
├── components/
│   ├── UserSelector/          # 用户选择器（Picker+Tag+入口）
│   ├── RoleSelector/          # 角色选择器
│   ├── AdvancedFilter/        # 高级筛选（条件表达式构建）
│   ├── Render/                # 表单字段渲染器（.tsx）
│   └── SvgIcon/               # SVG图标组件
├── api/
│   ├── index.ts               # Axios封装、Cookie Token读取
│   └── modules/
│       ├── user.ts            # GET /system/user/list
│       ├── role.ts            # GET /system/role/list
│       └── model.ts           # POST download BPMN XML
├── hooks/
│   └── useDraggableScroll.ts  # 画布拖拽滚动hook
├── mock/                      # Mock数据
├── styles/                    # 全局样式
└── typings/                   # TypeScript类型定义
```

## 4. 节点类型体系

### 4.1 TypeScript类型定义

```typescript
// nodes/type.ts
type NodeType = 'start' | 'approval' | 'cc' | 'exclusive'
              | 'timer' | 'notify' | 'service' | 'condition' | 'end'

// 基础节点
interface FlowNode {
  id: string
  name: string
  type: NodeType
  next?: FlowNode           // 下一个节点（链表结构）
  executionListeners?: Listener[]
}

// 审批节点
interface ApprovalNode extends FlowNode {
  type: 'approval'
  multi?: 'SINGLE' | 'SEQUENTIAL' | 'JOINT'  // 审批方式
  assignee?: UserOrGroup[]                      // 审批人
  formPerm?: Record<string, string>             // 表单权限
  taskListeners?: Listener[]
}

// 条件分支
interface ExclusiveNode extends FlowNode {
  type: 'exclusive'
  branches: ConditionNode[]   // 多个条件分支
}

// 条件节点
interface ConditionNode {
  id: string
  name: string
  conditions?: Trigger[][]    // 条件组（AND/OR嵌套）
  children?: FlowNode         // 分支内的流程
}
```

### 4.2 节点继承关系

```
FlowNode (基础: id/name/type/next)
├── StartNode (表单权限配置)
├── EndNode
├── AssigneeNode (人员分配基类)
│   ├── ApprovalNode (多实例: SINGLE/SEQUENTIAL/JOINT)
│   ├── CcNode (抄送规则)
│   └── NotifyNode (消息类型+接收人)
├── ServiceNode (外部服务调用配置)
├── TimerNode (DURATION/DATE)
└── ExclusiveNode (互斥网关 + ConditionNode分支)
```

## 5. 核心交互流程

### 5.1 添加节点

```
用户点击"+"按钮
  → 激活节点选择弹窗
  → 选择节点类型（审批/抄送/条件/计时/通知/服务）
  → 创建节点实例（自动生成ID）
  → 插入到当前节点的next位置
  → 重新渲染节点树
```

### 5.2 配置节点属性

```
用户点击节点
  → TreeNode.vue 激活节点
  → panels/index.vue 打开右侧Drawer
  → 根据 node.type 渲染对应Panel组件
  → 用户修改属性
  → Vue响应式更新节点数据
```

### 5.3 删除节点

```
用户点击节点上的"×"按钮
  → 确认删除弹窗
  → delNode(id) 递归查找并移除节点
  → 将被删除节点的next接到前一节点
  → 重新渲染节点树
```

## 6. 属性面板详解

### 6.1 ApprovalPanel（审批人面板）

| 配置项 | 控件 | 说明 |
|--------|------|------|
| 审批人类型 | 单选 | 指定成员/角色/部门主管/发起人主管/表单内联系人 |
| 审批人列表 | UserSelector/RoleSelector | 根据类型显示不同选择器 |
| 审批方式 | 单选 | 依次审批(SINGLE)/会签(JOINT)/或签(SEQUENTIAL) |
| 操作权限 | 复选框组 | 允许转办/允许委派/允许加签/允许退回 |
| 表单权限 | 表格 | 每个表单字段设置：编辑/只读/隐藏 |
| 任务监听器 | 监听器列表 | create/assignment/complete事件 |

### 6.2 ConditionPanel（条件面板）

使用 `AdvancedFilter` 组件构建条件表达式：

```
条件组1 (AND)
  ├─ 请假天数 大于(gt) 3
  ├─ 请假类型 等于(eq) "年假"
条件组间关系: OR
条件组2 (AND)
  └─ 请假天数 大于(gt) 7
```

## 7. 构建与部署

### 7.1 开发模式

```bash
cd lowflow-design
pnpm dev    # 端口3200，代理API到8080
```

### 7.2 生产构建

```bash
pnpm build  # 输出到 dist/
# 手动复制到 ruoyi-ui/public/lowflow/
```

### 7.3 Vite配置要点

```typescript
// vite.config.ts
{
  base: '/lowflow/',        // 公共路径（匹配ruoyi-ui/public/lowflow/）
  server: {
    port: 3200,
    proxy: {
      '/api': { target: 'http://localhost:8084' }
    }
  }
}
```

### 7.4 认证配置

设计器通过Cookie中的 `Admin-Token` 自动获取JWT Token：

```typescript
// api/index.ts
function getRuoYiToken(): string {
  const match = document.cookie.match(/(?:^|;\s*)Admin-Token=([^;]*)/)
  return match ? decodeURIComponent(match[1]) : ''
}
```

## 8. 已知限制

| 限制 | 说明 | 影响 |
|------|------|------|
| 无撤销/重做 | 不支持操作历史回退 | 用户误操作无法恢复 |
| 无节点拖拽排序 | 不能拖拽调整节点顺序 | 节点顺序在设计时固定 |
| 缺少模板功能 | 不能保存和复用流程模板 | 每次从零开始设计 |
| 画布无平移 | 只能缩放不能平移 | 复杂流程查看不便 |
| 条件表达式有限 | 不支持自定义UEL表达式 | 复杂业务条件受限 |
