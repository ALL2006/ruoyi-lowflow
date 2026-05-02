# 后端代码导航 — ruoyi-backend

> 本文档由代码扫描自动生成，供AI快速定位后端代码。修改后端代码后请同步更新本文档。

## Maven模块结构

```
ruoyi-backend/
├── pom.xml                    # 父POM，Java 8，Spring Boot 2.2.6
├── ruoyi-admin/               # 启动模块，所有Controller在此
├── ruoyi-framework/           # 核心框架（安全、Token、权限）
├── ruoyi-system/              # 系统管理（用户/角色/菜单/部门）
├── ruoyi-common/              # 公共工具类
├── ruoyi-generator/           # 代码生成器
├── ruoyi-quartz/              # 定时任务
├── ruoyi-activiti/            # ⭐ Activiti工作流核心模块
└── ruoyi-workflow/            # ⭐ 业务工作流（请假示例）
```

## 启动入口

- **类**: `ruoyi-admin/src/main/java/com/ruoyi/RuoYiApplication.java`
- **端口**: 8080
- **配置**: `ruoyi-admin/src/main/resources/application.yml`

## 配置文件

| 文件 | 关键配置 |
|------|---------|
| `application.yml` | Activiti(check-process-definitions=false, history-level=full), MyBatis, Swagger, Token(JWT) |
| `application-druid.yml` | MySQL(localhost:3306/ruoyi-vue-activiti7), Redis(localhost:6379) |

## 核心Controller — 工作流相关

### FlowDesignController — 流程设计CRUD
- **路径**: `ruoyi-activiti/src/main/java/com/ruoyi/activiti/controller/FlowDesignController.java`
- **映射**: `/activiti/design`
- **方法**:
  - `GET /list` — 列出所有流程设计
  - `GET /load/{id}` — 加载指定设计（返回JSON）
  - `POST /save` — 保存流程设计
  - `POST /deploy` — 部署到Activiti引擎
  - `DELETE /{id}` — 删除设计

### TaskController — 任务管理
- **路径**: `ruoyi-activiti/.../controller/TaskController.java`
- **映射**: `/task`
- **方法**:
  - `GET /` — 获取当前用户任务列表
  - `GET /formDataShow/{taskID}` — 查看任务表单
  - `POST /formDataSave/{taskID}` — 保存任务表单数据

### ProcessDefinitionController — 流程定义管理
- **路径**: `ruoyi-activiti/.../controller/ProcessDefinitionController.java`
- **映射**: `/processDefinition`
- **方法**:
  - `GET /list` — 列出流程定义
  - `GET /getDefinitions/{instanceId}` — 按实例查定义
  - `DELETE /remove/{id}` — 删除定义
  - `POST /suspendOrActiveApply` — 挂起/激活
  - `POST /uploadStreamAndDeployment` — 上传部署
  - `GET /getProcessDefineXML` — 获取BPMN XML

### ActivitiHistoryController — 流程历史
- **路径**: `ruoyi-activiti/.../controller/ActivitiHistoryController.java`
- **映射**: `/activitiHistory`
- **方法**:
  - `GET /gethighLine?instanceId=` — 获取流程高亮图

### HistoryFormDataCoroller — 表单历史（注意：文件名拼写缺少字母l）
- **路径**: `ruoyi-activiti/.../controller/HistoryFormDataCoroller.java`
- **映射**: `/historyFromData`
- **方法**:
  - `GET /ByInstanceId/{instanceId}` — 按实例查表单历史

## 核心Service — 工作流相关

| Service接口 | 实现 | 职责 |
|-------------|------|------|
| `IActFlowDesignService` | `ActFlowDesignServiceImpl` | 流程设计CRUD，JSON↔数据库 |
| `IActTaskService` | `ActTaskServiceImpl` | 任务查询、表单数据读写 |
| `IProcessDefinitionService` | `ProcessDefinitionServiceImpl` | 流程定义管理、部署、挂起 |
| `IActivitiHistoryService` | `ActivitiHistoryServiceImpl` | 流程历史追踪 |
| `IActWorkflowFormDataService` | `ActWorkflowFormDataServiceImpl` | 动态表单数据存取 |
| `IFormHistoryDataService` | `FormHistoryDataServiceImpl` | 表单历史版本 |
| `IWorkflowLeaveService` | `WorkflowLeaveServiceImpl` | 请假业务工作流 |

