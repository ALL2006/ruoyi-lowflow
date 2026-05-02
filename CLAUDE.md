# CLAUDE.md — ruoyi-lowflow 项目认知文档

> **强制规则：每个AI在完成开发任务后，必须同步更新本文档及对应的CODEMAP文档中受影响的部分。**
> 新AI进来后按此顺序阅读：① 本文档(全局认知) → ② 按需读对应的CODEMAP(代码定位) → ③ 开始开发 → ④ 改完后更新文档。
> 这些文档是"活文档"，必须与代码保持同步。不要重新扫描全部源码——文档里已经记录好了。

## 项目概况

- **名称**: 吕梁野山坡OA系统
- **性质**: 若依(RuoYi) + Activiti工作流 + LowFlow低代码流程设计器
- **仓库**: https://gitee.com/haobinjun/ruoyi-lowflow
- **位置**: `E:\newProject\ruoyi-lowflow\`

## 技术栈

| 组件 | 技术 | 版本 | 目录 |
|------|------|------|------|
| 后端 | Spring Boot + Activiti + MyBatis | 2.2.6 + 7.1.0.M6 | `ruoyi-backend/` |
| 前端 | Vue + Element UI | 2.6.10 + 2.13.2 | `ruoyi-ui/` |
| 流程设计器 | Vue 3 + Element Plus + Vite | 3.4.21 + 2.7.2 | `lowflow-design/` |
| JSON→BPMN转换器 | Java Spring Boot | - | `lowflow-design-converter/`（Node类为唯一源码，ruoyi-activiti通过Maven依赖引用） |
| 数据库 | MySQL + Redis | - | `sql/` |

## 架构决策

### Vue 2/3 混合架构
- 前端主框架是 Vue 2（若依），流程设计器是 Vue 3（lowflow-design）
- 通过 **iframe嵌入** 解决版本冲突，不是组件级集成
- iframe路径: `/lowflow/index.html#/embed`
- 通信方式: `window.postMessage()`

### 设计器集成方式
- lowflow-design 构建产物放在 `ruoyi-ui/public/lowflow/` 下
- 父页面通过 postMessage 发送指令（loadProcess/save/deploy）
- 设计器通过 postMessage 返回设计数据
- 修改设计器后需重新 build 并复制产物到 ruoyi-ui

## 本地基础服务（启动项目前必须先启动）

