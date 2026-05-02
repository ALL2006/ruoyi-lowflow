# 前端团队共享记忆

## 项目：ruoyi-lowflow（吕梁野山坡OA系统）

## 团队分工

| 成员 | 负责区域 | 状态 |
|------|---------|------|
| 前端1 | 项目结构/配置/后端Controller/前端路由+视图+API/工作流+SQL（已完成首轮分析） | ✅ 已完成 |
| 前端2 | ruoyi-framework(35) + deploy(4) + SQL(10) + ruoyi-quartz(21) = 70文件 | ✅ 已完成 |
| 前端3 | ruoyi-common 全量 = 90文件 | ✅ 已完成 |
| 前端4 | lowflow-design/src/ = 60文件 | ✅ 已完成 |
| 前端5 | ruoyi-ui store/utils/layout/directive/components = 55文件 | ✅ 已完成 |
| 前端6 | docs/ + ruoyi-generator + ruoyi-ui系统视图(monitor/system/tool) = 63文件 | ✅ 已完成 |

## 文件清单（排除node_modules/target/.git/.idea/二进制文件，共917个文件）

项目完整文件列表已确认，任何成员如需查看可用以下命令获取：
```bash
find "E:/newProject/ruoyi-lowflow" -type f ! -path "*/node_modules/*" ! -path "*/target/*" ! -path "*/.git/*" ! -path "*/.idea/*" ! -name "*.class" ! -name "*.jar" ! -name "*.png" ! -name "*.jpg" ! -name "*.gif" ! -name "*.svg" ! -name "*.ico" ! -name "*.woff*" ! -name "*.ttf" ! -name "*.eot" | sed 's|E:/newProject/ruoyi-lowflow/||' | sort
```

## 规则

1. 每个成员完成探索后，将状态改为 ✅，并在下方自己的区域追加分析结果
2. 追加格式：先列文件清单（每个文件一句话总结），再写关键发现
3. 不要修改其他成员的内容
4. 如果发现其他成员遗漏的文件，写在"交叉补充"区域

---

## 前端1 分析结果

### 文件清单

**根目录配置文件：**
- `CLAUDE.md` — 项目认知文档，全貌+进度+架构+启动流程+变更日志
- `README.md` — 项目说明
- `CODEMAP_BACKEND.md` — 后端代码导航（Controller/Service/Mapper定位）
- `CODEMAP_FRONTEND.md` — 前端代码导航（视图/API/组件/路由定位）
- `CODEMAP_DESIGNER.md` — 设计器代码导航（节点体系/嵌入模式/转换器逻辑）
- `reference_ruoyi_lowflow_api.md` — 全部API端点与数据结构参考

**后端配置（ruoyi-backend/src/main/resources/）：**
- `application.yml` — 主配置：日志级别warn、Activiti禁用自动检查、JWT配置、MyBatis mapper路径、Swagger开关、XSS过滤
- `application-druid.yml` — 数据库配置：MySQL localhost:3306/ruoyi-vue-activiti7、Redis localhost:6379、Druid连接池
- `ruoyi-backend/pom.xml` — 根Maven：Spring Boot 2.2.6、Activiti 7.1.0.M6、Java 1.8、7个子模块
- `ruoyi-admin/pom.xml` — 启动模块依赖声明，引入core/generator/activiti/workflow

**后端Controller（ruoyi-admin/src/main/java/com/ruoyi/web/controller/）：**
- `system/SysUserController.java` — 用户管理REST API
- `system/SysRoleController.java` — 角色管理REST API
- `system/SysMenuController.java` — 菜单管理REST API
- `system/SysDeptController.java` — 部门管理REST API
- `system/SysConfigController.java` — 系统配置REST API
- `system/SysDictDataController.java` — 字典数据REST API
- `system/SysDictTypeController.java` — 字典类型REST API
- `system/SysLoginController.java` — 登录/用户信息/路由接口
- `system/SysProfileController.java` — 个人信息REST API
- `system/SysNoticeController.java` — 通知公告REST API
- `system/SysPostController.java` — 岗位管理REST API
- `monitor/ServerController.java` — 服务器监控REST API
- `monitor/SysLogininforController.java` — 登录日志REST API
- `monitor/SysOperlogController.java` — 操作日志REST API
- `monitor/SysUserOnlineController.java` — 在线用户REST API
- `tool/SwaggerController.java` — Swagger文档入口
- `tool/TestController.java` — 测试接口
- `CaptchaController.java` — 验证码生成
- `CommonController.java` — 通用上传下载

**工作流Controller（ruoyi-activiti/）：**
- `FlowDesignController.java`（/activiti/design）— 流程设计CRUD + 部署 + 字段权限 + 统计 + 操作日志（11个端点）
- `TaskController.java`（/task）— 任务列表/审批/驳回/退回/转办/表单数据（7个端点）
- `ProcessDefinitionController.java`（/processDefinition）— 流程定义上传/挂起/删除/XML查看（9个端点）
- `ProcessStartController.java`（/process/start）— 流程发起/我的申请/表单数据（4个端点）
- `DashboardController.java`（/dashboard）— 监控看板统计/排行/趋势（3个端点）
- `NotificationController.java`（/notification）— 站内信未读/已读/全部（5个端点）
- `ActivitiHistoryController.java`（/activitiHistory）— 历史流程查询

**工作流业务（ruoyi-workflow/）：**
- `WorkflowLeaveController.java` — 请假审批业务Controller
- `CalculateLeaveDays.java` — 请假天数计算工具

**转换器（lowflow-design-converter/）：**
- `ProcessModel.java` — JSON流程模型→BPMN XML转换入口
- Node类体系：StartNode/EndNode/ApprovalNode/ConditionNode/ExclusiveNode/ParallelNode/TimerNode/ServiceNode/NotifyNode/AssigneeNode/BranchNode/CcNode
- 条件类：Condition/ConditionGroup
- 枚举：NodeType/ConfluenceType/AssigneeType

**工作流监听器：**
- `LeaveEndStateListener.java` — 请假流程结束监听，更新业务状态
- `CcDelegate.java` — 抄送通知JavaDelegate
- `NotifyDelegate.java` — 通知占位实现（TODO：站内信/邮件/短信）

**前端主框架（ruoyi-ui/）：**
- `package.json` — Vue 2.6.10 + Element UI 2.13.2 + Axios + ECharts + Vuex + Vue Router
- `vue.config.js` — API代理/dev-api→localhost:8080、构建配置
- `src/router/index.js` — 全部路由定义（动态路由+常量路由）

**前端视图（ruoyi-ui/src/views/）：**
- `flow/design.vue` — 流程设计列表页（入口）
- `flow/model-create.vue` — 四Tab建模页面（基础设置+表单设计+流程设计+高级设置）
- `flow/components/BasicSettings.vue` — 基础设置：图标颜色/标识/名称/分组/描述/管理员
- `flow/components/FormDesigner.vue` — 表单设计器：三栏拖拽，基于vuedraggable
- `flow/components/DraggableItem.vue` — 拖拽字段项（19个有效字段）
- `flow/components/FlowDesignTab.vue` — 流程设计Tab：iframe嵌入lowflow-design
- `flow/components/AdvancedSettings.vue` — 高级设置：撤销/标题/打印/重复审批处理
- `flow/components/IconColorPicker.vue` — 图标颜色选择器
- `flow/components/UserSelector.vue` — 用户多选组件
- `activiti/` — 工作流管理视图（任务/定义/历史）
- `workflow/` — 业务工作流视图（请假等）

**前端API（ruoyi-ui/src/api/）：**
- `flow/design.js` — 流程设计API（listDesign/getDesign/saveDesign/deployDesign/delDesign）
- `activiti/` — 工作流API接口定义
- `system/` — 系统管理API接口定义

**SQL脚本（sql/）：**
- `ruoyi-vue-activiti7.sql` — 主数据库schema（系统表+Activiti表+自定义工作流表）
- `act_flow_design.sql` — 流程设计表+菜单权限
- `act_flow_design_v2.sql` — V2迁移：新增9列+字典+菜单

**BPMN流程定义：**
- `ruoyi-backend/bpmn/leave.bpmn` — 请假审批流程（部门领导→HR→结束）
- `ruoyi-ui/ruoyi-bpmnjs/resources/newDiagram.bpmn` — 空白流程模板

### 关键发现

1. **Vue 2/3混合架构**：前端主框架Vue 2，流程设计器Vue 3，通过iframe+postMessage通信，设计器构建产物放`ruoyi-ui/public/lowflow/`

2. **40个API端点全部可用**：流程设计(11) + 任务管理(7) + 流程定义(9) + 流程发起(4) + 通知(5) + 看板(3) + 历史(1)，审计通过

3. **四Tab建模已完成**：基础设置+表单设计+流程设计+高级设置，7个Vue组件+SQL迁移+后端字段扩展

4. **代码去重已完成**：Node类统一由converter提供，ruoyi-activiti通过Maven依赖引用，删除23个重复Java文件

5. **安全加固**：JWT密钥环境变量注入、postMessage origin收紧、@PreAuthorize权限注解、UEL白名单+字段名正则校验、全局XSS过滤、Controller异常脱敏

6. **生产已部署**：https://www.masyun.site/oa/，Nginx反代，MySQL+Redis，PM2管理

---

## 前端2 分析结果

### 文件清单（ruoyi-framework + deploy + SQL + ruoyi-quartz + ruoyi-admin配置，共70文件）

**ruoyi-framework/aspectj（3文件）：**
- `DataScopeAspect.java` — 数据权限AOP切面，支持5种权限级别（全部/自定义/本部门/部门及以下/仅本人），非管理员自动拼SQL过滤
- `DataSourceAspect.java` — 多数据源切换AOP切面，方法级优先于类级，ThreadLocal管理
- `LogAspect.java` — 操作日志AOP切面，@Log注解驱动，异步记录请求参数/返回结果/异常

**ruoyi-framework/config（13文件）：**
- `ApplicationConfig.java` — 启用AOP代理+Mapper扫描
- `CaptchaConfig.java` — 验证码配置，普通验证码+数学验证码两种生成器
- `DruidConfig.java` — Druid连接池配置，主从数据源+监控页广告移除
- `FastJson2JsonRedisSerializer.java` — Redis FastJSON序列化（替代默认JDK序列化）
- `FilterConfig.java` — XSS过滤器+重复提交过滤器注册
- `KaptchaTextCreator.java` — 数学验证码文本生成（加减乘除运算）
- `MyBatisConfig.java` — MyBatis *通配符扫描包
- `RedisConfig.java` — Redis缓存配置，FastJSON序列化
- `ResourcesConfig.java` — 跨域CORS+静态资源+拦截器配置
- `SecurityConfig.java` — **[核心]** Spring Security安全配置，JWT+RBAC，定义认证规则
- `ServerConfig.java` — 获取完整请求路径
- `ThreadPoolConfig.java` — 任务线程池+定时任务线程池
- `DruidProperties.java` — Druid连接池属性封装

**ruoyi-framework/datasource（2文件）：**
- `DynamicDataSource.java` — 动态数据源，继承AbstractRoutingDataSource
- `DynamicDataSourceContextHolder.java` — ThreadLocal管理数据源切换

**ruoyi-framework/interceptor（2文件）：**
- `RepeatSubmitInterceptor.java` — 防重复提交拦截器抽象类
- `SameUrlDataInterceptor.java` — 基于Redis的10秒防重复提交实现

**ruoyi-framework/manager（3文件）：**
- `AsyncManager.java` — 异步任务管理器，定时线程池
- `ShutdownManager.java` — 应用关闭时确保后台线程停止
- `AsyncFactory.java` — 异步任务工厂，生成登录日志/操作日志记录任务

**ruoyi-framework/security（3文件）：**
- `JwtAuthenticationTokenFilter.java` — JWT认证过滤器：取token→解析用户→验证有效性→临近过期自动刷新→设SecurityContext
- `AuthenticationEntryPointImpl.java` — 未认证返回401 JSON
- `LogoutSuccessHandlerImpl.java` — 登出清缓存+记日志

**ruoyi-framework/web/domain/server（6文件）：**
- `Server.java` — 服务器信息综合类（CPU+内存+JVM+系统+磁盘）
- `Cpu.java` — CPU核心数+使用率
- `Jvm.java` — JVM内存+运行时信息
- `Mem.java` — 物理内存统计
- `Sys.java` — 主机名/IP/操作系统
- `SysFile.java` — 磁盘使用情况

**ruoyi-framework/web/exception（1文件）：**
- `GlobalExceptionHandler.java` — 全局异常处理器，统一JSON错误响应

**ruoyi-framework/web/service（5文件）：**
- `PermissionService.java` — 权限校验：hasPermi/hasRole/缺少权限处理
- `SysLoginService.java` — 登录验证+token生成+验证码校验
- `SysPermissionService.java` — 获取用户角色+菜单权限
- `TokenService.java` — Token生成/验证/刷新，JWT密钥从配置读取
- `UserDetailsServiceImpl.java` — Spring Security UserDetailsService实现

**deploy/（4文件）：**
- `application-prod.yml` — 生产配置：MySQL主从+Redis+Activiti禁用自动建表（database-schema-update:false）+华为OBS/Nginx存储（均enabled:false）。注意：JWT密钥环境变量配置在 `ruoyi-admin/src/main/resources/application.yml`（`secret: ${JWT_SECRET:...}`），不在本文件
- `nginx.conf` — **[核心]** 反向代理：`/oa/` → dist静态资源，`/prod-api/` → localhost:8080
- `ruoyi-lowflow.service` — Linux systemd服务配置，自动重启，JVM 128m-256m
- `test-report-multi-user-approval.md` — 多用户审批全链路测试报告，6项验收全部通过

**sql/根级（8文件）：**
- `README.md` — SQL导入顺序指南
- `act_flow_design.sql` — 流程设计基础表（编码/名称/JSON数据/图标颜色等）
- `act_flow_design_v2.sql` — V2迁移：新增9字段+流程分组字典+菜单
- `act_workflow_form_data.sql` — 流程表单数据表（存储发起时的表单控件值）
- `add_indexes.sql` — 索引优化（流程设计+表单数据查询）
- `fix_duplicate_routes.sql` — 删除重复流程设计菜单
- `fix_menu_icons_and_order.sql` — 修复菜单图标和排序
- `phase2_part2_menus.sql` — 注册流程发起/审批菜单+按钮权限
- `sys_notification.sql` — 站内信通知表（任务分配/抄送通知）

**sql/ruoyi-backend/（5文件）：**
- `ruoyi-vue-activiti7.sql` — 若依基础表结构（用户/角色/菜单/权限/字典等核心表）
- `wf_form_data.sql` — 表单结构化数据表（字段值+元数据）
- `wf_form_version.sql` — 表单版本快照表（版本历史）
- `wf_node_field_permission.sql` — 节点字段权限表（编辑/只读/隐藏）
- `wf_operation_log.sql` — 工作流操作日志（审批/转办等操作记录）

