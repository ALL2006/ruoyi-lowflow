# RuoYi-LowFlow

基于若依(RuoYi) + Activiti 工作流，集成 LowFlow 低代码流程设计器。

## 项目结构

```
ruoyi-lowflow/
├── ruoyi-backend/              # 若依后端 (Spring Boot 2.2.6 + Activiti 7.1.0.M6)
├── ruoyi-ui/                   # 若依前端 (Vue 2 + Element UI)
├── lowflow-design/             # 低代码流程设计器 (Vue 3 + Element Plus)
├── lowflow-design-converter/   # JSON → BPMN XML 转换器 (Java, Activiti 分支)
├── sql/                        # 数据库脚本
├── CLAUDE.md                   # 项目认知文档（AI开发入口）
├── CODEMAP_BACKEND.md          # 后端代码导航
├── CODEMAP_FRONTEND.md         # 前端代码导航
└── CODEMAP_DESIGNER.md         # 设计器&转换器代码导航
```

## 技术栈

### 后端
- Java 8 + Spring Boot 2.2.6
- Activiti 7.1.0.M6 (工作流引擎)
- MyBatis + MySQL + Redis
- Spring Security + JWT

### 前端
- 若依管理后台: Vue 2.6 + Element UI 2.13
- 流程设计器: Vue 3.4 + Element Plus 2.7 (iframe 嵌入)
- 表单设计器: 基于 vuedraggable 的三栏拖拽式表单构建器

## 功能

### 新建模型四板块
- **① 基础设置**: 图标颜色选择、标识、名称、分组、描述、流程管理员
- **② 表单设计**: 三栏拖拽式表单设计器（16基础字段 + 14高级字段）
- **③ 流程设计**: 可视化流程设计器 (lowflow-design iframe 嵌入)
- **④ 高级设置**: 撤销控制、流程标题、打印模板、审批人重复处理

### 其他功能
- 审批节点、抄送、条件分支、计时等待、消息通知
- JSON 流程定义 → BPMN XML 自动转换 → Activiti 部署
- 完整的 RBAC 权限管理
- 用户/角色/部门/菜单管理
- 定时任务、代码生成、系统监控

## 来源

- 若依框架: https://gitee.com/y_project/RuoYi-Vue
- 流程设计器: https://gitee.com/cai_xiao_feng/lowflow-design
- 转换器(Activiti分支): https://gitee.com/cai_xiao_feng/lowflow-design-converter

## 开发

### 后端
```bash
cd ruoyi-backend
# 1. 导入 sql/ 下的SQL到MySQL
# 2. 修改 application-druid.yml（数据库连接）
# 3. 修改 application.yml（Redis连接）
# 4. 运行 RuoYiApplication.main()
```

### 前端
```bash
cd ruoyi-ui
npm install
npm run dev    # 端口80，API代理已配置到8080
```

### 流程设计器 (独立开发)
```bash
cd lowflow-design
pnpm install
pnpm dev       # 开发模式
pnpm build     # 构建，产物需复制到 ruoyi-ui/public/lowflow/
```