### Redis
- **位置**: `D:\Redis-x64-3.0.504\`
- **启动**: `cd /d/Redis-x64-3.0.504 && redis-server.exe redis.windows.conf`
- **端口**: 6379（无密码）

### MySQL
- **位置**: 通过 phpStudy 管理，`D:\mysql\phpstudy_pro\`
- **版本**: MySQL 5.7.26（路径: `D:\mysql\phpstudy_pro\Extensions\MySQL5.7.26\`）
- **启动**: 打开 phpStudy → 启动 MySQL
- **端口**: 3306
- **数据库名/账号/密码**: 见 `ruoyi-backend/src/main/resources/application-druid.yml`

### 注意事项
- Redis 和 MySQL 都必须先启动，否则后端启动会报连接失败
- phpStudy 同时管理 Nginx/Apache + MySQL + Redis，推荐一键启动

## 启动清单（每次新会话必须按顺序执行）

> ⚠️ 不按这个流程来会出现端口冲突、LinkageError、旧代码不更新等问题。

### 第1步：检查并清理残留进程
```bash
netstat -ano | grep ":8080 " | grep LISTENING
# 如果有结果，taskkill //PID <pid> //F 杀掉所有
```

### 第2步：确认 Redis 在跑
```bash
tasklist | grep redis-server
# 没有就启动：/d/Redis-x64-3.0.504/redis-server.exe /d/Redis-x64-3.0.504/redis.windows.conf
```

### 第3步：后端 — 先构建再启动（不要跳过构建！）
```bash
cd E:/newProject/ruoyi-lowflow/ruoyi-backend
mvn clean package -pl ruoyi-admin -am -DskipTests -q
"C:/Program Files/Java/jdk-17/bin/java.exe" -jar ruoyi-admin/target/ruoyi-admin.jar --spring.devtools.restart.enabled=false
```
- 禁用 devtools 热重载（`--spring.devtools.restart.enabled=false`），避免 LinkageError

### 第4步：前端
```bash
cd E:/newProject/ruoyi-lowflow/ruoyi-ui
npm run dev
# API代理: /dev-api → http://localhost:8080
# Sass 弃用警告可忽略，不影响功能
```

### 第5步：访问
- 前端: http://localhost（admin / admin123）
- 后端: http://localhost:8080

### 绝对不要做的事
- ❌ 不要同时启动两个后端进程（会端口冲突 + LinkageError）
- ❌ 不要改了 Java 代码不 `mvn clean package` 就直接启动旧 jar
- ❌ 不要杀进程时只杀一个，漏掉另一个还在跑

### 流程设计器（独立开发时）
```bash
cd lowflow-design
pnpm install
pnpm dev      # 开发模式
pnpm build    # 构建，产物需复制到 ruoyi-ui/public/lowflow/
```

## 当前开发进度

### 已完成

#### 新建模型四板块（①基础设置 + ②表单设计 + ③流程设计 + ④高级设置）
- **状态**: 已完成
- **主容器**: `ruoyi-ui/src/views/flow/model-create.vue`（4 Tab布局）
- **组件目录**: `ruoyi-ui/src/views/flow/components/`

| Tab | 组件 | 功能 |
|-----|------|------|
| ① 基础设置 | `BasicSettings.vue` | 图标+颜色选择器、标识、名称、分组(字典flow_group)、描述、流程管理员(用户多选) |
| ② 表单设计 | `FormDesigner.vue` + `DraggableItem.vue` | 三栏拖拽表单设计器（13基础字段+6高级字段），基于vuedraggable |
| ③ 流程设计 | `FlowDesignTab.vue` | iframe嵌入lowflow-design，postMessage通信 |
| ④ 高级设置 | `AdvancedSettings.vue` | 撤销开关+天数、流程标题(默认/自定义)、打印模板、审批人重复处理 |

- **辅助组件**: `IconColorPicker.vue`(图标颜色选择), `UserSelector.vue`(用户多选)
- **入口**: 列表页 `design.vue` 的"新增/编辑"按钮以全屏弹窗打开 `model-create.vue`（通过 `editId` prop传入编辑ID）
- **数据库迁移**: `sql/act_flow_design_v2.sql`（新增9列 + 字典 + 菜单）

#### 后端基础模块
- 若依基础框架（用户/角色/权限/菜单）
- Activiti引擎集成（流程定义/任务管理）
- 工作流相关视图: `ruoyi-ui/src/views/activiti/`, `ruoyi-ui/src/views/workflow/`
- API: `listDesign`, `getDesign`, `saveDesign`, `deployDesign`, `delDesign`

#### 代码去重（开发者7）
- Node类统一由lowflow-design-converter提供，ruoyi-activiti通过Maven依赖引用
- 删除ruoyi-activiti下23个重复Java文件（ProcessModel + 全部Node类 + 枚举 + 条件类）
- 合并两边修复：ConditionNode UEL验证 + ExclusiveNode merge网关 + ApprovalNode null检查
- converter添加commons-lang3依赖
- JWT密钥改为环境变量注入 `${JWT_SECRET:...}`
- Activiti自动建表已关闭 `database-schema-update: false`
- postMessage origin已从`'*'`改为`window.location.origin`
- FlowDesignController全部方法添加`@PreAuthorize`权限注解
- ConditionNode添加UEL字段名正则校验 + 白名单收紧（fallback拒绝）+ 部署时从formJson注入allowedFields
- act_flow_design表添加3个索引（code/group/enable）
- 日志级别从debug改为warn
- 全局XSS过滤配置启用

#### 质量改进（开发者5）
- Node.java递归深度限制MAX_DEPTH=50
- XssCleanUtil.java（XSS过滤工具类），FlowDesignController.save()中调用
- Controller异常脱敏（root cause + 截断200字符）

#### 高级审批功能（开发者6）
- 审批意见：TaskApprovalDTO + `POST /task/approve/{taskId}`
- 退回功能：TaskRejectDTO(comment,target) + `POST /task/reject/{taskId}` + ManagementService内部Command
- 站内信：sys_notification表 + NotificationController(5端点) + 流程自动通知 + Navbar铃铛组件
- 转办功能：TaskTransferDTO(targetUserId,comment) + `POST /task/transfer/{taskId}`
- 监控看板：DashboardController(stats/taskRanking/trend) + echarts + 统计卡片
- 字段清理：DraggableItem.vue保留19个有效字段（16基础输入+1上传+2布局），空壳高级字段已移除

#### 流程看板整合（前端优化2）
- 重写 dashboard/index.vue：双Tab（流程模型=完整设计列表+全屏设计器弹窗，流程数据=统计卡片+趋势图+排行榜+流程实例列表+审批时间线el-timeline弹窗）
- 后端新增：AllProcessInstanceVO（含starterName）+ GET /process/start/allInstances（内存分页）
- 前端新增：api/activiti/processInstance.js（listAllInstances + getTimeline）
- 菜单整合：menu_id=2033聚合"我的事务"，删除冗余菜单(2020/2022/2007)，隐藏设计菜单树(2026/2027/2031)
- Bug修复：application和myAffairs的 res.data → res.rows || res.data

#### 抄送功能（前端优化3）
- 新建 act_cc_record 表 + ActCcRecord 实体/Mapper/Service/Controller（4接口：myList/unreadCount/read/{id}/readAll）
- CcDelegate 改造：从打日志→写数据库抄送记录
- ProcessStartServiceImpl 改造：发起流程时遍历processJson的cc节点预写抄送记录
- 前端 myAffairs 第5Tab：从"通知消息"替换为"抄送我的"（未读badge+标记已读+全部已读+查看流程表单详情）
- 前端新增：api/activiti/cc.js
- 修复：@PreAuthorize权限/userId查询/resultMap映射

## 文档导航

### 开发文档（根目录，日常开发用）

| 文档 | 用途 | 何时阅读 |
|------|------|---------|
| `CLAUDE.md`（本文档） | 项目全貌、进度、架构 | 每次进来必读 |
| `CODEMAP_BACKEND.md` | 后端Controller/Service/Mapper/数据库表定位 | 需要改后端时读 |
| `CODEMAP_FRONTEND.md` | 前端视图/API/组件/路由定位 | 需要改前端时读 |
| `CODEMAP_DESIGNER.md` | 设计器节点体系/嵌入模式/转换器逻辑 | 需要改设计器或转换器时读 |
| `AI_SHARED_MEMORY.md` | 多AI团队共享记忆（6人分工+分析结果） | 团队协作/交接时读 |
| `reference_ruoyi_lowflow_api.md` | 全部API端点与数据结构参考 | 需要查API时读 |

### 项目文档（docs/，深度分析和交付用）

| 文档 | 用途 |
|------|------|
| `docs/01-architecture.md` | 架构设计（分层架构、Vue2/3混合、通信协议） |
| `docs/02-data-flow.md` | 数据流转（保存/部署/审批全链路） |
| `docs/03-module-flow-designer.md` | 流程设计器模块详解 |
| `docs/04-module-form-designer.md` | 表单设计器模块详解 |
| `docs/05-module-workflow.md` | 工作流引擎模块详解 |
| `docs/06-deployment.md` | 部署指南（环境/配置/生产建议） |
| `docs/07-bug-fix-record.md` | Bug修复记录（11项，含验证结果） |
| `docs/08-tech-debt.md` | 技术债与风险评估（P0-P3共26项） |
| `docs/09-security-audit.md` | 安全审计报告（OWASP Top 10对照） |
| `docs/10-feature-matrix.md` | 功能完整度矩阵 |
| `docs/11-delivery-assessment.md` | 交付评估报告 |
| `docs/12-next-steps.md` | 优化路线图（4个Phase） |

### 归档文档（docs/archive/，历史参考）

| 文档 | 说明 |
|------|------|
| `docs/archive/NEXT_AI_PROMPT.md` | 原始开发需求（四Tab设计需求） |
| `docs/archive/PROMPT_FLOW_DESIGN.md` | 流程设计完善提示词 |
| `docs/archive/PROMPT_FLOW_DESIGN_FIX.md` | Bug修复提示词 |
| `docs/archive/PROMPT_PROJECT_SUMMARY.md` | 项目分析提示词 |
| `docs/archive/PROJECT_SUMMARY.md` | 初始分析报告 |

## 关键文件索引

| 用途 | 路径 |
|------|------|
| 流程设计列表页 | `ruoyi-ui/src/views/flow/design.vue` |
| 新建模型四Tab页面 | `ruoyi-ui/src/views/flow/model-create.vue` |
| 模型组件目录 | `ruoyi-ui/src/views/flow/components/` |
| 路由配置 | `ruoyi-ui/src/router/index.js` |
| API接口定义 | `ruoyi-ui/src/api/` |
| 前端代理/构建配置 | `ruoyi-ui/vue.config.js` |
| 后端应用配置 | `ruoyi-backend/src/main/resources/application.yml` |
| 数据库配置 | `ruoyi-backend/src/main/resources/application-druid.yml` |
| Activiti工作流视图 | `ruoyi-ui/src/views/activiti/` |
| 工作流业务视图 | `ruoyi-ui/src/views/workflow/` |
| SQL脚本 | `sql/` |
| 设计器源码 | `lowflow-design/src/` |
| 转换器源码 | `lowflow-design-converter/src/` |

## 工作区目录结构

```
E:\newProject\
└── ruoyi-lowflow/                   # 主项目（唯一活跃代码）
    ├── ruoyi-backend/               # 后端
    ├── ruoyi-ui/                    # 前端
    ├── lowflow-design/              # 流程设计器
    ├── lowflow-design-converter/    # 转换器
    ├── sql/                         # 数据库脚本
    ├── deploy/                      # 部署配置（nginx/systemd/生产yml）
    ├── docs/                        # 项目文档（14份+archive）
    ├── CLAUDE.md                    # 本文档
    ├── CODEMAP_BACKEND.md           # 后端代码导航
    ├── CODEMAP_FRONTEND.md          # 前端代码导航
    ├── CODEMAP_DESIGNER.md          # 设计器代码导航
    ├── reference_ruoyi_lowflow_api.md  # API端点与数据结构
    └── README.md                    # 项目说明
