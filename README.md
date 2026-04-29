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
└── LOWFLOW_INTEGRATION_PLAN.md # 集成计划文档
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

## 功能

- 可视化流程设计器 (lowflow-design)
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
mvn clean install
java -jar ruoyi-admin/target/ruoyi-admin.jar
```

### 前端
```bash
cd ruoyi-ui
npm install
npm run dev
```

### 流程设计器 (独立开发)
```bash
cd lowflow-design
npm install
npm run dev
```
