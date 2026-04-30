# 表单设计器模块详解

> 版本：1.0 | 更新日期：2026-04-30

## 1. 模块概述

表单设计器是四Tab页面中的②号Tab，提供三栏拖拽式表单设计能力。基于 `vuedraggable` 实现，支持30种字段类型（16基础 + 14高级），设计结果以JSON格式存储到 `act_flow_design.form_json` 字段。

## 2. 核心文件

| 文件 | 路径 | 职责 |
|------|------|------|
| 表单设计器主体 | `ruoyi-ui/src/views/flow/components/FormDesigner.vue` | 三栏布局、组件管理、数据收集 |
| 组件渲染器 | `ruoyi-ui/src/views/flow/components/DraggableItem.vue` | JSX动态渲染画布中的组件 |
| 组件属性渲染 | `ruoyi-ui/src/utils/generator/render.js` | 标准Element UI组件的vModel绑定 |

## 3. 三栏布局架构

```
┌─────────────────────────────────────────────────────────────┐
│  顶部工具栏：撤销 | 重做 | 预览 | 清空 | 保存              │
├──────────┬──────────────────────┬───────────────────────────┤
│          │                      │                           │
│  左栏    │     中栏（画布）      │      右栏（属性面板）     │
│ 组件库   │   vuedraggable        │    组件属性 / 表单属性     │
│          │   drawingList         │                           │
│  基础字段│   ┌──────────────┐   │  字段标识 __vModel__      │
│  (16种)  │   │ 单行文本     │   │  字段标题                 │
│          │   │ 请输入...    │   │  占位提示                 │
│  高级字段│   └──────────────┘   │  默认值                   │
│  (14种)  │   ┌──────────────┐   │  是否必填                 │
│          │   │ 下拉选择     │   │  是否只读                 │
│          │   │ 请选择...    │   │  正则校验                 │
│          │   └──────────────┘   │                           │
│          │                      │                           │
│  两列Grid│   空态提示：          │  未选中时：               │
│  布局    │   "从左侧拖入或点选   │  "请选择组件"             │
│          │    组件进行表单设计"  │                           │
├──────────┴──────────────────────┴───────────────────────────┤
│  底部操作栏：保存 | 下一步                                    │
└─────────────────────────────────────────────────────────────┘
```

## 4. 字段类型清单

### 4.1 基础字段（16种）

| 字段 | Element组件 | vModel绑定 | 说明 |
|------|------------|-----------|------|
| 单行文本 | el-input | value | 默认字段 |
| 多行文本 | el-input type=textarea | value | |
| 计算器 | el-input-number | value | |
| 下拉选择 | el-select | value | |
| 级联选择 | el-cascader | value | |
| 单选框组 | el-radio-group | value | |
| 多选框组 | el-checkbox-group | value | |
| 开关 | el-switch | value | |
| 滑块 | el-slider | value | |
| 时间选择 | el-time-picker | value | |
| 时间范围 | el-time-picker is-range | value | |
| 日期选择 | el-date-picker | value | |
| 日期范围 | el-date-picker type=daterange | value | |
| 评分 | el-rate | value | |
| 颜色选择 | el-color-picker | value | |
| 上传 | el-upload | value | |

### 4.2 高级字段（14种）

| 字段 | 标签tag | 渲染方式 | 实现状态 |
|------|---------|---------|---------|
| 用户选择 | flow-user-select | el-select（远程数据） | ✅ 已实现 |
| 组织选择 | flow-org-select | el-select | ⚠️ 占位 |
| 角色选择 | flow-role-select | el-select（远程数据） | ✅ 已实现 |
| 明细表 | flow-detail-table | 占位div | ⚠️ 占位 |
| 计算公式 | flow-formula | el-input readonly | ⚠️ 简化实现 |
| 流水号 | flow-serial-number | el-input readonly | ⚠️ 简化实现 |
| 关联审批单 | flow-related-approval | 占位div | ❌ 仅占位 |
| 手写签名 | flow-signature | 占位div | ❌ 仅占位 |
| 附件上传 | el-upload | el-upload | ✅ 已实现 |
| 图片上传 | el-upload list-type=picture-card | el-upload | ✅ 已实现 |
| 网页iframe | flow-iframe | 占位div | ❌ 仅占位 |
| 分割线 | — | — | ❌ 仅占位 |
| 关联表单 | flow-related-form | 占位div | ❌ 仅占位 |
| 自定义表单 | — | — | ❌ 仅占位 |

