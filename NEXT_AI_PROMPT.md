# 接续开发提示词：ruoyi-lowflow 新建模型四板块

## 一、项目基本信息

- **项目位置**: `E:\newProject\ruoyi-lowflow\`
- **Gitee仓库**: https://gitee.com/haobinjun/ruoyi-lowflow
- **项目性质**: 吕梁野山坡OA系统，基于若依(RuoYi) + Activiti工作流 + LowFlow低代码流程设计器

## 二、技术栈

| 组件 | 技术 | 版本 | 位置 |
|------|------|------|------|
| 后端 | Spring Boot + Activiti | 2.2.6 + 7.1.0.M6 | `ruoyi-backend/` |
| 前端主框架 | Vue + Element UI | 2.6.10 + 2.13.2 | `ruoyi-ui/` |
| 流程设计器 | Vue 3 + Element Plus | 3.4.21 + 2.7.2 | `lowflow-design/` (Vite构建) |
| JSON→BPMN转换器 | Java Spring Boot | - | `lowflow-design-converter/` |
| 数据库 | MySQL 5.7+ | - | `sql/` |

## 三、启动方式

### 后端启动
```bash
cd E:\newProject\ruoyi-lowflow\ruoyi-backend
# 1. 先导入数据库：执行 sql/ 目录下的SQL文件到MySQL
# 2. 修改 src/main/resources/application-druid.yml 中的数据库连接信息
# 3. 修改 src/main/resources/application.yml 中的Redis连接信息
# 4. 启动：运行 RuoYiApplication.main()
# 后端端口：8080
```

### 前端启动
```bash
cd E:\newProject\ruoyi-lowflow\ruoyi-ui
npm install   # 首次需要安装依赖
npm run dev   # 启动开发服务器，端口80
# API代理已配置：/dev-api → http://localhost:8080
```

### 流程设计器（已嵌入前端，无需单独启动）
```bash
# lowflow-design 已通过 iframe 嵌入 ruoyi-ui
# 构建产物放在 ruoyi-ui/public/lowflow/ 目录下
# 如需单独开发设计器：
cd E:\newProject\ruoyi-lowflow\lowflow-design
pnpm install
pnpm dev  # 开发模式
pnpm build  # 构建后复制 dist/ 到 ruoyi-ui/public/lowflow/
```

## 四、当前项目状态

**已完成**: 第③板块「流程设计」— 通过iframe嵌入lowflow-design实现
- 关键文件: `ruoyi-ui/src/views/flow/design.vue`
- 集成方式: iframe + postMessage 通信
- iframe路径: `/lowflow/index.html#/embed`
- 已实现功能: 加载流程、保存设计、部署到Activiti

**未开发**: ①基础设置、②表单设计、④高级设置 — 这是你需要开发的

## 五、需要开发的三个板块（详细需求）

### 总体UI框架