**文件位置规律**: 接口在 `ruoyi-activiti/src/.../service/`，实现在 `service/impl/`

## Mapper XML — 工作流相关

| Mapper | 对应表 | 位置 |
|--------|--------|------|
| `ActFlowDesignMapper.xml` | `act_flow_design` | `ruoyi-activiti/src/.../mapper/` |
| `ActReDeploymentMapper.xml` | Activiti部署表 | 同上 |
| `ActWorkflowFormDataMapper.xml` | `act_workflow_formdata` | 同上 |
| `WorkflowLeaveMapper.xml` | `workflow_leave` | `ruoyi-workflow/src/.../mapper/` |

## 数据库表结构 — 工作流核心

### act_flow_design（流程设计表）
| 字段 | 类型 | 说明 |
|------|------|------|
| id | bigint PK | 主键 |
| code | varchar | 流程编码（唯一标识） |
| name | varchar | 流程名称 |
| icon | varchar | 图标配置(JSON) |
| icon_color | varchar | 图标颜色（默认#1890FF） |
| process_json | longtext | ⭐ 流程设计JSON（核心数据） |
| form_json | text | ⭐ 表单设计JSON（drawingList+formConf） |
| enable | tinyint | 是否启用 |
| version | int | 版本号 |
| group_id | varchar | 分组ID（字典flow_group） |
| admins | varchar | 流程管理员（用户ID逗号分隔） |
| remark | varchar | 备注/描述 |
| withdraw_enabled | tinyint | 允许发起人撤销（0/1） |
| withdraw_days | int | 撤销天数限制（默认31） |
| title_type | tinyint | 流程标题类型（1=默认 2=自定义） |
| title_expression | varchar | 自定义标题表达式 |
| print_enabled | tinyint | 自定义打印模板（0/1） |
| duplicate_handler | tinyint | 审批人重复处理（1=每次 2=只一次 3=相邻自动） |

> 字段迁移脚本: `sql/act_flow_design_v2.sql`
> 字典类型: `flow_group`（流程分组：人事管理/财务管理/行政管理/其他）

### act_workflow_formdata（动态表单数据）
| 字段 | 类型 | 说明 |
|------|------|------|
| business_key | varchar | 业务键 |
| form_key | varchar | 表单标识 |
| control_id/name/value | varchar | 表单字段数据 |
| task_node_name | varchar | 关联任务节点 |

### workflow_leave（请假业务表）
| 字段 | 类型 | 说明 |
|------|------|------|
| id | bigint PK | 主键 |
| instance_id | varchar | ⭐ 关联Activiti流程实例ID |
| type/title/reason | varchar | 请假信息 |
| start_time/end_time | datetime | 请假时间 |
| state | varchar | 状态 |

## 系统Controller（若依标准）

| Controller | 路径前缀 | 说明 |
|-----------|---------|------|
| SysLoginController | `/login`, `/getInfo`, `/getRouters` | 登录认证 |
| SysUserController | `/system/user` | 用户管理 |
| SysRoleController | `/system/role` | 角色管理 |
| SysMenuController | `/system/menu` | 菜单管理 |
| SysDeptController | `/system/dept` | 部门管理 |
| SysDictTypeController | `/system/dict/type` | 字典类型 |
| SysDictDataController | `/system/dict/data` | 字典数据 |
| SysConfigController | `/system/config` | 系统配置 |
| SysPostController | `/system/post` | 岗位管理 |
| SysNoticeController | `/system/notice` | 通知公告 |
| SysProfileController | `/system/user/profile` | 个人信息 |

## 框架核心类（ruoyi-framework）

| 类 | 职责 |
|----|------|
| `SysLoginService` | 登录逻辑 |
| `TokenService` | JWT Token生成/验证 |
| `PermissionService` | 权限校验 |
| `UserDetailsServiceImpl` | Spring Security用户加载 |

## 变更日志

| 日期 | 变更 |
|------|------|
| 2026-04-30 | 初始创建 |
| 2026-04-30 | act_flow_design新增9列(icon_color/admins/form_json/withdraw_*/title_*/print_enabled/duplicate_handler)，实体和Mapper同步更新 |