**实现率统计**：16/30 完全实现（53%），6/30 简化实现（20%），8/30 仅占位（27%）

## 5. 数据格式

### 5.1 组件模板格式

```javascript
{
  layout: 'colFormItem',       // 布局方式：colFormItem(整行) / rowFormItem(行内)
  tag: 'el-input',             // Element UI组件tag
  tagIcon: 'input',            // 图标
  label: '单行文本',           // 字段标题
  vModel: 'field_1',           // 字段标识（绑定key）
  defaultValue: '',            // 默认值
  placeholder: '请输入',       // 占位提示
  span: 24,                    // 栅格宽度（24=整行）
  required: false,             // 是否必填
  regList: [],                 // 正则校验规则
  // ... 组件特有属性
}
```

### 5.2 画布数据

```javascript
// FormDesigner.vue data
drawingList: [],    // 画布中的组件列表（有序数组）
formConf: {         // 表单全局配置
  formRef: 'elForm',
  labelWidth: 100,
  size: 'medium',
  labelPosition: 'right',
  disabled: false,
  span: 24,
  gutter: 15
}
```

### 5.3 输出格式

```javascript
// getFormData() 返回
{
  drawingList: [...],   // 画布组件列表
  formConf: {...}       // 表单配置
}
// 整体作为 formJson 字段保存到数据库
```

## 6. 组件渲染机制

### 6.1 标准组件渲染

通过 `DraggableItem.vue` 的JSX render函数动态生成Element UI组件：

```javascript
// render.js — vModel绑定
export default function(tagConf, h, conf, key) {
  // 绑定 vModel → conf[key]（即 conf.__config__.defaultValue）
  // 过滤内部属性（__slot__, __config__等）
  // 返回 VNode
}
```

### 6.2 自定义组件渲染

flow-* 开头的自定义组件通过 `customTagRenderers` 映射：

```javascript
// DraggableItem.vue
const customTagRenderers = {
  'flow-user-select': (element, h) => h('el-select', {...}),
  'flow-role-select': (element, h) => h('el-select', {...}),
  'flow-detail-table': (element, h) => h('div', '明细表（开发中）'),
  'flow-signature':   (element, h) => h('div', '手写签名（开发中）'),
  // ...
}
```

## 7. 拖拽实现

基于 `vuedraggable`（SortabelJS的Vue封装）：

```vue
<!-- 左栏组件库 -->
<draggable :list="basicFields" :group="{ name: 'componentsGroup', pull: 'clone', put: false }">
  <!-- pull: clone 表示拖出时复制，不移动原件 -->
</draggable>

<!-- 中栏画布 -->
<draggable :list="drawingList" :group="{ name: 'componentsGroup', put: true }"
           :clone="cloneItem" @add="addItem">
  <!-- put: true 表示可以接收拖入 -->
</draggable>
```

## 8. 已知问题与改进空间

| 问题 | 严重度 | 说明 |
|------|--------|------|
| 高级字段占位过多 | P2 | 8/14高级字段为空壳，只显示"开发中" |
| 无实时预览 | P2 | 无法在不保存的情况下预览表单效果 |
| ID生成简单 | P3 | `idGlobal++` 全局递增，无持久化 |
| 无组件分组折叠 | P3 | 30种组件全部平铺，组件多时查找困难 |
| 缺少模板库 | P3 | 无预置表单模板（如请假单、报销单） |
| 无撤销/重做 | P2 | 误操作无法恢复 |