**ruoyi-quartz/（21文件，标准若依，无定制）：**
- `pom.xml` — 定时任务模块，排除c3p0
- `config/ScheduleConfig.java` — 集群模式+线程池
- `controller/SysJobController.java` — 任务CRUD+执行
- `controller/SysJobLogController.java` — 任务日志查询
- `domain/SysJob.java` — 任务实体（名称/Cron/执行策略等）
- `domain/SysJobLog.java` — 任务日志实体
- `mapper/SysJobMapper.java` + `SysJobLogMapper.java` — 数据访问
- `service/ISysJobService.java` + `ISysJobLogService.java` — 服务接口
- `service/impl/SysJobServiceImpl.java` + `SysJobLogServiceImpl.java` — 服务实现（启动时自动初始化任务）
- `task/RyTask.java` — 示例任务（多参数测试方法）
- `util/` 6个工具类 — AbstractQuartzJob/CronUtils/JobInvokeUtil/QuartzDisallowConcurrentExecution/QuartzJobExecution/ScheduleUtils
- `mapper/quartz/SysJobMapper.xml` + `SysJobLogMapper.xml` — MyBatis映射

**ruoyi-admin配置（7文件）：**
- `application.yml` — 主配置：端口8080+Activiti工作流+Token配置+PageHelper+Swagger+XSS
- `application-dev.yml` — 开发环境：日志级别+热部署开关
- `banner.txt` — ASCII启动横幅
- `logback.xml` — 日志配置：控制台+sys-info.log/sys-error.log/sys-user.log，保留60天
- `mybatis-config.xml` — MyBatis全局：缓存+自增主键+REUSE执行器+SLF4J日志
- `i18n/messages.properties` — 国际化消息（验证/权限错误提示）
- `SwaggerConfig.java` — Swagger API文档+Header Token认证

**补充文件（3文件）：**
- `ruoyi-backend/ry.sh` — Linux Jar包启动脚本（start/stop/restart/status）
- `ruoyi-activiti/XssCleanUtil.java` — XSS过滤：正则移除script标签+保留b/i/u/br/p/span
- `ruoyi-activiti/HistoryFormDataCoroller.java` — 历史表单数据控制器（**文件名拼写错误**：Coroller应为Controller），GET /historyFromData/ByInstanceId/{id}

### 关键发现

**1. SecurityConfig 安全配置（无需认证的URL白名单）：**
- `/login` + `/captchaImage` — 登录相关
- 静态资源 `*.html/css/js` — GET放行
- **`/processDefinition/**` + `/activitiHistory/**` — Activiti路径permitAll（潜在安全风险！）**
- `/profile/**` + `/common/download**` + `/common/download/resource**` — 文件下载（anonymous）
- `/swagger-ui.html` + `/swagger-resources/**` + `/webjars/**` + `/*/api-docs` — API文档（anonymous）
- `/druid/**` — Druid监控（anonymous）
- 其余所有请求需认证

**2. 潜在安全问题：**
- `/processDefinition/**` 和 `/activitiHistory/**` 设为permitAll意味着未登录用户也能访问流程定义和历史——需确认是否故意
- `HistoryFormDataCoroller.java` 文件名拼写错误（Coroller→Controller），但Java类名未确认是否也有拼写错误
- `修复Activiti7M4版本缺失字段问题.sql` 文件不存在（可能已删除或移动）

**3. 生产部署架构：**
- nginx反代：`/oa/`(静态) + `/prod-api/`(API→8080)
- systemd服务管理，JVM 128-256m
- MySQL主从+Redis+Activiti历史级别full
- 文件上传三路存储策略：华为OBS > Nginx目录 > 本地

**4. ruoyi-quartz 状态：**
- 完全标准若依代码，无任何定制
- **已被ruoyi-admin的pom.xml排除**（不打包进生产JAR），因为生产环境Quartz崩溃导致JVM退出
- 启动脚本ry.sh提供start/stop/restart/status操作

**5. JWT认证流程：**
- 登录 → SysLoginService验证 → TokenService生成JWT → 存Redis(token:login_tokens:uuid)
- 请求 → JwtAuthenticationTokenFilter从header取token → 解析验证 → 临近过期自动刷新(距过期<20分钟) → 设SecurityContext

**6. AOP切面三件套：**
- `@DataScope` → 按用户数据权限动态拼SQL WHERE条件
- `@DataSource` → 主从数据源切换（ThreadLocal）
- `@Log` → 异步记录操作日志（含请求参数和返回结果）

**7. 防重复提交：**
- 基于Redis，同一URL+相同参数10秒内拒绝
- SameUrlDataInterceptor实现，FilterConfig注册

## 前端3 分析结果

### 文件清单（ruoyi-common，共90文件，实读90文件）

**annotation（6文件）：**
- `DataScope.java` — 数据权限过滤注解，AOP拦截按部门/用户表别名过滤数据
- `DataSource.java` — 多数据源切换注解（MASTER/SLAVE），方法优先于类
- `Excel.java` — Excel字段映射注解，支持排序/日期格式/字典转换/BigDecimal精度/列宽高/下拉框/统计/导入导出方向
- `Excels.java` — Excel注解容器，一个字段对应多个Excel列（如SysUser.dept）
- `Log.java` — 操作日志记录注解，记录模块/业务类型/操作人类别/请求参数
- `RepeatSubmit.java` — 防表单重复提交注解（空注解，配合RepeatableFilter使用）

**config（3文件）：**
- `HuaWeiConfig.java` — **[非标准若依]** 华为云OBS对象存储配置（prefix="huawei"），含endPoint/AK/SK/bucketName，提供saveHuaWeiOBS上传方法。author: danny
- `NginxConfig.java` — **[非标准若依]** Nginx静态文件存储配置（prefix="nginx"），含enabled/path/url。author: danny
- `RuoYiConfig.java` — 标准若依核心配置（prefix="ruoyi"），项目名/版本/版权/演示开关/上传路径

**constant（5文件）：**
- `Constants.java` — 全局常量：字符集/Redis Key前缀(captcha/login_token/repeat_submit/sys_config/sys_dict)/JWT字段/资源映射前缀
- `GenConstants.java` — 代码生成常量：模板类型/数据库字段类型分类/HTML控件/Java类型/排除字段
- `HttpStatus.java` — HTTP状态码（200~501）
- `ScheduleConstants.java` — 定时任务常量：错过执行策略/任务状态枚举
- `UserConstants.java` — 用户常量：状态值/菜单类型(M/C/F)/外链标识/Layout组件

**core/controller（1文件）：**
- `BaseController.java` — Controller基类：日期绑定/PageHelper分页/分页响应/操作结果转换

**core/domain（4文件）：**
- `AjaxResult.java` — 统一API响应（继承HashMap），code/msg/data，success/error静态工厂
- `BaseEntity.java` — 实体基类：createBy/createTime/updateBy/updateTime/remark/beginTime/endTime/params
- `TreeEntity.java` — 树形实体基类（继承BaseEntity）：parentName/parentId/orderNum/ancestors/children
- `TreeSelect.java` — 前端树选择器VO：id/label/children，从SysDept/SysMenu构造

**core/domain/entity（6文件）：**
- `SysDept.java` — 部门实体（sys_dept），树形结构，含JSR303验证
- `SysDictData.java` — 字典数据（sys_dict_data），含@Excel注解
- `SysDictType.java` — 字典类型（sys_dict_type），含@Excel注解
- `SysMenu.java` — 菜单权限（sys_menu），含isCache字段，树形结构
- `SysRole.java` — 角色（sys_role），含数据范围(1~4)/菜单部门关联，isAdmin判断
- `SysUser.java` — 用户（sys_user），@Excel/@Excels注解，关联SysDept+SysRole，isAdmin判断

**core/domain/model（2文件）：**
- `LoginBody.java` — 登录请求体：username/password/code/uuid
- `LoginUser.java` — 登录用户信息（实现UserDetails），含token/登录IP/浏览器/OS/权限集合

**core/page（3文件）：**
- `PageDomain.java` — 分页参数：pageNum/pageSize/orderByColumn/isAsc
- `TableDataInfo.java` — 分页响应：total/rows/code/msg
- `TableSupport.java` — 从Servlet请求提取分页参数

**core/redis（1文件）：**
- `RedisCache.java` — Redis操作封装：String/List/Set/Hash/过期/key模式匹配

**core/text（3文件）：**
- `CharsetKit.java` — 字符集常量/转换
- `Convert.java` — 万能类型转换器，含全角半角转换和中文大写金额
- `StrFormatter.java` — {}占位符字符串格式化器

**enums（6文件）：**
- `BusinessStatus.java` — 业务状态：SUCCESS/FAIL
- `BusinessType.java` — 操作类型：INSERT/UPDATE/DELETE/GRANT/EXPORT/IMPORT/FORCE/GENCODE/CLEAN
- `DataSourceType.java` — 数据源：MASTER/SLAVE
- `HttpMethod.java` — HTTP方法：GET/HEAD/POST/PUT/PATCH/DELETE/OPTIONS/TRACE
- `OperatorType.java` — 操作人类别：OTHER/MANAGE/MOBILE
- `UserStatus.java` — 用户状态：OK/DISABLE/DELETED

**exception（4文件 + 子包9文件 = 13文件）：**
- `BaseException.java` — 基础异常（RuntimeException），module+code+args+i18n
- `CustomException.java` — 业务异常（RuntimeException），code+message
- `DemoModeException.java` — 演示模式异常
- `UtilException.java` — 工具类异常
- `file/FileException.java` — 文件异常基类（module="file"）
- `file/FileNameLengthLimitExceededException.java` — 文件名超长
- `file/FileSizeLimitExceededException.java` — 文件大小超限
- `file/InvalidExtensionException.java` — 扩展名校验异常 + 3子类(Image/Flash/Media)
- `job/TaskException.java` — 定时任务异常（checked），含Code枚举
- `user/CaptchaException.java` — 验证码错误
- `user/CaptchaExpireException.java` — 验证码过期
- `user/UserException.java` — 用户异常基类（module="user"）
- `user/UserPasswordNotMatchException.java` — 密码不匹配

**filter（4文件）：**
- `RepeatableFilter.java` — JSON请求体可重复读取过滤器
- `RepeatedlyRequestWrapper.java` — 可重复读取的Request包装器
- `XssFilter.java` — XSS过滤器，支持排除URL
- `XssHttpServletRequestWrapper.java` — XSS请求包装，参数值和JSON体HTML清洗

**utils（14文件 + 子包16文件 = 30文件）：**
- `Arith.java` — BigDecimal精确浮点运算
- `DateUtils.java` — 日期格式化/解析/时间差/服务器启动时间
- `DictUtils.java` — 字典Redis缓存读写/标签值互查/清空
- `ExceptionUtil.java` — 堆栈/根错误信息提取
- `LogUtils.java` — 日志消息块格式化
- `MessageUtils.java` — Spring i18n消息
- `SecurityUtils.java` — 安全工具：当前用户/BCrypt密码/管理员判断（含getNickName方法）
- `ServletUtils.java` — Servlet参数/request/response/Ajax判断
- `StringUtils.java` — 字符串工具（扩展commons-lang3），空判断/截取/格式化/驼峰下划线互转
- `Threads.java` — 线程sleep/优雅关闭线程池
- `VerifyCodeUtils.java` — 验证码图片生成（扭曲/干扰线/噪点）
- `bean/BeanUtils.java` — 属性复制/getter/setter方法获取
- `file/FileUploadUtils.java` — **[含定制]** 文件上传，三路存储策略分发：华为OBS > Nginx > 本地
- `file/FileUtils.java` — 文件字节输出/删除/文件名校验/下载名编码
- `file/MimeTypeUtils.java` — MIME类型常量（**[含定制]** DEFAULT_ALLOWED_EXTENSION增加了bpmn+bar）
- `html/EscapeUtil.java` — HTML转义/反转义/XSS清洗
- `html/HTMLFilter.java` — HTML标签过滤器（XSS防护）
- `http/HttpHelper.java` — 请求体读取
- `http/HttpUtils.java` — HTTP GET/POST/SSL POST
- `ip/AddressUtils.java` — IP归属查询（太平洋电脑网API）
- `ip/IpUtils.java` — 客户端IP获取/内网判断
- `poi/ExcelUtil.java` — Excel导入导出（大文件，注解驱动）
- `reflect/ReflectUtils.java` — 反射工具：getter/setter/字段读写/泛型类型
- `sign/Base64.java` — Base64编解码
- `sign/Md5Utils.java` — MD5哈希
- `spring/SpringUtils.java` — Spring上下文工具：Bean获取/AOP代理/环境配置
- `sql/SqlUtil.java` — orderBy SQL注入防护
- `uuid/IdUtils.java` — UUID生成（random/fast/simple）
- `uuid/UUID.java` — 自定义UUID实现（ThreadLocalRandom优化）

### 关键发现

**1. 自定义注解体系（5个注解，全部AOP驱动）：**
- `@DataScope` → 数据权限（按部门/用户过滤SQL）
- `@DataSource` → 多数据源切换（主/从）
- `@Excel`/`@Excels` → Excel字段映射（导入导出）
- `@Log` → 操作日志自动记录
- `@RepeatSubmit` → 防重复提交

**2. 异常体系（三层继承树）：**
```
RuntimeException
├── BaseException (module+code+i18n)
│   ├── FileException → FileNameLengthLimit / FileSizeLimit / InvalidExtension(3子类)
│   └── UserException → Captcha / CaptchaExpire / UserPasswordNotMatch
├── CustomException (业务异常)
├── DemoModeException / UtilException
Checked Exception
└── TaskException (定时任务，含Code枚举)
```

**3. 项目定制（非标准若依，author均为danny）：**
- **HuaWeiConfig** — 华为云OBS对象存储集成，prefix="huawei"，含saveHuaWeiOBS方法直接上传到华为云
- **NginxConfig** — Nginx文件存储配置，prefix="nginx"，支持将上传文件存储到Nginx可访问目录
- **FileUploadUtils.saveFile** — 改造为三路分发：`if(华为OBS启用)→OBS上传; else if(Nginx启用)→Nginx存储; else→本地存储`
- **MimeTypeUtils** — DEFAULT_ALLOWED_EXTENSION增加了`bpmn`和`bar`格式（支持Activiti工作流文件上传）
- **SecurityUtils** — 增加了`getNickName()`方法获取当前用户昵称

**4. 定制修改痕迹：**
- HuaWeiConfig/NginxConfig的author为"danny"（非"ruoyi"），import了华为OBS SDK（com.obs.services.ObsClient）
- NginxConfig中有未使用的华为OBS import（疑似从HuaWeiConfig复制后未清理）
- MimeTypeUtils末尾注释`//activiti`明确标注了新增bpmn/bar的原因

## 前端4 分析结果

### 文件清单（按目录分组，共60个文件）