新建模型页面的顶部是4个Tab导航栏：
```
① 基础设置 | ② 表单设计 | ③ 流程设计 | ④ 高级设置
```
- 当前选中的Tab蓝色高亮(#1890FF)，下方有蓝色三角指示器
- 整体浅灰背景(#F5F5F5)，内容区白色卡片，圆角8px
- 主色: #1890FF，成功: #52C41A，警告: #FAAD14，错误: #FF4D4F
- 字体: Microsoft YaHeHe/PingFang SC，主文本14px，标题16-18px

---

### ① 基础设置（新建模型的第一个Tab）

一个表单页面，字段如下：

| 字段 | 组件类型 | 必填 | 说明 |
|------|---------|------|------|
| 图标 | 图标选择器 | 是 | 默认显示人形图标👤，旁边有"选择图标颜色"按钮和下拉选择框（默认蓝色） |
| 标识 | 文本输入 | 否 | placeholder: "请输入标识（如果为空则由系统自动生成）" |
| 名称 | 文本输入 | 是 | 默认值: "新建模型" |
| 分组 | 下拉选择 | 是 | placeholder: "请选择分组"（带下拉箭头） |
| 描述 | 多行文本 | 否 | placeholder: "请输入描述"（4行高度，右下角可拖拽调整大小） |
| 流程管理员 | 人员选择器 | 是 | 已选人员显示头像+姓名+删除按钮×，支持多选 |

底部有"保存"和"下一步"按钮。

---

### ② 表单设计（新建模型的第二个Tab）

**三栏布局**：左侧组件库 | 中间画布区 | 右侧属性区

#### 顶部工具栏
- 左上角: 返回按钮 + 模型名称 + "当前版本: v1" + "切换版本"
- 中间: 撤销/重做按钮
- 右侧: 下载/上传/预览/设置图标 + "组件属性"/"表单属性" 切换Tab
- 右上角: "保存"(灰色按钮) + "发布"(蓝色按钮)

#### 左侧组件库（两个Tab: 组件库 | 模板）

**基础字段**（两列布局）:

| 组件 | 图标 |
|------|------|
| 单行文本 | 📝 |
| 计算器 | 🧮 |
| 多行文本 | 📝 |
| 下拉选择 | ▼ |
| 单选框组 | ◉ |
| 多选框组 | ☑ |
| 开关 | 🔄 |
| 日期选择 | 📅 |
| 日期范围 | 📅📅 |
| 时间选择 | ⏰ |
| 时间范围 | ⏰⏰ |
| 评分 | ⭐ |
| 滑块 | ➡ |
| 用户选择 | 👤 |
| 组织选择 | 🏢 |
| 角色选择 | 👥 |

**高级字段**（两列布局）:

| 组件 | 图标 |
|------|------|
| 明细表 | 📊 |
| 计算公式 | 🧮 |
| 流水号 | 🔢 |
| 关联审批单 | 📎 |
| 手写签名 | ✍ |
| 附件上传 | 📎 |
| 图片上传 | 🖼 |
| 网页iframe | 🌐 |
| 分割线 | — |
| 关联表单 | 📋 |
| 折叠面板 | ▶ |
| 分栏布局 | ▭ |
| 卡片 | 🃏 |
| 自定义表单 | ⚙ |

#### 中间画布区
- 空白状态提示: "从左侧拖入或点选组件进行表单设计"
- 支持拖拽排序

#### 右侧属性区
- 两个Tab: "组件属性" | "表单属性"
- 未选中组件时显示: "请选择组件"
- 选中组件后显示该组件的配置属性

**注意**: 表单设计器建议使用开源方案（如 form-making、form-generator、Avue 等）二次开发，或者基于 Vue 2 + Element UI 自己实现拖拽表单设计器，不要从零写。

---

### ④ 高级设置（新建模型的第四个Tab）

| 设置项 | 配置详情 |
|--------|---------|
| 发起人撤销 | 开关(默认关) + 数字输入框: "允许撤销 [31] 天内申请的流程"，数字带±调节按钮 |
| 流程标题 | 单选: ① 默认标题(选中，蓝色) / ② 自定义标题 |
| 自定义打印模板 | 开关(默认关) |
| 审批人重复处理 | 三个单选: ① 每次都要审批(默认选中，蓝色) / ② 只审批一次，其余自动通过 / ③ 相邻审批节点自动通过 |

---

## 六、开发建议

1. **新建模型页面**应该在 `ruoyi-ui/src/views/flow/` 下创建新文件（如 `model-create.vue`），作为4个Tab的容器组件
2. **③流程设计Tab**保持现有iframe方式不变，把 `design.vue` 的iframe逻辑封装进Tab组件
3. **②表单设计器**是工作量最大的部分，建议:
   - 优先考虑集成 `form-generator`（Vue 2 + Element UI 的开源表单设计器）
   - 或者使用 `Avue` 的表单设计模块
   - 实在不行再自己从零写拖拽表单
4. **后端API**需要新增:
   - 模型CRUD接口（含基础设置字段）
   - 表单定义保存/加载接口
   - 高级设置保存/加载接口
   - 对应的MySQL表结构设计
5. 所有UI风格保持与若依一致（Element UI风格），配色参考上面的全局UI特征

## 七、开发完成后

修改完成后，执行以下命令推送到Gitee仓库：
```bash
cd E:\newProject\ruoyi-lowflow
git add .
git commit -m "feat: 新建模型四板块完整实现（基础设置+表单设计+流程设计+高级设置）"
git push origin master
```

## 八、关键文件索引

| 用途 | 文件路径 |
|------|---------|
| 现有流程设计页面 | `ruoyi-ui/src/views/flow/design.vue` |
| 路由配置 | `ruoyi-ui/src/router/index.js` |
| API接口定义 | `ruoyi-ui/src/api/` 目录下 |
| 前端代理配置 | `ruoyi-ui/vue.config.js` |
| 后端应用配置 | `ruoyi-backend/src/main/resources/application.yml` |
| 数据库配置 | `ruoyi-backend/src/main/resources/application-druid.yml` |
| SQL脚本 | `sql/` 目录 |
| LowFlow设计器源码 | `lowflow-design/src/` |
| 转换器源码 | `lowflow-design-converter/src/` |