```

## UI设计规范

- 主色: #1890FF（蓝色）
- 成功/发布: #52C41A | 警告: #FAAD14 | 错误: #FF4D4F
- 背景: #F5F5F5 | 内容卡片: 白色，圆角8px
- 字体: Microsoft YaHei / PingFang SC，正文14px，标题16-18px
- 图标: 线性风格（Ant Design风格）
- 必填标记: 红色星号*

---

## 变更日志

> 每次开发后在此记录变更，保持文档与代码同步。

| 日期 | 变更内容 | 修改人 |
|------|---------|--------|
| 2026-04-30 | 初始创建，梳理项目结构，确认③流程设计已完成 | Claude |
| 2026-04-30 | 新增CODEMAP_BACKEND/FRONTEND/DESIGNER三份代码导航文档 | Claude |
| 2026-04-30 | 完成四Tab开发：①基础设置②表单设计③流程设计④高级设置，新增7个Vue组件+SQL迁移+后端字段扩展 | Claude |
| 2026-04-30 | 修复表单设计器3个阻断级bug：render.js vModel始终绑定+过滤内部属性、属性面板defaultValue类型适配、路由重复(Design/Task) | Claude |
| 2026-04-30 | 完成项目深度分析：构建企业级文档体系（12份docs），归档5份历史文档，更新README/CLAUDE.md文档导航 | Claude |
| 2026-05-01 | 任务1：审批意见功能 — TaskApprovalDTO + POST /task/approve/{taskId}接口 + 前端通过/驳回按钮+意见输入 | Claude |
| 2026-05-01 | 任务2：退回功能 — TaskRejectDTO(comment,target) + POST /task/reject/{taskId}接口 + ManagementService内部Command实现活动跳转（退回上一步/退回发起人） | Claude |
| 2026-05-01 | 任务3：站内信通知 — sys_notification表 + NotificationController(5端点) + 流程发起/审批/抄送自动通知 + Navbar铃铛组件 | Claude |
| 2026-05-01 | 任务4：转办功能 — TaskTransferDTO(targetUserId,comment) + POST /task/transfer/{taskId}接口 + 前端用户选择器+转办弹窗 | Claude |
| 2026-05-01 | 任务5：流程监控看板 — DashboardController(GET /activiti/dashboard/stats|taskRanking|trend) + echarts趋势图 + 统计卡片 + 待办排行榜 | Claude |
| 2026-05-01 | 任务6：表单字段清理 — 移除空壳字段，保留19个已实现字段（13基础+6高级） | Claude |
| 2026-05-01 | 审计报告：41个API端点全部可用（流程设计11+任务8+流程定义9+流程发起4+通知5+看板3+历史1），P0安全项已修4/5，功能/质量项全部落地，总体评分82/100，前端构建通过 | 开发者7 |
| 2026-05-01 | 任务1：UEL白名单收紧 — ConditionNode fallback从return true改为return false + 部署时从formJson提取字段注入allowedFields | 开发者7 |
| 2026-05-01 | 任务2：转换器代码去重 — ruoyi-activiti依赖converter jar，删除23个重复Java文件，合并ConditionNode/ExclusiveNode/ApprovalNode/ProcessModel修复 | 开发者7 |
| 2026-05-01 | 线上全链路API测试(10/11通过) + 驳回接口P1修复( setCanceled绕过Activiti7检查) + 补齐act_workflow_FormData建表SQL | 开发者10 |
| 2026-05-02 | 项目深度分析：6个AI并行分析917个文件（750+源文件全覆盖），产出AI_SHARED_MEMORY.md（1755行完整知识库），含交叉验证、安全加固清单、前端架构数据流图、自定义vs标准若依清单、开发者交接文档 | 前端2(协调) |
| 2026-05-02 | 代码清理：HistoryFormDataCoroller.java → HistoryFormDataController.java（修正文件名+类名拼写错误），NginxConfig.java 清理未使用的华为OBS import | 前端2 |
| 2026-05-02 | 前端优化（5模块）：P0修4bug（myAffairs loadDoneList空壳→正确调用API+已办详情弹窗、task组件名Leave→TaskList+权限标识修正、definition组件名ActIdGroup→ProcessDefinition）；P1修5项（task状态字符串常量映射、魔法分隔符防御性检查、buildFormDataMap提取到utils/formData.js公共工具、definition var→const）；P2补2项（task空状态el-empty、application分页/时间线标记需后端配合）；P3修1项（definition上传token动态获取） | 前端优化主控 |
| 2026-05-02 | 权限标识修正：task/index.vue v-hasPermi从`activiti:task:approve`改为`task:edit`，与后端@PreAuthorize对齐，非admin用户可正常看到审批按钮 | 主控 |
| 2026-05-02 | 流程看板整合：重写dashboard/index.vue双Tab（流程模型=设计列表+全屏设计器，流程数据=统计卡片+趋势图+排行榜+实例列表+审批时间线弹窗）；后端新增AllProcessInstanceVO+GET /process/start/allInstances端点（内存分页）；菜单整合：新增menu_id=2033聚合"我的事务"，删除冗余菜单(2020/2022/2007)，隐藏设计菜单树(2026/2027/2031)；修复application和myAffairs的res.data分页问题；代码已部署（925dd9b） | 前端优化2 |
| 2026-05-02 | 抄送功能：新建act_cc_record表+ActCcRecord全套后端（4接口：myList/unreadCount/read/readAll）；改造CcDelegate从打日志→写数据库；ProcessStartServiceImpl发起时预写抄送记录；前端myAffairs第5Tab改为"抄送我的"（未读badge+已读标记+查看流程详情）；修复3个坑（权限注解/userId查询/resultMap映射）；代码已部署（40c91cc） | 前端优化3 |
| 2026-05-02 | 排他网关条件修复：清理线上4个卡住流程实例（ACT_RU_*逐表清理）；Operator.vue运算符从4→11个补全（与后端operatorMap对齐）；"为空/不为空"隐藏值输入框；流程分组计数修复（group_id null→'other'+allDesignTotal）；**踩坑：正确部署路径是/opt/ruoyi-lowflow/dist/而非/var/www/oa/** | 前端优化4 |
| 2026-05-02 | 修复无审批节点流程发起报错：ProcessStartServiceImpl增加stillRunning检查，流程瞬间完成（无审批节点）时跳过setProcessInstanceName/setVariable等运行时API调用 | 前端优化4 |