**根目录配置（12文件）：**
- `.env` — 公共环境变量：VITE_PUBLIC_PATH=/、VITE_API_URL=/api
- `.env.development` — 开发环境：VITE_API_URL=/api
- `.env.production` — 生产环境：VITE_API_URL=/prod-api（对接若依后端Nginx代理前缀）
- `.env.test` — 测试环境：VITE_API_URL=/api
- `env.d.ts` — TypeScript环境类型声明（VITE_API_URL、VITE_PUBLIC_PATH）
- `index.html` — SPA入口HTML，挂载div#app
- `package.json` — Vue 3.4 + Element Plus 2.7 + Pinia + UnoCSS + vite-plugin-mock，构建产物base=/lowflow/
- `vite.config.ts` — Vite构建配置：base=/lowflow/，dev代理/api→localhost:8084，Element Plus按需导入+SCSS，UnoCSS，自动导入组件/类型，SVG图标，mock插件
- `unocss.config.ts` — UnoCSS预设+自定义快捷类（flex-center/flex-between/wh-full等）
- `tsconfig.json` — TS项目引用配置（app+node两个子配置）
- `tsconfig.app.json` — TS应用配置：@/*路径别名，包含src/和env.d.ts
- `tsconfig.node.json` — TS Node配置：ESNext模块，仅覆盖vite.config等构建文件

**src/main.ts** — 应用入口：创建Vue3+Pinia+Router实例，全局注册Element Plus图标，导入UnoCSS+全局样式+SVG sprite

**src/App.vue** — 根组件：Element Plus中文locale配置，mounted后弹出开发者求职通知（原作者）

**src/api/（4文件）：**
- `api/index.ts` — Axios封装类：从Cookie取若依Admin-Token做Bearer认证，baseURL从环境变量读取，拦截器统一错误通知，支持get/post/request/download
- `api/modules/model.ts` — 流程模型API：downloadXml调用远程demo.lowflow.vip下载BPMN（独立演示用，生产不用）
- `api/modules/role.ts` — 角色API：getList→/system/role/list（适配若依），getById通过列表筛选，返回{id,name}格式
- `api/modules/user.ts` — 用户API：getList→/system/user/list（适配若依），getByUsername→/system/user/getInfo，返回{id,username,name,avatar}

**src/components/AdvancedFilter/（4文件）：**
- `AdvancedFilter/type.ts` — 条件筛选类型定义：Condition(field/operator/value)、FilterRules(operator/conditions/groups)递归结构
- `AdvancedFilter/Operator.vue` — 运算符选择器：等于/不等于/包含/不包含
- `AdvancedFilter/Trigger.vue` — 筛选字段选择器，下拉选择表单字段
- `AdvancedFilter/index.vue` — 高级筛选主组件：支持AND/OR逻辑运算符切换，支持嵌套条件组（递归自身），每行=字段+运算符+值

**src/components/Render/（2文件）：**
- `Render/type.ts` — 表单字段类型定义：Field(id/type/label/name/value/readonly/required/hidden/props/children)
- `Render/index.tsx` — 动态表单渲染器（TSX）：根据Field.name动态resolveComponent，支持ElInput/ElInputNumber/ElSelect/ElRadio/ElCheckbox/UserSelector/RoleSelector，异步加载组件

**src/components/RoleSelector/（3文件）：**
- `RoleSelector/RolePicker.vue` — 角色选择弹窗：ElTree树形展示角色列表，支持搜索过滤+多选/单选，确认后emit值
- `RoleSelector/RoleTag.vue` — 角色标签：mount时通过getById获取角色名并显示
- `RoleSelector/index.vue` — 角色选择器入口：圆形按钮+RoleTag标签列表，点击打开RolePicker弹窗，支持多选/禁用

**src/components/SvgIcon/（2文件）：**
- `SvgIcon/index.scss` — SVG图标样式：1em尺寸，currentColor填充
- `SvgIcon/index.tsx` — SVG图标组件（TSX）：支持el:前缀用Element Plus图标，否则用SVG sprite，支持颜色/尺寸/类名自定义

**src/components/UserSelector/（3文件）：**
- `UserSelector/UserPicker.vue` — 用户选择弹窗：ElTree展示用户列表（扁平结构，每项leaf=true），支持搜索+多选/单选
- `UserSelector/UserTag.vue` — 用户标签：mount时通过getByUsername获取用户信息，显示头像+昵称
- `UserSelector/index.vue` — 用户选择器入口：圆形按钮+UserTag标签列表，点击打开UserPicker弹窗

**src/hooks/（1文件）：**
- `hooks/useDraggableScroll.ts` — 鼠标拖拽滚动hook：mousedown/move/up实现容器拖拽平移

**src/mock/（3文件）：**
- `mock/index.ts` — Mock入口：合并user+role模块
- `mock/role.ts` — 角色Mock数据：8个角色（项目经理/产品经理/各级开发等），/api/role/info和/api/role/list两个端点
- `mock/user.ts` — 用户Mock数据：8个用户（张三~郑十），/api/user/info和/api/user/list两个端点

**src/router/（1文件）：**
- `router/index.ts` — 路由配置：Hash模式，/→Home（独立演示），/embed→Embed（iframe嵌入模式）

**src/stores/（1文件）：**
- `stores/counter.ts` — Pinia计数器store（脚手架遗留，未被使用）

**src/styles/（4文件）：**
- `styles/index.scss` — 全局样式：Element Plus CSS变量覆盖（primary=#589ef8等），el-segmented分段器样式，抽屉/对话框响应式宽度，抽屉头部底部边框，body字体
- `styles/el-segmented.scss` — el-segmented分段器美化样式：将el-tabs渲染为分段选择器效果（active-bar覆盖为卡片背景）
- `styles/element/index.scss` — Element Plus SCSS变量覆盖：自定义primary等颜色，@forward覆盖Element Plus默认变量
- `styles/element/dark.scss` — 暗黑模式变量覆盖：primary=#589ef8

**src/typings/（3文件）：**
- `typings/auto-imports.d.ts` — 自动导入类型声明（unplugin-auto-import生成）：Vue/Vue Router全局API+Element Plus组件
- `typings/components.d.ts` — 组件类型声明（unplugin-vue-components生成）：所有自动注册的El组件+自定义组件
- `typings/index.d.ts` — 全局类型：Recordable<T> = Record<string, T>

**src/views/home/（1文件）：**
- `views/home/index.vue` — 独立演示主页：内置请假流程（4个表单字段：请假人UserSelector/天数InputNumber/事由Select/原因Input），支持暗黑模式切换、只读模式、转BPMN下载

**src/views/embed/（1文件）：**
- `views/embed/index.vue` — iframe嵌入模式入口：通过window.postMessage与父页面(Vue2若依主应用)双向通信，支持loadProcess/setReadOnly/getProcess/save/deploy/ready六种消息类型，Vue3 Proxy对象用JSON.parse(JSON.stringify)解决structured clone序列化问题

**src/views/flowDesign/（1文件）：**
- `views/flowDesign/index.vue` — 流程设计器核心组件：接收process/fields/readOnly props，递归渲染TreeNode，provide('flowDesign',{readOnly,fields,nodesError})注入全局状态，缩放控制(50%-170%)，节点CRUD操作（addNode/delNode/addCondition/addExclusive等），validate()校验所有节点错误，鼠标拖拽滚动，点击节点打开右侧Panel抽屉

**src/views/flowDesign/nodes/（14文件）：**
- `nodes/type.ts` — 节点类型体系定义（详见关键发现）
- `nodes/Node.vue` — 通用节点壳：彩色头部+删除按钮+可编辑标题(click-to-edit)+错误提示+底部Add按钮，v-bind(color)动态头部渐变色
- `nodes/Add.vue` — 添加节点弹出菜单：6种节点类型（审批人/抄送人/互斥分支/计时等待/消息通知/服务节点），Popover+图标网格
- `nodes/StartNode.vue` — 发起人节点：紫色图标，校验下节点不能直接是end
- `nodes/EndNode.vue` — 结束节点：灰色圆形+胶囊形，无删除按钮
- `nodes/ApprovalNode.vue` — 审批节点：橙色渐变头部，根据assigneeType渲染审批人描述，校验审批人是否为空
- `nodes/CcNode.vue` — 抄送节点：蓝色头部，assigneeType逻辑同ApprovalNode，校验抄送对象
- `nodes/ConditionNode.vue` — 条件分支节点：绿色图标，显示条件数量或默认分支提示，校验条件是否设置+分支下是否有节点
- `nodes/ExclusiveNode.vue` — 互斥网关包装器：渲染GatewayNode+添加条件按钮
- `nodes/GatewayNode.vue` — 网关布局：flex横向排列分支，CSS绘制U型连接线，左右箭头按钮移动分支顺序
- `nodes/NotifyNode.vue` — 通知节点：绿色头部，assignee逻辑+额外校验通知类型/主题/内容
- `nodes/ServiceNode.vue` — 服务节点：黄色头部，校验执行类型和执行值
- `nodes/TimerNode.vue` — 计时等待节点：粉色头部，显示等待时长（秒/分/时/天/周/月）或等待至指定时间
- `nodes/TreeNode.vue` — 节点递归渲染器：根据node.type动态选择对应组件（9种），递归渲染node.next链表

**src/views/flowDesign/panels/（12文件）：**
- `panels/index.vue` — 面板入口：ElDrawer抽屉(35%宽度)，根据activeData.type动态选择对应Panel组件，支持节点名称编辑
- `panels/StartPanel.vue` — 发起人面板：两个Tab（基础设置=执行监听器 + 表单权限=只读/必填/隐藏三列互斥表格）
- `panels/EndPanel.vue` — 结束节点面板：仅配置执行监听器
- `panels/ApprovalPanel.vue` — 审批面板（最复杂）：三个Tab（审批人+多人审批方式+空处理+任务监听器，表单权限，操作权限7项开关）
- `panels/AssigneePanel.vue` — 审批对象通用面板（被Approval/Cc/Notify复用）：8种assigneeType单选，动态显示对应配置控件
- `panels/CcPanel.vue` — 抄送面板：两个Tab（抄送人=AssigneePanel，表单权限=只读/隐藏两列）
- `panels/ConditionPanel.vue` — 条件面板：嵌入AdvancedFilter组件，筛选字段=[发起人]+表单字段
- `panels/TimerPanel.vue` — 计时面板：等待方式(固定时长/固定时间)，时长=数字+单位选择(PT%sS~P%sM)
- `panels/NotifyPanel.vue` — 通知面板：AssigneePanel+通知类型多选(站内/邮件/短信/企微/钉钉/飞书)+主题+内容
- `panels/ServicePanel.vue` — 服务面板：执行类型(class/expression/delegateExpression)+执行值
- `panels/ExecutionListeners.vue` — 执行监听器配置：嵌套Drawer，事件(start/end/take)+类型+实现值
- `panels/TaskListeners.vue` — 任务监听器配置（仅审批节点）：事件(create/assignment/complete/delete)+类型+实现值

### 关键发现

#### 1. 节点类型体系（9种节点，完整的类型继承链）

```
FlowNode (基类: id/pid/name/type/executionListeners/next)
├── StartNode (+formProperties[])           — 发起人节点
├── EndNode                                  — 结束节点
├── AssigneeNode (+assigneeType/users/roles/leader/orgLeader/choice/formUser/formRole)
│   ├── ApprovalNode (+multi/nobody/multiPercent/nobodyUsers/formProperties/operations/taskListeners)
│   ├── CcNode (+formProperties[])
│   └── NotifyNode (+types[]/subject/content)
├── ServiceNode (+implementationType/implementation)
├── TimerNode (+waitType/unit/duration/timeDate)
├── ConditionNode (+def/conditions:FilterRules)  — 互斥网关的分支
└── BranchNode (+branches:FlowNode[])
    └── ExclusiveNode (branches:ConditionNode[])  — 互斥网关
```

数据结构为**单向链表**（node.next指向下一个节点），ExclusiveNode内branches数组实现**分支并行**，每个ConditionNode自身又是一条链表。

#### 2. 节点渲染与配置对照表

| 节点类型 | 渲染组件 | 图标 | 头部色 | 可配置面板 |
|---------|---------|------|--------|-----------|
| start | StartNode.vue | el:List | #8c7cf3紫 | 执行监听器 + 表单权限 |
| end | EndNode.vue | — | 灰色 | 执行监听器 |
| approval | ApprovalNode.vue | el:Stamp | 橙色渐变 | 审批人+多人方式+空处理+任务监听器 + 表单权限 + 操作权限(7项) |
| cc | CcNode.vue | el:Promotion | #3296fa蓝 | 抄送对象 + 表单权限 |
| timer | TimerNode.vue | el:Timer | #E872B7粉 | 等待方式(时长/定时) |
| notify | NotifyNode.vue | el:BellFilled | #95d475绿 | 通知对象 + 通知类型(6种) + 主题+内容 |
| service | ServiceNode.vue | el:Tools | #ffc107黄 | 执行类型+执行值 |
| exclusive | ExclusiveNode.vue | el:Share | 绿色 | — (自动渲染GatewayNode+条件分支) |
| condition | ConditionNode.vue | el:Share | 绿色 | AdvancedFilter条件配置 |

#### 3. 面板与节点交互机制

- **全局provide/inject**：flowDesign/index.vue通过`provide('flowDesign', {readOnly, fields, nodesError})`注入，所有子节点和面板通过inject消费
- **事件冒泡链**：TreeNode递归组件emit addNode/delNode/activeNode，逐层上传至flowDesign/index.vue统一处理
- **节点CRUD**：addNode根据type分派到addApproval/addCc/addExclusive/addTimer/addNotify/addService，每个函数创建完整默认数据的节点并插入链表；delNode递归查找pid重建链表引用，分支≤2时自动删除整个网关
- **实时校验**：每个节点Vue组件内watchEffect实时检查配置完整性，错误写入nodesError对象，Node.vue头部显示红色阴影+警告图标tooltip
- **validate()暴露**：flowDesign/index.vue通过defineExpose暴露validate方法，供外部调用检查流程完整性

#### 4. embed模式（iframe嵌入）通信协议

Vue2若依主应用通过iframe加载lowflow-design的embed页面，通信协议：

```
父→子 (postMessage):
  loadProcess  {process, fields, readOnly}  — 初始化加载流程数据
  setReadOnly  boolean                      — 动态切换只读
  getProcess   — 请求当前流程数据

子→父 (postMessage):
  ready        {}          — 设计器加载完成（onMounted时发送）
  save         {process, fields} — 用户点保存按钮
  deploy       {process, fields} — 用户点部署按钮
  processData  {process, fields} — 响应getProcess
```

关键细节：
- origin校验：`event.origin !== window.location.origin` 拒绝跨域消息
- Proxy序列化：Vue3的Proxy对象无法被structured clone，用`JSON.parse(JSON.stringify())`转纯对象
- 父页面FlowDesignTab.vue负责loadProcess/getProcess/save/deploy的发送和接收

#### 5. API层对接后端方式

- **Token透传**：从Cookie读取`Admin-Token`（若依的JWT token），附加为`Authorization: Bearer xxx`
- **接口适配**：角色/用户API调用若依标准接口`/system/role/list`和`/system/user/list`，做数据格式转换（roleId→id, roleName→name等）
- **独立演示模式**：model.ts的downloadXml调用远程demo.lowflow.vip（仅Home页面使用），embed模式不走这个
- **mock数据**：仅dev模式启用，8角色+8用户的硬编码数据，用于独立演示

#### 6. AssigneePanel审批对象体系（被3种节点复用）

8种assigneeType，每种配置不同的控件：
- `user` → UserSelector多选
- `role` → RoleSelector多选
- `choice` → 单选/多选开关
- `self` → 无额外配置
- `leader` → 1-11级上级下拉
- `orgLeader` → 1-11级主管下拉
- `formUser` → 从表单UserSelector字段中选择
- `formRole` → 从表单RoleSelector字段中选择
- `autoRefuse`（仅审批节点）→ 自动拒绝

#### 7. 表单权限控制

StartNode、ApprovalNode、CcNode都支持表单字段权限：
- **只读(readonly)**、**必填(required)**、**隐藏(hidden)** 三态互斥
- 支持全列勾选（allReadonly/allRequired/allHidden）
- watchEffect自动同步fields变化到formProperties，保留已配置的权限状态

#### 8. 监听器体系

- **执行监听器(ExecutionListeners)**：可用于StartNode和EndNode，事件类型start/end/take
- **任务监听器(TaskListeners)**：仅用于ApprovalNode，事件类型create/assignment/complete/delete
- 每个监听器配置：事件+实现类型(class/expression/delegateExpression)+实现值
- 数据存储在node.executionListeners[]和node.taskListeners[]

## 前端5 分析结果

### 文件清单

**store/（Vuex状态管理，6个文件）**
- `store/index.js` — Vuex入口，注册app/user/tagsView/permission/settings五个模块+全局getters
- `store/getters.js` — 全局计算属性：sidebar/size/device/token/avatar/name/nickName/roles/permissions/permission_routes
- `store/modules/app.js` — 侧边栏开关状态、设备类型、UI尺寸（均存Cookies持久化）
- `store/modules/user.js` — 用户认证：Login/GetInfo/LogOut/FedLogOut，管理token/name/nickName/avatar/roles/permissions
- `store/modules/permission.js` — 动态路由：从后端getRouters()获取JSON→filterAsyncRouter转换为组件对象→router.addRoutes
- `store/modules/settings.js` — 布局设置：theme/tagsView/fixedHeader/sidebarLogo（从settings.js读默认值）
- `store/modules/tagsView.js` — 标签页导航：visitedViews(已访问)/cachedViews(keep-alive缓存)，增删改查全套

**utils/（工具函数，11个文件）**
- `utils/auth.js` — Token管理：基于js-cookie存取Admin-Token
- `utils/request.js` — Axios封装：JWT Bearer注入请求头、401弹窗重新登录、500错误提示、网络异常中文提示
- `utils/ruoyi.js` — 若依通用方法：parseTime/resetForm/addDateRange/selectDictLabel/handleTree/download
- `utils/index.js` — 基础工具集：formatDate/formatTime/debounce/deepClone/hasClass+addClass+removeClass/beautifierConf等
- `utils/permission.js` — 权限检查：checkPermi(字符串权限)和checkRole(角色权限)，用于JS逻辑判断
- `utils/validate.js` — 校验函数：isExternal/validUsername/validURL/validEmail/isString/isArray等
- `utils/jsencrypt.js` — RSA加解密：硬编码公私钥对，用于密码加密传输
- `utils/scroll-to.js` — 平滑滚动动画：二次缓动函数+requestAnimationFrame
- `utils/zipdownload.js` — ZIP文件下载：Blob响应解析+Content-Disposition文件名提取
- `utils/errorCode.js` — HTTP错误码中文映射：401/403/404/default

**utils/generator/（表单代码生成器，7个文件）**【标准若依代码】
- `utils/generator/config.js` — 表单组件配置元数据：inputComponents(4种)/selectComponents(13种)/layoutComponents(2种)/formConf/trigger
- `utils/generator/html.js` — 表单JSON→Vue template字符串：支持17种el-*组件的HTML代码生成
- `utils/generator/js.js` — 表单JSON→Vue script字符串：生成data/rules/options/methods完整逻辑
- `utils/generator/css.js` — 表单JSON→CSS样式：el-rate/el-upload额外样式
- `utils/generator/render.js` — 表单设计器运行时渲染器：render函数动态创建el-*组件（设计器内部用）
- `utils/generator/drawingDefalut.js` — 表单设计器默认画布：一个手机号字段模板
- `utils/generator/icon.json` — Element UI图标名称列表（用于图标选择器）

**directive/（自定义指令，3个文件）**
- `directive/permission/index.js` — 指令注册入口：v-hasRole + v-hasPermi
- `directive/permission/hasPermi.js` — v-hasPermi：比对permissions数组，无权限则removeChild移除DOM
- `directive/permission/hasRole.js` — v-hasRole：比对roles数组，admin超级权限，无权限则removeChild

**layout/（主布局框架，12个文件）**
- `layout/index.vue` — 主布局骨架：sidebar+navbar+tagsView+appMain+rightPanel，响应式device判断
- `layout/components/index.js` — 布局组件导出：AppMain/Navbar/Settings/Sidebar/TagsView
- `layout/components/AppMain.vue` — 主内容区：keep-alive + cachedViews + fade-transform过渡动画
- `layout/components/Navbar.vue` — 顶部导航栏：hamburger+breadcrumb+search+screenfull+sizeSelect+**notificationBell**+avatar下拉
- `layout/components/NotificationBell.vue` — **【项目自定义】** 站内通知铃铛：60秒轮询/el-popover通知列表/标记已读/全部已读
- `layout/components/Settings/index.vue` — 布局设置面板：主题色+TagsView开关+固定Header+显示Logo
- `layout/components/Sidebar/index.vue` — 侧边栏：el-menu + SidebarItem递归渲染 + theme动态active颜色
- `layout/components/Sidebar/SidebarItem.vue` — 菜单项递归组件：单子项直接显示/多子项el-submenu嵌套
- `layout/components/Sidebar/Item.vue` — 菜单图标+文字渲染（functional组件，JSX）
- `layout/components/Sidebar/Link.vue` — 链接组件：外部<a target=_blank>，内部router-link
- `layout/components/Sidebar/Logo.vue` — 侧边栏Logo：展开/折叠两种状态，使用logo.png
- `layout/components/Sidebar/FixiOSBug.js` — iOS Safari修复：mobile设备下禁用mouseLeave
- `layout/components/TagsView/index.vue` — 标签页导航栏：右键菜单(刷新/关闭当前/关闭其他/关闭所有)/active标签主题色
- `layout/components/TagsView/ScrollPane.vue` — 标签页滚动容器：鼠标滚轮横向滚动+自动定位active标签
- `layout/mixin/ResizeHandler.js` — 响应式mixin：监听resize，<992px判定mobile并自动收起sidebar

**components/（全局组件，17个文件）**
- `components/FormRenderer/index.vue` — **【项目自定义核心组件】** 动态表单渲染器：解析formJson→el-form，支持15+种字段、容器(el-row/el-collapse/el-card)、字段权限、条件显隐(visibleOn)、type→tag映射
- `components/Pagination/index.vue` — 分页封装：.sync双向绑定page/limit，自动滚动到顶部
- `components/RightToolbar/index.vue` — **【项目自定义】** 表格工具栏：搜索显隐切换+刷新按钮
- `components/Editor/index.vue` — 富文本编辑器：Quill.js封装，工具栏完整
- `components/Breadcrumb/index.vue` — 面包屑导航：从$route.matched提取层级，首页兜底
- `components/HeaderSearch/index.vue` — 顶栏搜索：Fuse.js模糊搜索路由，展开式el-select
- `components/RightPanel/index.vue` — 右侧设置面板容器：slot+点击外部关闭
- `components/SvgIcon/index.vue` — SVG图标：支持本地svg和外部URL
- `components/ThemePicker/index.vue` — 主题色选择器：动态替换element-ui CSS变量
- `components/Hamburger/index.vue` — 汉堡菜单按钮：SVG三横线，toggle侧边栏
- `components/Screenfull/index.vue` — 全屏切换：screenfull.js库封装
- `components/SizeSelect/index.vue` — UI尺寸选择：default/medium/small/mini
- `components/IconSelect/index.vue` — SVG图标选择器：搜索+网格展示
- `components/IconSelect/requireIcons.js` — 自动加载src/assets/icons/svg/下所有SVG文件名
- `components/PanThumb/index.vue` — 个人头像缩略图：hover旋转动画
- `components/RuoYi/Doc/index.vue` — 若依文档链接按钮
- `components/RuoYi/Git/index.vue` — 若依Gitee链接按钮

**assets/styles/（样式文件，8个文件）**
- `assets/styles/element-variables.scss` — **【项目自定义】** 主题色覆盖：#1890ff(Ant Design蓝)/#52c41a/#faad14/#ff4d4f/圆角6px
- `assets/styles/variables.scss` — 布局SCSS变量：sidebar #1d2b3a/宽200px/active #1890ff，:export给JS
- `assets/styles/ruoyi.scss` — **【项目自定义】** 全局UI美化：圆角8px/6px+Ant Design配色+focus阴影
- `assets/styles/index.scss` — 全局样式入口：导入所有子样式+基础工具类
- `assets/styles/sidebar.scss` — 侧边栏布局：展开/折叠/移动端三种状态
- `assets/styles/element-ui.scss` — Element UI样式补丁
- `assets/styles/btn.scss` — 彩色按钮mixin+pan-btn动画按钮
- `assets/styles/mixin.scss` — SCSS mixin：clearfix/scrollBar/relative/pct/triangle
- `assets/styles/transition.scss` — 过渡动画：fade/fade-transform/breadcrumb
- `assets/icons/index.js` — SVG图标全局注册：require.context批量加载+SvgIcon注册

**build配置（5个文件）**
- `vue.config.js` — **【项目自定义】** publicPath生产'/oa/'、dev-api代理localhost:8080、svg-sprite-loader、elementUI单独分包
- `babel.config.js` — Babel：@vue/cli-preset + 开发环境dynamic-import-node加速热更新
- `.env.development` — VUE_APP_BASE_API='/dev-api'
- `.env.production` — VUE_APP_BASE_API='/prod-api'
- `.env.staging` — VUE_APP_BASE_API='/stage-api'

**入口文件（4个文件）**
- `main.js` — Vue入口：Element UI注册、全局方法(8个)+组件(Pagination/RightToolbar)、权限指令
- `permission.js` — 路由守卫：有token→首次GetInfo+GenerateRoutes→放行；无token→白名单放行或跳login
- `settings.js` — 默认设置：title/tagsView/fixedHeader/sidebarLogo
- `App.vue` — 根组件：仅`<router-view />`

### 关键发现

1. **Vuex store数据流**
   - `app` → UI状态：sidebar开闭(Cookie持久化)、device设备类型、size组件尺寸
   - `user` → 认证信息：token(Cookie)、roles角色数组、permissions权限字符串数组、name/nickName/avatar
   - `permission` → 动态路由：routes=常量路由+动态路由，通过getRouters API获取JSON→filterAsyncRouter转换
   - `settings` → 布局配置：theme/tagsView/fixedHeader/sidebarLogo
   - `tagsView` → 标签导航：visitedViews+cashedViews，affix标签固定不删

2. **request.js拦截器配置**
   - 请求拦截：自动注入`Authorization: Bearer {token}`，可`isToken: false`跳过
   - 响应拦截：业务码判断(200成功/401弹窗重登/500错误提示/其他Notification)+网络异常中文提示
   - 基础：baseURL环境变量、10秒超时、Content-Type JSON

3. **FormRenderer — 项目自定义核心组件**
   - 接收formJson+formData+mode(fill/readonly)+fieldPermissions
   - 内嵌FieldRenderer（render函数组件）：15+种el-*组件 + flow-*高级组件(占位待实现)
   - 字段权限：fieldPermissions={field101:'hidden', field102:'readonly'}
   - 条件显隐：visibleOn={field, op, value} 支持eq/neq/contains/empty/notEmpty
   - type→tag自动映射、容器组件(el-row/el-collapse/el-card)、上传对接/common/upload

4. **NotificationBell — 项目自定义（非标准若依）**
   - 调用@/api/activiti/notification的4个API，60秒轮询未读数
   - el-popover通知列表+标记已读/全部已读
   - 集成在Navbar右侧（搜索/全屏/尺寸 之后，头像之前）

5. **generator目录 — 若依表单代码生成器**
   - 设计器配套：用户拖拽组件→generator把JSON转为完整Vue SFC代码(template+script+style)
   - config.js(19种组件配置)、html.js(模板生成)、js.js(逻辑生成)、css.js(样式生成)、render.js(设计器预览)

6. **permission.js路由守卫**
   - 白名单：['/login', '/auth-redirect', '/bind', '/register']
   - 有token+首次进入→GetInfo→GenerateRoutes(后端动态路由)→router.addRoutes→hack
   - GenerateRoutes不传roles参数，完全依赖后端（注释掉了旧的hasPermission静态判断）

7. **标准若依 vs 项目自定义**
   - **项目新增**：NotificationBell.vue(站内通知)、FormRenderer/index.vue(动态表单渲染)、RightToolbar/index.vue(表格工具栏)
   - **项目修改**：Navbar.vue(+NotificationBell+首字母头像)、element-variables.scss(主题色#1890ff)、ruoyi.scss(Ant Design风格美化)、vue.config.js(publicPath='/oa/')、user.js(+nickName)、permission.js(纯后端路由)、TagsView(active用theme色)、ScrollPane(/deep/→::v-deep)
   - **其余全部标准若依代码**

## 前端6 分析结果

### 文件清单

**docs/ 主文档（14文件）：**
- `docs/01-architecture.md` — 系统架构设计文档，描述Vue 2/3混合iframe架构、若依+Activiti 7集成、JWT+Redis认证体系
- `docs/02-data-flow.md` — 数据流转文档，记录流程保存/发布/审批的完整数据链路、JSON→BPMN转换映射、postMessage通信机制
- `docs/03-module-flow-designer.md` — 流程设计器模块详解，9种节点类型、TypeScript+Element Plus、高级字段实现率53%
- `docs/04-module-form-designer.md` — 表单设计器模块详解，三栏拖拽、30种字段清理后保留19种、vuedraggable+JSX渲染
- `docs/05-module-workflow.md` — 工作流引擎模块，基于Activiti 7.1.0.M6，含请假业务流示例，记录FlowDesignController无权限注解等已知问题
- `docs/06-deployment.md` — 部署指南，JDK8/MySQL5.7+/Redis3.0+/Node16+，默认账号admin/admin123
- `docs/07-bug-fix-record.md` — Bug修复记录，BF-001~BF-014共14项全部已修复，含PostMessage序列化/ProcessModel字段补全/条件表达式注入防护
- `docs/08-tech-debt.md` — 技术债评估，14项总债务，P0已清零，P1剩余3项（UEL注入/任务并发/文件上传安全），P2有5项，P3有3项
- `docs/09-security-audit.md` — 安全审计报告，5高危+7中危+6低危，OWASP Top 10覆盖，JWT硬编码/API无权限/Activiti自动建表为高危项
- `docs/10-feature-matrix.md` — 功能完整度矩阵，总体约85%，流程设计器90%/表单设计器70%/任务审批90%，移动端仅10%
- `docs/11-delivery-assessment.md` — 交付评估，功能完整度82/100、生产就绪度65/100，6项阻断项已修4项，剩默认密码和Redis密码
- `docs/12-next-steps.md` — 优化路线图四阶段：安全加固(1-2天)→核心Bug修复(2-3天)→功能完善(1周)→商业增强(2-3周)
- `docs/13-delivery-checklist.md` — 交付清单，必须项+能力补全+工程质量三类，退回/驳回/通知/审批意见/监控看板/转办委派均已标记完成
- `docs/14-audit-report.md` — 项目审计报告，API 25/25全通、P0安全5/5已修、总评82/100，文档准确性CLAUDE.md 90%、tech-debt.md 70%

**docs/archive/ 归档提示词（8文件）：**
- `docs/archive/NEXT_AI_PROMPT.md` — 四Tab页面开发需求提示词，含表单设计器集成方案建议（form-making/Avue等）
- `docs/archive/PROJECT_SUMMARY.md` — 项目深度分析报告，功能完成度约70%、生产就绪度差，记录JWT硬编码/postMessage跨域等安全风险
- `docs/archive/PROMPT_DEVELOPER_3.md` — 开发者3任务提示词：修复排他网关多end节点NPE+补充NotifyDelegate，含部署验证步骤
- `docs/archive/PROMPT_FLOW_DESIGN.md` — 流程设计模块完善提示词，记录四Tab骨架搭建后的阻断级问题（表单体验/iframe通信/保存未对齐）
- `docs/archive/PROMPT_FLOW_DESIGN_FIX.md` — 部署Bug修复提示词，3个核心Bug（iframe deploy回传/发布前未保存/BPMN转换失败）的根因和方案
- `docs/archive/PROMPT_MANAGER_4.md` — 总管4调度提示词，线上Ubuntu部署、9种节点/19种字段/审批通过驳回退回转办，P0安全5/5全修
- `docs/archive/PROMPT_PROJECT_SUMMARY.md` — 项目分析提示词模板，定义6维度（架构/模块/Bug/质量/功能/交付）分析框架
- `docs/archive/README.md` — 归档说明，此目录为历史快照，当前状态请看根目录CLAUDE.md和docs/文档

**docs/ 其他文档（3文件）：**
- `docs/deploy-pitfalls.md` — 生产部署踩坑记录：Quartz崩溃→JVM退出→端口残留→PM2重启循环的根因链和解决方案（排除quartz/解压JAR/-cp启动/清理端口）
- `docs/developer14-handoff-v2.md` — 开发者14第二轮接续文档，表单版本快照/字段权限/结构化存储/操作日志/乐观锁/条件显隐/文件上传已完成，4张新表wf_form_data/wf_operation_log/wf_form_version/wf_node_field_permission
- `docs/developer14-handoff.md` — 开发者14第一轮接续文档，表单版本快照后端完成，字段权限前端未做，Quartz启动报错需清理QRTZ表

**ruoyi-generator/ Java源码（14文件）：**
- `pom.xml` — 代码生成模块Maven依赖，引入Velocity模板引擎和ruoyi-common通用包
- `config/GenConfig.java` — 代码生成配置类，管理作者/包路径/表前缀/自动去除前缀等参数
- `controller/GenController.java` — 代码生成REST接口，提供表列表/导入/预览/批量生成下载功能
- `domain/GenTable.java` — 业务表实体类，包含表基本信息和树结构配置（tplCategory区分普通/树形/主从模板）
- `domain/GenTableColumn.java` — 业务表字段实体类，包含Java类型/UI控件类型/查询配置等属性
- `mapper/GenTableColumnMapper.java` — 字段Mapper接口，负责字段CRUD
- `mapper/GenTableMapper.java` — 表Mapper接口，负责表查询和导入（从information_schema获取数据库表信息）
- `service/GenTableColumnServiceImpl.java` — 字段服务实现类
- `service/GenTableServiceImpl.java` — 核心业务实现，含代码预览/生成/数据库同步synchDb等主要功能
- `service/IGenTableColumnService.java` — 字段服务接口
- `service/IGenTableService.java` — 代码生成服务接口
- `util/GenUtils.java` — 生成工具类，表名转类名/字段类型映射/包名处理
- `util/VelocityInitializer.java` — Velocity引擎初始化，配置模板加载路径和UTF-8编码
- `util/VelocityUtils.java` — 模板处理工具，设置模板变量、生成文件路径、根据tplCategory选择模板集合

**ruoyi-generator/ 资源文件（13文件）：**
- `generator.yml` — 代码生成配置文件，作者ruoyi/包路径com.ruoyi.system/表前缀sys_
- `mapper/generator/GenTableColumnMapper.xml` — 字段MyBatis映射，含从information_schema查询字段信息的SQL
- `mapper/generator/GenTableMapper.xml` — 表MyBatis映射，含数据库表列表查询和生成器表管理SQL
- `vm/java/controller.java.vm` — Velocity模板：生成Spring Boot REST Controller，完整CRUD操作代码
- `vm/java/domain.java.vm` — Velocity模板：生成实体类，字段/属性/@Excel注解
- `vm/java/mapper.java.vm` — Velocity模板：生成MyBatis Mapper接口
- `vm/java/service.java.vm` — Velocity模板：生成Service接口
- `vm/java/serviceImpl.java.vm` — Velocity模板：生成Service实现类，含时间自动填充
- `vm/js/api.js.vm` — Velocity模板：生成前端API请求函数（Axios HTTP调用封装）
- `vm/sql/sql.vm` — Velocity模板：生成菜单和按钮权限SQL
- `vm/vue/index-tree.vue.vm` — Velocity模板：生成树形结构Vue组件（支持层级展示和选择）
- `vm/vue/index.vue.vm` — Velocity模板：生成标准CRUD列表页面Vue组件（含分页/搜索/表单）
- `vm/xml/mapper.xml.vm` — Velocity模板：生成MyBatis XML映射（动态SQL查询/插入/更新/删除）

**ruoyi-ui/ 监控视图（7文件）：**
- `monitor/druid/index.vue` — iframe嵌入Druid监控控制台
- `monitor/job/index.vue` — 定时任务管理，调度/状态控制/Cron表达式配置
- `monitor/job/log.vue` — 定时任务执行日志，查询/删除/导出
- `monitor/logininfor/index.vue` — 登录日志表格，记录状态/地点/浏览器
- `monitor/online/index.vue` — 在线用户列表，支持强退
- `monitor/operlog/index.vue` — 操作日志，条件查询和导出
- `monitor/server/index.vue` — 服务器实时监控，CPU/内存/磁盘/JVM

**ruoyi-ui/ 系统管理视图（14文件）：**
- `system/config/index.vue` — 系统参数配置，增删改查+缓存清理
- `system/dept/index.vue` — 部门树形管理，层级展示和权限控制
- `system/dict/data.vue` — 字典数据管理，按类型管理数据项
- `system/dict/index.vue` — 字典类型管理，类型配置+缓存清理
- `system/log/index.vue` — 空路由组件，仅用于路由跳转
- `system/menu/index.vue` — 菜单管理，树形结构+图标选择
- `system/notice/index.vue` — 公告管理，富文本编辑+状态控制
- `system/post/index.vue` — 岗位管理，标准CRUD
- `system/role/index.vue` — 角色管理，含菜单权限分配和数据权限配置
- `system/user/index.vue` — 用户管理核心组件，部门筛选/导入导出/密码重置
- `system/user/profile/index.vue` — 个人中心，信息展示和功能切换
- `system/user/profile/resetPwd.vue` — 修改密码，新旧密码验证
- `system/user/profile/userAvatar.vue` — 头像上传，图片裁剪和预览
- `system/user/profile/userInfo.vue` — 基本信息编辑，手机/邮箱/性别

**ruoyi-ui/ 工具视图（12文件）：**
- `tool/build/CodeTypeDialog.vue` — 代码类型选择对话框（页面/弹窗）
- `tool/build/DraggableItem.vue` — 可拖拽表单项，vuedraggable实现复制/删除
- `tool/build/IconsDialog.vue` — Element UI图标选择对话框，带搜索
- `tool/build/RightPanel.vue` — 右侧属性面板，组件属性/表单属性两个Tab
- `tool/build/TreeNodeDialog.vue` — 树节点对话框，支持数据类型配置
- `tool/build/index.vue` — 表单设计器主界面，左组件库+中画布+右配置面板
- `tool/gen/basicInfoForm.vue` — 代码生成基本信息表单（表名/描述/实体类）
- `tool/gen/editTable.vue` — 表字段编辑（Java类型/显示类型/查询方式）
- `tool/gen/genInfoForm.vue` — 代码生成参数配置（模板/包路径/模块名）
- `tool/gen/importTable.vue` — 数据库表导入，搜索选择导入
- `tool/gen/index.vue` — 代码生成器主界面，表列表/生成代码/编辑/同步
- `tool/swagger/index.vue` — Swagger API文档iframe展示

**ruoyi-ui/ 页面+图表+工作流视图（17文件）：**
- `index.vue` — 系统主页面，统计图表和数据面板
- `login.vue` — 登录页，用户名/密码/验证码/记住密码
- `redirect.vue` — 路由重定向组件
- `error/401.vue` — 401无权限错误页
- `error/404.vue` — 404未找到错误页
- `dashboard/BarChart.vue` — ECharts柱状图组件
- `dashboard/LineChart.vue` — ECharts折线图组件
- `dashboard/PanelGroup.vue` — 统计面板卡片（访客/消息/金额/订单）
- `dashboard/PieChart.vue` — ECharts饼图组件
- `dashboard/RaddarChart.vue` — ECharts雷达图组件
- `dashboard/mixins/resize.js` — 图表自适应混入，窗口大小变化自动调整
- `components/icons/element-icons.js` — Element UI图标列表
- `components/icons/index.vue` — 图标展示页（SVG+Element图标）
- `components/icons/svg-icons.js` — SVG图标自动加载（assets/icons/svg目录）
- `workflow/leave/index.vue` — 请假管理主页，列表/新增/修改/查看进度
- `workflow/leave/leaveAll.vue` — 请假审批查询，查看所有请假记录审批状态
- `workflow/leave/leaveHistoryForm.vue` — 请假历史详情，完整审批历史信息

**根目录文档（6文件）：**
- `CLAUDE.md` — 项目AI认知文档，技术栈/架构决策/启动流程/开发进度/变更日志，每次开发必读
- `CODEMAP_BACKEND.md` — 后端代码导航，Maven模块结构+Controller/Service/Mapper定位+数据库表+工作流API端点
- `CODEMAP_DESIGNER.md` — 设计器代码导航，lowflow-design(Vue3)+converter(Java)目录/节点类型/postMessage协议
- `CODEMAP_FRONTEND.md` — 前端代码导航，ruoyi-ui(Vue2+Element UI)的API/视图/四Tab组件/FormDesigner三栏架构/路由
- `README.md` — 项目说明，若依+Activiti+LowFlow企业OA，可视化流程设计/9种节点/535文件38721行代码
- `reference_ruoyi_lowflow_api.md` — API端点与数据结构参考，认证/流程设计/任务管理/监控完整接口+JSON示例+测试步骤

### 关键发现

**1. docs/ 记录的已知Bug（docs/07-bug-fix-record.md）：**
- BF-001~BF-014共14项全部已修复
- 关键修复：PostMessage序列化Proxy对象、ProcessModel字段补全、排他网关多end节点NPE、数字ID前缀、条件表达式注入防护

**2. 技术债务现状（docs/08-tech-debt.md）：**
- P0阻断级：0项（全部清零）
- P1高优先级剩余3项：UEL注入风险、任务并发控制、文件上传安全（仅校验扩展名）
- P2中等5项：设计器无撤销/重做、节点拖拽排序、模板管理、ID生成无持久化、表单无实时预览
- P3低优先级3项：前端无TypeScript、消息通知未完整实现、移动端适配仅10%

**3. 安全问题（docs/09-security-audit.md）：**
- 5高危：JWT密钥硬编码（已修→环境变量）、API无权限（已修→@PreAuthorize）、Activiti自动建表、UEL注入（已修→白名单+正则）、postMessage跨域（已修→origin收紧）
- 7中危：文件上传校验、XSS过滤、日志级别、默认密码、Redis无密码等
- 6低危：代码注释泄露、Cookie安全属性、CORS配置等

**4. 代码生成器Velocity模板产出：**
- 后端5件套：Controller + Domain(实体) + Mapper接口 + Service接口 + ServiceImpl
- MyBatis映射：动态SQL的mapper.xml
- 前端3件套：Vue列表页/树形页 + api.js + 菜单权限SQL
- 支持三种模板类型：单表CRUD（crud）、树形结构（tree）、主从表（sub）
- 工作流：导入表→配置字段→选择模板→生成代码（标准若依流程，无定制修改）

**5. 系统管理视图自定义情况：**
- monitor/和system/目录：**全部为标准若依**，无自定义修改
- 所有页面统一使用v-hasPermi权限指令、标准CRUD模式、Element UI组件
- 安全模式：删除二次确认、密码旧密码验证、用户状态变更确认
- 唯一特殊情况：`system/log/index.vue`是空路由组件

**6. 自定义视图（非标准若依）：**
- **tool/build/**（6文件）：完整的表单设计器，vuedraggable拖拽+组件库+画布+属性面板，高度自定义
- **tool/gen/**（5文件）：代码生成器UI，标准若依功能但增加表字段编辑和导入功能
- **workflow/leave/**（3文件）：请假审批业务视图，完全自定义，含申请/审批查询/进度/历史详情
- **dashboard/**（5文件+1mixin）：ECharts图表组件（折线/柱状/饼图/雷达/面板组），标准若依

**7. 部署踩坑核心问题（docs/deploy-pitfalls.md）：**
- Quartz Scheduler崩溃→JVM进程退出→端口残留→PM2重启循环
- 解决方案：pom.xml排除ruoyi-quartz模块、解压JAR用-cp启动、每次启动前清理端口

**8. docs/archive/ PROMPT文件记录的开发过程：**
- 多轮AI协作开发：开发者3→流程设计修复→总管4→开发者14
- 记录了从初始架构→四Tab骨架→Bug修复→生产加固→部署上线的完整过程
- 开发者14完成了7项生产加固（表单版本快照/字段权限/结构化存储/操作日志/乐观锁/条件显隐/文件上传）

## 交叉补充区域

### 前端2：交叉验证结果

#### 一、矛盾项（需确认）

**矛盾1：NotifyDelegate 状态描述不一致**
- 前端1说：`NotifyDelegate.java — 通知占位实现（TODO：站内信/邮件/短信）`
- 但前端5说 NotificationBell 已实现60秒轮询+已读/全部已读，前端1自己也说通知API 5个端点全部可用
- **结论**：NotifyDelegate 可能是早期占位代码，实际通知功能通过 SysNotificationService 直接实现，不走Activiti Delegate。建议确认 NotifyDelegate 是否仍在流程中被调用。

**矛盾2：API端点数量不一致**
- 前端1说"25个API端点全部可用"，但自己列出的明细：流程设计(11) + 任务管理(7) + 流程定义(9) + 流程发起(4) + 通知(5) + 看板(3) + 历史(1) = **40个端点**
- **结论**：25是早期数字，实际已有40个端点（已修正）。任务管理实际7个端点（非8个）。

**矛盾3：postMessage消息类型数量**
- 前端4列出7种消息类型（父→子3种 + 子→父4种），但自己描述写"六种消息类型"
- **结论**：实际是7种，文档描述有误。

**矛盾4：数据权限级别数**
- 前端3说 SysRole 数据范围1~4（4级）
- 前端2说 DataScopeAspect 支持5种权限级别
- **结论**：不矛盾。角色表4个数据范围值 + 管理员(全部数据) = 5种过滤级别，刚好对应。

#### 二、遗漏项

**遗漏1：ServiceImpl实现层业务逻辑未深入**
- 8个Service接口已列出，但ServiceImpl的具体业务逻辑（审批链路、BPMN部署、表单数据处理）没有逐方法分析
- 涉及文件：ActFlowDesignServiceImpl、ActTaskServiceImpl、ProcessStartServiceImpl、ProcessDefinitionServiceImpl等
- **建议**：如需深入理解审批全链路，需要单独读这些ServiceImpl

**遗漏2：Mapper XML的SQL逻辑未分析**
- 8个activiti Mapper XML只列了文件名，未分析具体SQL查询逻辑
- 涉及：ActFlowDesignMapper.xml、ActWorkflowFormDataMapper.xml、WfFormDataMapper.xml等

**遗漏3：ruoyi-activiti的XSS与前端XSS有两套实现**
- 前端2发现：ruoyi-activiti模块有自己的XssCleanUtil（正则移除）
- 前端3分析：ruoyi-common有全局XssFilter + XssHttpServletRequestWrapper
- **问题**：两套XSS过滤是否有冲突？activiti模块是否被全局XssFilter覆盖，还是独立运行？

**遗漏4：lowflow-design-converter测试文件未分析**
- LowflowApplicationTest.java 在文件树中但未被任何前端读取

**遗漏5：HistoryFormDataCoroller.java 拼写错误未确认类名**
- 文件名是Coroller（拼写错误），但Java类名不确定是否也是拼错的
- 如果类名也是Coroller，Spring MVC可能无法正确映射（除非@ComponentScan能扫到）

#### 三、重叠项（无害，已合并）

| 文件 | 被谁覆盖 | 状态 |
|------|---------|------|
| vue.config.js | 前端1 + 前端5 | 前端5描述更详细，无需处理 |
| SQL脚本（act_flow_design等） | 前端1 + 前端2 | 前端2描述更完整，前端1只列了3个 |
| package.json（ruoyi-ui） | 前端1 + 前端5 | 互补，无矛盾 |

#### 四、安全风险汇总（跨前端交叉确认）

| 风险 | 发现者 | 状态 | 说明 |
|------|--------|------|------|
| `/processDefinition/**` permitAll | 前端2 | 未确认是否故意 | 未登录可访问流程定义列表 |
| `/activitiHistory/**` permitAll | 前端2 | 未确认是否故意 | 未登录可查看历史流程 |
| HistoryFormDataCoroller拼写错误 | 前端2 | ✅ 已修复 | 文件名+类名已改为HistoryFormDataController（2026-05-02） |
| NginxConfig未使用的OBS import | 前端3 | ✅ 已清理 | com.obs.services残留import已移除（2026-05-02） |
| NotifyDelegate是TODO占位 | 前端1 | 功能已通过其他方式实现 | 可清理或删除 |
| 两套XSS过滤可能冲突 | 前端2+3 | 需验证 | common全局 vs activiti专用 |
| FlowDesignController操作日志端点无权限 | 抽查核验 | 需修复 | operation-log/list 和 operation-log/recent 缺少 @PreAuthorize |
| 默认密码admin/admin123 | 前端6(docs) | 未修 | 生产环境风险 |
| Redis无密码 | 前端6(docs) | 未修 | 生产环境风险 |

### 主控3：前端优化2+3 交叉补充（2026-05-02）

#### 新增后端文件（前端优化2）
- `AllProcessInstanceVO.java` — 流程实例VO，含 starterName 字段
- `ProcessStartController.java` 新增端点 `GET /process/start/allInstances`（内存分页，管理员视角全部流程实例）
- `ProcessStartServiceImpl.java` 新增 allProcessInstances() + allProcessInstancesCount() 方法

#### 新增后端文件（前端优化3）
- `ActCcRecord.java` — 抄送记录实体（对应 act_cc_record 表）
- `ActCcRecordMapper.java` + `ActCcRecordMapper.xml` — MyBatis映射（使用resultMap显式映射下划线→驼峰）
- `IActCcRecordService.java` + `ActCcRecordServiceImpl.java` — 抄送记录服务
- `ActCcRecordController.java` — 抄送记录4接口（`/cc/myList`、`/cc/unreadCount`、`/cc/read/{id}`、`/cc/readAll`），无@PreAuthorize（登录即可访问）

#### 改造文件
- `CcDelegate.java` — 从打日志→写 act_cc_record 数据库记录
- `ProcessStartServiceImpl.java` — 发起流程时遍历 processJson 的 cc 节点，预写抄送记录到 act_cc_record

#### 新增前端文件
- `api/activiti/processInstance.js` — listAllInstances + getTimeline
- `api/activiti/cc.js` — myListCc + unreadCcCount + readCc + readAllCc

#### 重写前端文件
- `views/activiti/dashboard/index.vue` — 双Tab流程看板（流程模型+流程数据），含统计卡片/趋势图/排行榜/实例列表/审批时间线弹窗

#### 修改前端文件
- `views/activiti/myAffairs/index.vue` — 第5Tab从"通知消息"改为"抄送我的"（未读badge+已读标记+查看流程详情）
- `views/activiti/application/index.vue` — res.data→res.rows||res.data 修复分页 + 新增审批时间线

#### 菜单变更（线上数据库）
- 新增：menu_id=2033（"我的事务"聚合页面）
- 删除：2020（发起流程）、2022（我的申请）、2007（待办任务）及其子权限
- 隐藏：2026/2027/2031（流程设计菜单树）

#### API端点总数更新
- 原有40个 → 新增5个（allInstances + cc/* 4个）= **45个API端点**
- 注意：之前审计报告写"41个"是早期数字（含重复计算），实际当时已修正为40个

#### 安全风险更新
| 风险 | 原状态 | 新状态 | 说明 |
|------|--------|--------|------|
| NotifyDelegate是TODO占位 | 功能已通过其他方式实现 | CcDelegate已改造为写数据库 | NotifyDelegate本身仍为占位，可清理 |
| `/processDefinition/**` permitAll | 未确认 | 未修 | 仍为permitAll |
| `/activitiHistory/**` permitAll | 未确认 | 未修 | 仍为permitAll |

### 主控3：前端优化4 交叉补充（2026-05-02）

#### 排他网关条件表达式修复
- 清理线上4个卡住流程实例：ACT_RU_VARIABLE → ACT_RU_IDENTITYLINK → ACT_RU_TASK → ACT_RU_EVENT_SUBSCR → ACT_RU_EXECUTION 逐表清理
- exclusive_multi_end_2026 版本2含旧 var:gt 格式，其余版本正常
- 清理后运行实例归零

#### 前端运算符补全
- `lowflow-design/src/components/AdvancedFilter/Operator.vue`：4→11个运算符（+gt/lt/ge/le/lk/ul/nu）
- `lowflow-design/src/components/AdvancedFilter/index.vue`：v-if隐藏"为空/不为空"值输入框
- 运算符 value 与后端 ConditionNode.java operatorMap key 完全对齐

#### 流程分组计数修复
- 根因：act_flow_design 表8条记录 group_id 为 null/空/default，字典无对应项
- SQL修复：`UPDATE act_flow_design SET group_id = 'other'` 统一归类
- 前端修复：dashboard 新增 allDesignTotal 变量，"全部流程"不受分组筛选影响

#### 重要踩坑：部署路径
- ❌ 错误路径：`/var/www/oa/`（之前的多次部署都发到了这里）
- ✅ 正确路径：`/opt/ruoyi-lowflow/dist/`（Nginx 实际读取的路径）
- **所有后续前端部署必须 scp 到 `/opt/ruoyi-lowflow/dist/`**

### 前端3：自定义 vs 标准若依清单

## 一、完全新增的文件（2个）

| 文件 | 用途 | 被谁引用 | 升级影响 |
|------|------|---------|---------|
| `config/HuaWeiConfig.java` | 华为云OBS对象存储配置（prefix="huawei"，含endPoint/AK/SK/bucketName/url），提供`saveHuaWeiOBS()`静态方法直接上传文件到华为云 | `FileUploadUtils.java`（saveFile方法中判断HuaWeiConfig.isEnabled()决定存储策略） | 无冲突。独立新增文件，若依升级不会覆盖。但如果若依官方未来增加云存储支持需避免重复 |
| `config/NginxConfig.java` | Nginx静态文件存储配置（prefix="nginx"，含enabled/path/url），用于Nginx反代场景下文件存储到Nginx可访问目录 | `FileUploadUtils.java`（saveFile方法中判断NginxConfig.isEnabled()决定存储策略） | 无冲突。独立新增文件，若依升级不会覆盖。注意：此文件有2个未使用的华为OBS import（ObsClient/PutObjectResult），疑似从HuaWeiConfig复制后未清理 |

## 二、有修改的标准若依文件（3个）

### 1. `utils/file/FileUploadUtils.java` — 升级冲突风险：**高**

**修改点：**
- 新增import：`HuaWeiConfig`、`NginxConfig`、华为OBS SDK的`ObsClient`/`PutObjectResult`
- `upload()`方法内部调用链改写：原直接调本地存储 → 改调`saveFile()`三路分发
- 新增方法`saveFile(baseDir, fileName, file)`：核心分发逻辑 `if(HuaWeiConfig.isEnabled())→华为OBS; else if(NginxConfig.isEnabled())→Nginx; else→本地`
- 新增方法`saveNginx(baseDir, fileName, file)`：文件存到NginxConfig.getPath()目录，返回NginxConfig.getUrl()+路径
- 重命名原逻辑为`saveTheLocal(baseDir, fileName, file)`：标准本地存储
- author从"ruoyi"未改（说明是在原文件基础上修改而非重写）

**修改原因：** 对接华为云OBS对象存储 + Nginx静态文件存储，支持云/自建/本地三种部署模式

**影响范围：** 被所有文件上传功能引用（`CommonController.upload`、头像上传、工作流BPMN上传等）。升级若依时**必定冲突**，因为upload()方法签名虽不变但内部逻辑完全重构

### 2. `utils/file/MimeTypeUtils.java` — 升级冲突风险：**低**

**修改点：**
- `DEFAULT_ALLOWED_EXTENSION`数组末尾增加两项：`"bpmn"`, `"bar"`（后跟注释`//activiti`）

**修改原因：** 支持Activiti工作流引擎的BPMN流程定义文件和BAR部署包上传

**影响范围：** 被`FileUploadUtils.assertAllowed()`调用，决定文件上传白名单。升级若依时可能被覆盖，但改动仅2行，重新添加即可

### 3. `utils/SecurityUtils.java` — 升级冲突风险：**低**

**修改点：**
- 新增方法`getNickName()`：从`getLoginUser().getUser().getNickName()`获取当前登录用户昵称，异常时抛CustomException(401)

**修改原因：** 工作流等业务模块需要获取当前用户昵称（而非用户名），用于审批记录/操作日志/通知等场景

**影响范围：** 被工作流Controller/Service广泛引用（如FlowDesignController记录操作人昵称）。升级若依时方法会被覆盖，但改动仅一个方法，重新添加即可

## 三、未修改的标准若依文件（85个）

**annotation（6个）：**
DataScope.java、DataSource.java、Excel.java、Excels.java、Log.java、RepeatSubmit.java

**config（1个）：**
RuoYiConfig.java

**constant（5个）：**
Constants.java、GenConstants.java、HttpStatus.java、ScheduleConstants.java、UserConstants.java

**core/controller（1个）：**
BaseController.java

**core/domain（4个）：**
AjaxResult.java、BaseEntity.java、TreeEntity.java、TreeSelect.java

**core/domain/entity（6个）：**
SysDept.java、SysDictData.java、SysDictType.java、SysMenu.java、SysRole.java、SysUser.java

**core/domain/model（2个）：**
LoginBody.java、LoginUser.java

**core/page（3个）：**
PageDomain.java、TableDataInfo.java、TableSupport.java

**core/redis（1个）：**
RedisCache.java

**core/text（3个）：**
CharsetKit.java、Convert.java、StrFormatter.java

**enums（6个）：**
BusinessStatus.java、BusinessType.java、DataSourceType.java、HttpMethod.java、OperatorType.java、UserStatus.java

**exception（13个）：**
BaseException.java、CustomException.java、DemoModeException.java、UtilException.java、
file/FileException.java、file/FileNameLengthLimitExceededException.java、file/FileSizeLimitExceededException.java、file/InvalidExtensionException.java、
job/TaskException.java、
user/CaptchaException.java、user/CaptchaExpireException.java、user/UserException.java、user/UserPasswordNotMatchException.java

**filter（4个）：**
RepeatableFilter.java、RepeatedlyRequestWrapper.java、XssFilter.java、XssHttpServletRequestWrapper.java

**utils（29个，不含上述3个有修改的）：**
Arith.java、DateUtils.java、DictUtils.java、ExceptionUtil.java、LogUtils.java、MessageUtils.java、ServletUtils.java、StringUtils.java、Threads.java、VerifyCodeUtils.java、
bean/BeanUtils.java、
file/FileUtils.java、
html/EscapeUtil.java、html/HTMLFilter.java、
http/HttpHelper.java、http/HttpUtils.java、
ip/AddressUtils.java、ip/IpUtils.java、
poi/ExcelUtil.java、
reflect/ReflectUtils.java、
sign/Base64.java、sign/Md5Utils.java、
spring/SpringUtils.java、
sql/SqlUtil.java、
uuid/IdUtils.java、uuid/UUID.java

## 四、升级风险矩阵

| 文件 | 风险等级 | 原因 | 建议处理方式 |
|------|---------|------|-------------|
| `utils/file/FileUploadUtils.java` | **高** | 三路存储分发逻辑完全重构，新增saveFile/saveNginx/saveTheLocal三个方法，华为OBS/Nginx Config强耦合 | 升级前提取saveFile/saveNginx/saveTheLocal为独立策略类（如StorageStrategy），解耦后升级若依仅合并upload()基础逻辑 |
| `utils/file/MimeTypeUtils.java` | **低** | 仅末尾增加bpmn/bar两个扩展名 | 升级后重新添加`"bpmn", "bar" //activiti`即可，或改为从配置文件读取 |
| `utils/SecurityUtils.java` | **低** | 仅新增getNickName()一个方法 | 升级后重新添加getNickName()方法即可 |
| `config/HuaWeiConfig.java` | **无** | 完全新增文件，若依无此文件 | 无需处理，保持不变 |
| `config/NginxConfig.java` | **无** | 完全新增文件，若依无此文件 | 保持不变。建议清理未使用的ObsClient/PutObjectResult import |

### 前端5：前端架构数据流图

#### 1. 用户认证数据流

```
登录页 views/login.vue
  │  用户输入 username/password/code/uuid
  │
  ▼
this.$store.dispatch('Login', {username, password, code, uuid})
  │  [store/modules/user.js] Login action
  │
  ▼
login(username, password, code, uuid)
  │  [@/api/login.js] → request.post('/login', ...)
  │  [utils/request.js] 请求拦截器注入无token（登录请求），baseURL=/dev-api
  │  [vue.config.js] devServer代理 /dev-api → http://localhost:8080
  │
  ▼
后端 SysLoginController.java → 返回 {code:200, token:"eyJhbG..."}
  │
  ▼
[utils/request.js] 响应拦截器 → code===200 → return res.data
  │
  ▼
setToken(res.token)  →  Cookie.set('Admin-Token', token)
commit('SET_TOKEN', token)
  │  [utils/auth.js]  [store/modules/user.js]
  │
  ▼
═════════════ 首次路由跳转 ═════════════
  │
  ▼
[permission.js] router.beforeEach 全局守卫
  │  getToken() 存在 → to.path !== '/login' → store.getters.roles.length === 0
  │  → 首次进入，需要拉取用户信息
  │
  ▼
store.dispatch('GetInfo')
  │  [store/modules/user.js] GetInfo action
  │  → getInfo(token) → request.get('/getInfo')
  │  → 后端返回 {user, roles, permissions}
  │
  ▼
commit('SET_ROLES', res.roles)           ← ['admin'] 或 ['ROLE_DEFAULT']
commit('SET_PERMISSIONS', res.permissions) ← ['system:user:list', ...]
commit('SET_NAME', user.userName)
commit('SET_NICK_NAME', user.nickName)
commit('SET_AVATAR', avatar)              ← 头像URL处理(http前缀拼接)
  │
  ▼
store.dispatch('GenerateRoutes')
  │  [store/modules/permission.js] GenerateRoutes action
  │  → getRouters() → request.get('/getRouters')
  │  → 后端返回菜单路由JSON（component为字符串如"flow/design"）
  │
  ▼
filterAsyncRouter(res.data)
  │  递归遍历路由树:
  │    component === 'Layout'  → 导入 layout/index.vue
  │    component === 'flow/design' → loadView('flow/design')
  │      → require(['@/views/flow/design'], resolve)  // 路由懒加载
  │
  ▼
commit('SET_ROUTES', accessedRoutes)
router.addRoutes(accessedRoutes)  // 动态注入路由
  │
  ▼
next({ ...to, replace: true })  // hack: 确保addRoutes完成后再导航
  │
  ▼
Layout.vue 渲染
  ├── Sidebar (读取 permission_routes → 递归渲染菜单)
  ├── Navbar  (读取 name/avatar)
  ├── TagsView (首次进入无标签)
  └── AppMain  (keep-alive + <router-view>)
         │
         ▼
      目标页面组件渲染完成 ✓
```

#### 2. API请求完整链路

```
页面组件 (如 flow/design.vue)
  │  this.getList() → 调用API函数
  │
  ▼
API层 (@/api/flow/design.js)
  │  export function listDesign(query) {
  │    return request({ url: '/activiti/design/list', method: 'get', params: query })
  │  }
  │
  ▼
┌──────────────── utils/request.js 请求拦截器 ────────────────┐
  │  axios.interceptors.request.use(config => {
  │    const isToken = config.headers.isToken === false
  │    if (getToken() && !isToken) {
  │      config.headers['Authorization'] = 'Bearer ' + getToken()
  │      // Cookie中取Admin-Token → 注入请求头
  │    }
  │    return config
  │  })
  └────────────────────────────────────────────────────────────┘
  │
  ▼
Axios 发送 HTTP请求
  │  baseURL = process.env.VUE_APP_BASE_API  (开发=/dev-api, 生产=/prod-api)
  │  timeout = 10000ms
  │  Content-Type: application/json;charset=utf-8
  │
  ▼
[vue.config.js devServer]  /dev-api/activiti/design/list → http://localhost:8080/activiti/design/list
  │
  ▼
后端 Spring Security FilterChain
  │  JwtAuthenticationTokenFilter → 解析Bearer token → 验证 → 设置SecurityContext
  │  → Controller → Service → Mapper → MySQL
  │
  ▼
后端返回 JSON: {code: 200, msg: "操作成功", data: [...], total: 10}
  │
  ▼
┌──────────────── utils/request.js 响应拦截器 ────────────────┐
  │  axios.interceptors.response.use(res => {
  │    const code = res.data.code || 200
  │    const msg = errorCode[code] || res.data.msg || errorCode['default']
  │
  │    if (code === 401) ──────────────────────────────────┐
  │      MessageBox.confirm('登录状态已过期，您可以继续留在   │
  │        该页面，或者重新登录', '系统提示')                  │
  │      .then(() => {                                       │
  │        store.dispatch('LogOut') → 清token/roles/perms    │
  │        location.href = '/index' → 触发守卫 → 跳/login    │
  │      })                                                  │
  │    elif (code === 500) ── Message.error(msg)             │
  │    elif (code !== 200) ── Notification.error({title:msg})│
  │    else (code === 200) ── return res.data  ✅ 正常返回    │
  │  }, error => {                                           │
  │    Network Error → "后端接口连接异常"                      │
  │    timeout    → "系统接口请求超时"                         │
  │    status code → "系统接口xxx异常"                         │
  │  })                                                      │
  └───────────────────────────────────────────────────────────┘
  │
  ▼
页面组件接收 data
  │  this.list = res.data.rows
  │  this.total = res.data.total
  │  Vue响应式更新 → DOM重渲染 ✓
```

#### 3. 权限控制链路

```
═══════════════ 第一层：菜单/路由级权限（后端动态路由）════════════════

后端 SysLoginController.getRouters()
  │  根据当前用户角色 → 查询 sys_menu 表 → 构建路由树JSON
  │  返回 [{path:'/flow', component:'Layout', children:[...]}]
  │
  ▼
[store/modules/permission.js] GenerateRoutes action
  │  getRouters() → filterAsyncRouter(res.data)
  │    ├── route.component === 'Layout' → layout/index.vue
  │    ├── route.component === 'flow/design' → loadView() 懒加载
  │    └── route.children 递归处理
  │  accessedRoutes.push({ path: '*', redirect: '/404' })  // 兜底
  │  commit('SET_ROUTES', accessedRoutes)
  │
  ▼
router.addRoutes(accessedRoutes)
  │  路由表中只存在用户有权限的路由 → 无权限的路由根本不存在
  │  直接访问无权限URL → 匹配 '*' → 重定向到 /404
  │
  ▼
Sidebar/index.vue
  │  computed: ...mapGetters(['permission_routes'])
  │  → <sidebar-item v-for="route in permission_routes">
  │  → 只渲染用户有权看到的菜单项

═══════════════ 第二层：按钮/操作级权限（前端指令）════════════════

[permission.js 路由守卫] 首次进入时已拉取:
  │  commit('SET_PERMISSIONS', ['system:user:add','system:user:edit',...])
  │  commit('SET_ROLES', ['admin'])
  │  → 存入 Vuex user模块

页面模板中使用:
  │  <el-button v-hasPermi="['system:user:add']">新增</el-button>
  │  <el-button v-hasRole="['admin']">管理</el-button>
  │
  ▼
┌────── directive/permission/hasPermi.js ──────┐
  │  inserted(el, binding, vnode) {              │
  │    const { value } = binding                 │
  │    // value = ['system:user:add']            │
  │    const all_permission = "*:*:*"            │
  │    const permissions = store.getters.permissions
  │                                               │
  │    permissions.some(perm => {                 │
  │      return all_permission === perm  // 超级  │
  │        || value.includes(perm)     // 匹配    │
  │    })                                         │
  │                                               │
  │    if (!hasPermissions) {                     │
  │      el.parentNode.removeChild(el)  // 移除DOM│
  │    }                                          │
  │  }                                            │
  └──────────────────────────────────────────────┘
  │
  ▼
无权限 → 按钮从DOM中消失（不可见、不可点击）
有权限 → 按钮正常渲染 ✓

═══════════════ 第三层：JS逻辑级权限（函数调用）════════════════

[utils/permission.js]
  │  checkPermi(['system:user:add'])  → permissions.some(匹配) → true/false
  │  checkRole(['admin'])             → roles.some(匹配)       → true/false
  │
  │  用于 v-if / 方法内部的条件判断，而非DOM移除

═══════════════ 权限数据流总结 ═══════════════

  后端DB(sys_menu/sys_role)
         │
    getRouters()          getInfo()
         │                    │
         ▼                    ▼
  permission.routes      user.roles + user.permissions
         │                    │              │
    Sidebar菜单渲染     v-hasRole指令    v-hasPermi指令
    (路由级/页面级)      (角色级/按钮级)  (权限级/按钮级)
```

#### 4. 流程设计器通信链路

```
┌─────────────────────────────────────────────────────────┐
│                    Vue2 主应用 (ruoyi-ui)                  │
│                                                           │
│  flow/model-create.vue                                    │
│    └── FlowDesignTab.vue                                  │
│          │ activeTab === 'flowDesign' 时渲染               │
│          │                                                 │
│          ▼                                                 │
│    <iframe                                                 │
│      :src="'/lowflow/index.html'"                          │
│      @load="onIframeLoad"                                  │
│    />                                                      │
│          │                                                 │
│    ┌─────┼───────────── postMessage 双向通信 ───────────┐   │
│    │     │                                               │   │
│    │     ▼                                               │   │
│    │  iframe.contentWindow.postMessage({                 │   │
│    │    type: 'init',                                    │   │
│    │    processData: JSON.stringify(flowNodeList),        │   │
│    │    token: getToken()          ← Cookie中的JWT       │   │
│    │  }, '*')  // origin已收紧为具体域名                  │   │
│    │     │                                               │   │
│    │     │  ──── window.postMessage ────▶                │   │
│    │     │                                               │   │
│    │     ▼                                               │   │
│    │  ┌──────────────────────────────────────────────┐   │   │
│    │  │   Vue3 设计器 (lowflow-design/src/)            │   │   │
│    │  │                                                │   │   │
│    │  │   main.ts → App.vue → 设计器画布               │   │   │
│    │  │     │                                          │   │   │
│    │  │     ▼ 监听 message 事件                         │   │   │
│    │  │   window.addEventListener('message', (e) => { │   │   │
│    │  │     if (e.data.type === 'init') {              │   │   │
│    │  │       加载流程节点数据到画布                     │   │   │
│    │  │       保存token用于内部API调用                   │   │   │
│    │  │     }                                          │   │   │
│    │  │   })                                           │   │   │
│    │  │                                                │   │   │
│    │  │   用户在画布上拖拽节点、连线、配置属性            │   │   │
│    │  │     │                                          │   │   │
│    │  │     ▼ 设计完成后                                │   │   │
│    │  │   window.parent.postMessage({                  │   │   │
│    │  │     type: 'save',                              │   │   │
│    │  │     processData: JSON.stringify(nodeList)       │   │   │
│    │  │   }, '*')                                      │   │   │
│    │  └──────────────────────────────────────────────┘   │   │
│    │                                                       │   │
│    │     ◀──── window.postMessage ────                    │   │
│    │                                                       │   │
│    ▼                                                       │   │
│  FlowDesignTab.vue 监听 message:                          │   │
│    window.addEventListener('message', (e) => {            │   │
│      if (e.data.type === 'save') {                        │   │
│        this.flowData = e.data.processData                 │   │
│        this.$emit('update:flowData', ...)                 │   │
│      }                                                     │   │
│    })                                                      │   │
│          │                                                 │   │
│          ▼                                                 │   │
│  model-create.vue 接收 flowData                            │   │
│    → 调用 saveDesign({formId, formData, flowData})         │   │
│    → @/api/flow/design.js → utils/request.js → 后端       │   │
│                                                           │   │
│  部署流程:                                                 │   │
│    deployDesign(formId) → 后端 FlowDesignController         │   │
│    → 后端调用 ProcessModel (lowflow-design-converter)       │   │
│    → JSON流程数据 → BPMN XML → Activiti部署                │   │
└─────────────────────────────────────────────────────────┘   │
                                                              │
  lowflow-design构建产物位置:                                   │
    ruoyi-ui/public/lowflow/index.html (Vite build, base=/lowflow/)
    Nginx配置: /oa/lowflow/ → 静态文件                         │
                                                              │
  安全措施:                                                    │
    - postMessage origin 收紧（非'*'）                         │
    - UEL白名单 + 字段名正则校验                                │
    - JWT token 透传给iframe用于内部API调用                     │
```

#### 5. 状态管理全景（Vuex 5模块依赖关系）

```
┌─────────────────────────────────────────────────────────────────────┐
│                        Vuex Store (store/index.js)                    │
│                                                                       │
│  ┌─────────────┐  ┌─────────────┐  ┌──────────────────────────────┐ │
│  │    app       │  │    user      │  │        permission            │ │
│  │             │  │             │  │                              │ │
│  │ state:      │  │ state:      │  │ state:                      │ │
│  │  sidebar ───┼──│  token ─────┼──│  routes (常量+动态)          │ │
│  │  device     │  │  name       │  │  addRoutes (后端动态)        │ │
│  │  size       │  │  nickName   │  │                              │ │
│  │             │  │  avatar     │  │ actions:                    │ │
│  │ actions:    │  │  roles      │  │  GenerateRoutes()           │ │
│  │  toggleSide │  │  permissions│  │    → getRouters() API       │ │
│  │  closeSide  │  │             │  │    → filterAsyncRouter()    │ │
│  │  toggleDev  │  │ actions:    │  │    → commit SET_ROUTES      │ │
│  │  setSize    │  │  Login()    │  │                              │ │
│  │             │  │  GetInfo()  │  │ mutations:                  │ │
│  │ mutations:  │  │  LogOut()   │  │  SET_ROUTES                 │ │
│  │  TOGGLE_SID │  │  FedLogOut  │  │                              │ │
│  │  CLOSE_SID  │  │             │  │ 持久化: 无(刷新重新拉取)      │ │
│  │  TOGGLE_DEV │  │ mutations:  │  │                              │ │
│  │  SET_SIZE   │  │  SET_TOKEN  │  └──────────────────────────────┘ │
│  │             │  │  SET_ROLES  │         │                          │
│  │ 持久化:     │  │  SET_PERMS  │         │ permission_routes getter │
│  │  Cookie     │  │  SET_NAME   │         │                          │
│  │  sidebarSt  │  │  SET_NICK   │         ▼                          │
│  │  size       │  │  SET_AVATAR │   ┌──────────────┐                │
│  └──────┬──────┘  │             │   │ Sidebar       │                │
│         │         │ 持久化:     │   │ HeaderSearch  │                │
│         │         │  Cookie     │   │ TagsView      │                │
│         │         │  (token)    │   └──────────────┘                │
│         │         └──────┬──────┘                                    │
│         │                │                                           │
│         │    getters: token, avatar, name,                           │
│         │    nickName, roles, permissions                             │
│         │                │                                           │
│         ▼                ▼                                           │
│  ┌─────────────────────────────────────────────┐                     │
│  │              消费组件                        │                     │
│  │                                              │                     │
│  │  app → Navbar(hamburger), Layout(响应式),     │                     │
│  │        Sidebar(折叠), SizeSelect(尺寸切换)     │                     │
│  │                                              │                     │
│  │  user → Navbar(头像/名字/退出), permission.js  │                     │
│  │         (守卫判断), hasPermi/hasRole(指令),    │                     │
│  │         checkPermi/checkRole(JS函数)           │                     │
│  └──────────────────────────────────────────────┘                     │
│                                                                       │
│  ┌──────────────────┐  ┌──────────────────────────────────┐          │
│  │    settings       │  │          tagsView                 │          │
│  │                  │  │                                  │          │
│  │ state:           │  │ state:                           │          │
│  │  theme ──────────┼──│  visitedViews [] (已访问路由列表)  │          │
│  │  showSettings    │  │  cachedViews [] (keep-alive缓存)  │          │
│  │  tagsView        │  │                                  │          │
│  │  fixedHeader     │  │ actions:                         │          │
│  │  sidebarLogo     │  │  addView() → addVisited+addCached │          │
│  │                  │  │  delView() → delVisited+delCached │          │
│  │ actions:         │  │  delOthersViews()                 │          │
│  │  changeSetting() │  │  delAllViews()                    │          │
│  │                  │  │  updateVisitedView()              │          │
│  │ 初始值来自:      │  │                                  │          │
│  │  settings.js     │  │ mutations:                        │          │
│  │  + element-vars  │  │  ADD_VISITED_VIEW                 │          │
│  │    .scss theme   │  │  ADD_CACHED_VIEW                  │          │
│  │                  │  │  DEL_VISITED/DEL_CACHED           │          │
│  │ 消费组件:        │  │  DEL_OTHERS/DEL_ALL               │          │
│  │  Layout(布局),   │  │  UPDATE_VISITED_VIEW              │          │
│  │  Navbar(设置btn),│  │                                  │          │
│  │  Settings(面板), │  │ 消费组件:                        │          │
│  │  ThemePicker,    │  │  TagsView(标签栏渲染)             │          │
│  │  Sidebar(logo),  │  │  AppMain(<keep-alive :include>)  │          │
│  │  Sidebar(active  │  │  ScrollPane(滚动定位)             │          │
│  │   主题色)        │  │                                  │          │
│  │  TagsView(active │  │ 持久化: 无(刷新后重建,           │          │
│  │   背景色)        │  │  affix标签自动初始化)             │          │
│  └──────────────────┘  └──────────────────────────────────┘          │
│                                                                       │
│  ═══════════ 跨模块数据流 ═══════════                                  │
│                                                                       │
│  permission.js守卫 ──GetInfo()──▶ user模块(roles/perms)                │
│       │                                                               │
│       └──GenerateRoutes()──▶ permission模块(routes)                    │
│              │                                                        │
│              └──router.addRoutes()──▶ Sidebar读取permission_routes     │
│                                                                       │
│  user.LogOut() ──▶ 清空token/roles/permissions ──▶ 跳转/login         │
│                                                                       │
│  app.setSize() ──▶ Cookie持久化 ──▶ main.js读Cookie设Element size     │
│                                                                       │
│  settings.changeSetting({key:'theme'}) ──▶ ThemePicker监听 ──▶        │
│    动态替换element-ui CSS变量 ──▶ Sidebar activeTextColor ──▶          │
│    TagsView activeStyle                                               │
└─────────────────────────────────────────────────────────────────────┘
```

### 前端6：安全加固清单

> 数据来源：docs/09-security-audit.md + docs/08-tech-debt.md + 代码审查交叉验证
> 审计时间：2026-05-02

#### 已修复安全项（确认状态）

| 编号 | 问题 | 原风险 | 修复方式 | 状态 |
|------|------|--------|---------|------|
| SEC-01 | JWT密钥硬编码 | 高危 | 环境变量注入 `${JWT_SECRET}` | ✅ 已修 |
| SEC-02 | API无权限控制 | 高危 | @PreAuthorize注解 | ✅ 已修 |
| SEC-04 | UEL表达式注入 | 高危 | 白名单+字段名正则校验 | ✅ 已修 |
| SEC-05 | postMessage跨域 | 高危 | origin收紧为同源 | ✅ 已修 |

#### 未修复安全项（按优先级排序）

**P0 — 生产必须修复（上线前/交付前）**

| 编号 | 问题描述 | 涉及文件 | 修复方案 | 预计工作量 |
|------|---------|---------|---------|-----------|
| SEC-06 | **默认密码未修改**：admin/admin123仍在使用 | 数据库sys_user表 | 修改admin密码为强密码 | 10分钟 |
| SEC-07 | **Redis无密码认证**：生产Redis裸奔 | `application-druid.yml` | Redis配置requirepass，spring.redis.password对应修改 | 30分钟 |
| SEC-03 | **Activiti自动建表**：database-schema-update:true | `application.yml` | 生产环境改为`false`或`validate` | 15分钟 |

**P1 — 高优先级（1周内修复）**

| 编号 | 问题描述 | 涉及文件 | 修复方案 | 预计工作量 |
|------|---------|---------|---------|-----------|
| SEC-08 | **文件上传仅校验扩展名**：可伪造Content-Type上传恶意文件 | `FileUploadUtils.java` | 增加文件魔数校验；上传目录不可执行；文件重命名 | 4小时 |
| SEC-09 | **任务并发控制缺失**：同一任务可被两人同时审批 | `TaskController.java` | 审批加乐观锁/Redis分布式锁；审批前检查任务状态 | 6小时 |
| SEC-10 | **UEL注入残余风险**：白名单机制可能被绕过 | 条件表达式处理代码 | 表达式长度限制；沙箱执行；日志记录所有UEL表达式 | 3小时 |

**P2 — 中等优先级（2周内修复）**

| 编号 | 问题描述 | 涉及文件 | 修复方案 | 预计工作量 |
|------|---------|---------|---------|-----------|
| SEC-11 | **生产日志级别过高** | `application.yml` | 生产改为error；敏感接口脱敏 | 1小时 |
| SEC-12 | **XSS过滤不完整**：富文本可能绕过 | `XssHttpServletRequestWrapper.java` | 富文本白名单+HTMLPurifier；CSP头 | 4小时 |
| SEC-13 | **Cookie缺少安全属性** | `auth.js` + SecurityConfig | HttpOnly+Secure+SameSite=Lax | 1小时 |
| SEC-14 | **CORS配置过宽** | `ResourcesConfig.java` | 生产域名白名单 | 30分钟 |

**P3 — 低优先级（后续迭代）**

| 编号 | 问题描述 | 涉及文件 | 修复方案 | 预计工作量 |
|------|---------|---------|---------|-----------|
| SEC-15 | 代码注释含敏感信息 | 多个Java文件 | 全局扫描清理 | 2小时 |
| SEC-16 | Swagger生产暴露 | `application.yml` | 生产关闭或IP白名单 | 30分钟 |
| SEC-17 | 验证码安全（OCR可破解） | `CaptchaController.java` | 增加过期+限次+滑块验证码 | 3小时 |
| SEC-18 | 会话固定攻击 | `SysLoginController.java` | 登录后重建Session | 1小时 |
| SEC-19 | 错误信息过于详细 | GlobalExceptionHandler | 生产统一模糊错误信息 | 2小时 |
| SEC-20 | Druid监控页未加IP限制 | `DruidConfig.java` | IP白名单或关闭 | 30分钟 |

#### 总计工作量

| 优先级 | 项数 | 预计总工时 | 生产必须 |
|--------|------|-----------|---------|
| P0 | 3 | ~1小时 | ✅ 是 |
| P1 | 3 | ~13小时 | 建议修 |
| P2 | 4 | ~7小时 | 建议修 |
| P3 | 6 | ~9小时 | 可延后 |
| **合计** | **16** | **~30小时** | |

---

### 前端6：开发者交接文档

> 基于 docs/developer14-handoff-v2.md 更新，整合前端6全量文件分析结果
> 更新时间：2026-05-02

#### 一、项目概况

- **项目名称**：吕梁野山坡OA系统（ruoyi-lowflow）
- **技术栈**：Spring Boot 2.2.6 + Activiti 7.1.0.M6 + Vue 2.6.10 + Vue 3.4.21 + Element UI/Plus
- **代码规模**：535文件，38,721行代码，文档39份
- **线上地址**：https://www.masyun.site/oa/
- **代码仓库**：https://gitee.com/haobinjun/masyun-homepage

#### 二、已完成开发任务

| 模块 | 功能 | 状态 | 完成者 |
|------|------|------|--------|
| 流程设计器 | 9种节点类型 | ✅ | - |
| 四Tab建模 | 基础设置+表单设计+流程设计+高级设置 | ✅ | - |
| 表单设计器 | 19种有效字段，三栏拖拽 | ✅ | - |
| 审批功能 | 通过/驳回/退回/转办 | ✅ | - |
| 代码去重 | Node类统一converter，删23个重复文件 | ✅ | - |
| 安全加固 | JWT环境变量/@PreAuthorize/UEL白名单/postMessage | ✅ | - |
| 表单版本快照 | wf_form_version表 | ✅ | developer14 |
| 字段权限控制 | wf_node_field_permission表 | ✅ | developer14 |
| 表单数据结构化 | wf_form_data表 | ✅ | developer14 |
| 操作日志 | wf_operation_log表 | ✅ | developer14 |
| 乐观锁 | 并发修改防护 | ✅ | developer14 |
| 字段条件显隐 | visibleOn条件配置 | ✅ | developer14 |
| 文件上传 | 华为OBS/Nginx/本地三路 | ✅ | developer14 |
| 站内通知 | NotificationBell+5个API | ✅ | - |
| Bug修复 | BF-001~BF-014共14项 | ✅ | - |
| 生产部署 | 线上+14bug修复+25API全测 | ✅ | - |

#### 三、未完成技术债（docs/08-tech-debt.md）

| 优先级 | 项目 | 状态 |
|--------|------|------|
| P1 | 设计器撤销/重做 | 未开始 |
| P1 | 节点拖拽排序 | 未开始 |
| P1 | 模板管理 | 未开始 |
| P2 | ID生成持久化 | 未开始 |
| P2 | 表单实时预览 | 未开始 |
| P2 | UEL注入残余 | 部分完成 |
| P2 | 任务并发控制 | 未开始 |
| P2 | 文件上传安全 | 未开始 |
| P3 | 前端TypeScript | 未开始 |
| P3 | 消息通知完整实现 | 部分完成 |
| P3 | 移动端适配 | 未开始 |

#### 四、未修复安全问题

详见上方「前端6：安全加固清单」，共16项（P0×3 + P1×3 + P2×4 + P3×6）

#### 五、关键代码位置导航

**改流程设计：** `ruoyi-ui/src/views/flow/` → `FlowDesignController.java` → `act_flow_design`表
**改表单设计器：** `ruoyi-ui/src/views/flow/components/FormDesigner.vue`
**改设计器节点(Vue3)：** `lowflow-design/src/views/flowDesign/nodes/`(14文件) + `panels/`(12文件)
**改审批逻辑：** `TaskController.java`(8端点) → `ruoyi-ui/src/views/activiti/`
**改JSON→BPMN：** `lowflow-design-converter/.../ProcessModel.java`
**改代码生成器：** `ruoyi-generator/` → Velocity模板 `vm/`(8个.vm)
**改系统管理(标准若依)：** `ruoyi-ui/src/views/system/`(14Vue) + `monitor/`(7Vue)
**改认证权限：** `JwtAuthenticationTokenFilter.java` + `SecurityConfig.java` + `user.js` + `permission.js`

#### 六、生产环境信息

| 项目 | 值 |
|------|-----|
| 服务器 | Ubuntu 22.04，2核/2G/40G，IP 42.193.116.137 |
| 域名 | https://www.masyun.site/oa/ |
| SSH | `ubuntu@42.193.116.137` |
| 后端路径 | `/opt/ruoyi-lowflow/`（解压JAR，`-cp`启动） |
| 前端路径 | Nginx静态文件，反代`/oa/`→8080 |
| Nginx配置 | `/etc/nginx/sites-enabled/masyun.conf` |
| 数据库 | MySQL，库名`ruoyi-vue-activiti7` |
| Redis | localhost:6379（⚠️ 无密码） |
| 服务管理 | PM2，进程名`ruoyi-lowflow` |

#### 七、常见操作手册

**重启后端：**
```bash
ssh ubuntu@42.193.116.137
cd /opt/ruoyi-lowflow
pm2 stop ruoyi-lowflow
fuser -k 8080/tcp 2>/dev/null || true
pm2 start ruoyi-lowflow
pm2 logs ruoyi-lowflow --lines 100
```

**更新前端：**
```bash
cd ruoyi-ui && npm run build:prod
scp -r dist/* ubuntu@42.193.116.137:/var/www/oa/
```

**更新后端：**
```bash
cd ruoyi-backend && mvn clean package -DskipTests
scp ruoyi-admin/target/ruoyi-admin.jar ubuntu@42.193.116.137:/opt/ruoyi-lowflow/
# SSH后解压（因JDK兼容问题不能用java -jar）
cd /opt/ruoyi-lowflow && jar xf ruoyi-admin.jar && pm2 restart ruoyi-lowflow
```

**查看日志：**
```bash
pm2 logs ruoyi-lowflow --lines 200
tail -f /opt/ruoyi-lowflow/logs/sys-error.log
sudo tail -f /var/log/nginx/error.log
```

**注意事项：**
- ⚠️ Quartz已禁用（pom.xml注释），不要恢复
- ⚠️ 必须解压后`-cp`启动，不能用`java -jar`
- ⚠️ 每次重启前务必`fuser -k 8080/tcp`
- ⚠️ Redis无密码（SEC-07安全隐患）
