# 开发者14 — OA生产加固进度接续文档（第二轮）

> 日期: 2026-05-01
> 本文档供下一轮 AI 接续使用

## 一、已完成任务总览

### P0-1：表单版本快照 ✅ （上一轮完成）
- 部署时自动保存 formJson 快照到 wf_form_version 表
- 发起流程时将快照存入流程变量 _formJsonSnapshot
- 审批/详情页面优先使用快照而非最新 formJson

### P0-2：字段权限控制 ✅ （本轮完成）
**后端**（上一轮完成）：
- wf_node_field_permission 表、CRUD 接口、getStartFormData 返回 fieldPermissions

**前端**（本轮完成）：
- `FormRenderer/index.vue` 增加 `fieldPermissions` prop
- 模板中 hidden 字段不渲染、readonly 字段强制只读
- 容器子字段（collapse/card/row）也支持权限控制
- `task/index.vue` 从 getStartFormData 取 fieldPermissions 传给 FormRenderer

### P1-1：表单数据结构化存储 ✅ （本轮完成）
**SQL**: `wf_form_data` 表（已在服务器创建）
**后端**:
- `WfFormData.java` — Domain
- `WfFormDataMapper.java` + `WfFormDataMapper.xml` — 批量插入、按businessKey查询、统计接口
- `ProcessStartServiceImpl.java` — startProcess 中调用 saveStructuredFormData() 写入结构化数据
- `FlowDesignController.java` — 新增 `GET /activiti/design/stats/count` 和 `GET /activiti/design/stats/field` 统计端点

### P1-2：操作日志 ✅ （本轮完成）
**SQL**: `wf_operation_log` 表（已在服务器创建）
**后端**:
- `WfOperationLog.java` — Domain
- `WfOperationLogMapper.java` + `WfOperationLogMapper.xml`
- `ProcessStartServiceImpl.java` — startProcess 中记录 START 日志
- `ActTaskServiceImpl.java` — approveTask 记录 APPROVE/REJECT、rejectTask 记录 REJECT、transferTask 记录 TRANSFER
- `FlowDesignController.java` — 新增 `GET /activiti/design/operation-log/list` 和 `GET /activiti/design/operation-log/recent`

### P2：乐观锁防并发覆盖 ✅ （本轮完成）
**后端**:
- `ActFlowDesignMapper.xml` — updateActFlowDesign SQL 改为 `version = version + 1` + `WHERE version = #{version}`
- `ActFlowDesignServiceImpl.java` — 更新行数为0时抛 "数据已被其他人修改，请刷新后重试"
**前端**:
- `model-create.vue` — handleSave 捕获冲突错误，弹窗提示刷新

### P3-1：字段条件显隐 ✅ （本轮完成）
**前端** (纯前端):
- `FormRenderer/index.vue` 增加 `isFieldVisible(item)` 方法
- 支持 visibleOn 配置: `{ field: "type", op: "eq", value: "urgent" }`
- 支持 eq/neq/contains/empty/notEmpty 五种操作符
- 普通字段和容器子字段（collapse/card/row）全部支持

### P3-2：文件上传 ✅ （本轮完成）
**前端** (纯前端):
- `FormRenderer/index.vue` 的 FieldRenderer 中 el-upload 改用真实上传接口
- action 指向 `process.env.VUE_APP_BASE_API + '/common/upload'`
- 添加 Authorization header（Bearer token）
- auto-upload: true，上传成功后将 fileName 存入 modelVal（逗号分隔）
- 只读模式下显示为可点击的文件链接

---

## 二、⚠️ 服务器部署状态 — 有问题需要修复

### 前端：已部署成功
```
dist 已上传到 /opt/ruoyi-lowflow/dist/，通过 Nginx 可以正常访问
```

### 数据库：4张新表已创建
```sql
wf_form_data        -- P1-1 表单结构化数据
wf_operation_log     -- P1-2 操作日志
wf_form_version      -- P0-1 表单版本快照（上一轮建）
wf_node_field_permission -- P0-2 字段权限（上一轮建）
```

### 后端：⚠️ Quartz 崩溃循环问题（核心阻塞项）

#### 问题现象
后端 JAR 已上传到服务器并可以启动，但 **Quartz Scheduler 线程** 在启动后崩溃：
```
Exception in thread "Quartz Scheduler [RuoyiScheduler]"
org.springframework.scheduling.SchedulingException: Could not start Quartz Scheduler after delay;
nested exception is org.quartz.SchedulerException:
The Scheduler cannot be restarted after shutdown() has been called.
```
这导致 PM2 检测到进程异常并反复重启。

#### 根因分析
1. **PM2 重启触发**：Quartz 线程崩溃不影响主进程（HTTP 200 仍可返回），但 PM2 可能因为其他原因重启进程
2. **Scheduler shutdown 冲突**：每次 PM2 重启，Spring 上下文销毁时 Quartz scheduler 被 shutdown()，新进程启动时又尝试 restart，但 Quartz 不允许 restart after shutdown
3. **QRTZ_SCHEDULER_STATE 表残留**：Quartz 使用 JDBC JobStore 时，QRTZ 表中的状态记录在非正常关闭后残留，导致新实例认为有其他实例在运行

#### 已尝试的修复（均未完全解决）
- ❌ 清空 QRTZ_SCHEDULER_STATE 和 QRTZ_FIRED_TRIGGERS 表 — 临时有效，但不根治
- ❌ 外部 application-prod.yml 加 `spring.quartz.job-store-type: memory` + `org.quartz.jobStore.class: org.quartz.simpl.RAMJobStore` — **配置可能没生效**，因为 ruoyi-quartz 模块可能有自己的 Quartz DataSource 配置覆盖了 Spring Boot 自动配置

#### 🔴 下一轮 AI 需要做的（Quartz 修复方案，按优先级）

**方案 A（推荐）：从 pom.xml 排除 ruoyi-quartz 模块**
```
文件: ruoyi-backend/ruoyi-admin/pom.xml
找到 ruoyi-quartz 依赖，加 <scope>provided</scope> 或直接注释掉
这样 JAR 里就不会包含 Quartz，完全避免这个问题
前提：确认 OA 系统是否需要定时任务功能。如果不需要（目前没有用到），直接排除最干净
```

**方案 B：修改 ruoyi-quartz 的配置类**
```
找到 ruoyi-quartz 模块中的 SchedulerFactoryBean 配置类
（搜索 extends SchedulerFactoryBean 或 @Bean SchedulerFactoryBean）
在配置中加入:
  - autoStartup = true
  - overwriteExistingJobs = true
或者改用 RAMJobStore（不依赖数据库）
```

**方案 C：修复 PM2 启动脚本**
```
当前 PM2 启动命令:
pm2 start java --name ruoyi-backend -- -jar ruoyi-admin.jar \
  --spring.profiles.active=prod \
  --spring.config.additional-location=file:./application-prod.yml \
  --spring.devtools.restart.enabled=false

PM2 的 fork 模式在进程退出时会自动重启，而 Quartz 线程崩溃可能导致 JVM 进程退出码非0
可以设置 PM2 的 max_restarts 和 restart_delay:
pm2 start java --name ruoyi-backend \
  --max-restarts 5 --restart-delay 10000 -- \
  -jar ruoyi-admin.jar ...
```

#### 当前 PM2 启动命令（必须用这个）
```bash
cd /opt/ruoyi-lowflow
# 必须加 --spring.config.additional-location，否则 Druid 配置找不到
pm2 start java --name ruoyi-backend -- \
  -jar ruoyi-admin.jar \
  --spring.profiles.active=prod \
  --spring.config.additional-location=file:./application-prod.yml \
  --spring.devtools.restart.enabled=false
```

#### 外部配置文件位置
```
/opt/ruoyi-lowflow/application-prod.yml
```
内容包含：数据源（MySQL）、Redis、Activiti、Quartz（memory模式，但可能未生效）、服务器端口等。

#### 为什么必须用 --spring.config.additional-location
JAR 内只有 `application-dev.yml`（使用 root 账户连数据库），没有 `application-prod.yml`。
外部 prod 配置放在 JAR 同级目录，Spring Boot 2.x 的默认搜索路径包含当前目录，
但 PM2 fork 模式的工作目录可能不是 `/opt/ruoyi-lowflow/`，所以需要显式指定。

---

## 三、构建部署流程

### 后端构建
```bash
cd E:/newProject/ruoyi-lowflow/ruoyi-backend
mvn clean package -pl ruoyi-admin -am -DskipTests -q
# 产物: ruoyi-admin/target/ruoyi-admin.jar
```

### 前端构建
```bash
cd E:/newProject/ruoyi-lowflow/ruoyi-ui
npm run build:prod
# 产物: dist/
```

### 部署到服务器
```bash
# 上传后端
scp -i ~/.ssh/id_ecdsa ruoyi-admin/target/ruoyi-admin.jar ubuntu@42.193.116.137:/opt/ruoyi-lowflow/

# 上传前端
scp -r -i ~/.ssh/id_ecdsa dist/* ubuntu@42.193.116.137:/opt/ruoyi-lowflow/dist/

# 上传 SQL（如果有新表）
scp -i ~/.ssh/id_ecdsa sql/wf_xxx.sql ubuntu@42.193.116.137:/tmp/
# 然后在服务器上执行: mysql -u ruoyi -p'RuoyiLowflow2026!' ruoyi-vue-activiti7 < /tmp/wf_xxx.sql
```

### 重启后端（在服务器上）
```bash
cd /opt/ruoyi-lowflow
# 1. 清 Quartz 表（如果是 JDBC JobStore 模式）
mysql -u ruoyi -p'RuoyiLowflow2026!' ruoyi-vue-activiti7 -e "DELETE FROM QRTZ_SCHEDULER_STATE; DELETE FROM QRTZ_FIRED_TRIGGERS;"

# 2. 删旧进程
pm2 delete ruoyi-backend 2>/dev/null
sleep 3

# 3. 启动新进程
pm2 start java --name ruoyi-backend -- \
  -jar ruoyi-admin.jar \
  --spring.profiles.active=prod \
  --spring.config.additional-location=file:./application-prod.yml \
  --spring.devtools.restart.enabled=false

# 4. 验证（等30-50秒）
sleep 50 && pm2 list | grep ruoyi-backend
curl -s -o /dev/null -w "%{http_code}" http://localhost:8080/
```

---

## 四、数据库连接信息
- Host: localhost (on server)
- DB: ruoyi-vue-activiti7
- User: ruoyi
- Pass: RuoyiLowflow2026!

## 五、服务器 SSH
- Host: 42.193.116.137
- User: ubuntu
- Key: ~/.ssh/id_ecdsa (本地) 或 C:/Users/H3123/.ssh/id_ecdsa
- 域名: https://www.masyun.site
- OA 路径: https://www.masyun.site/oa/

## 六、全部已有的数据库表
- `wf_form_version` — P0-1 表单版本快照
- `wf_node_field_permission` — P0-2 字段权限
- `wf_form_data` — P1-1 表单结构化数据
- `wf_operation_log` — P1-2 操作日志

## 七、改动文件清单（本轮新增/修改）

### 后端新增文件
| 文件 | 说明 |
|------|------|
| `ruoyi-backend/sql/wf_form_data.sql` | P1-1 建表SQL |
| `ruoyi-backend/sql/wf_operation_log.sql` | P1-2 建表SQL |
| `ruoyi-backend/.../domain/WfFormData.java` | P1-1 Domain |
| `ruoyi-backend/.../domain/WfOperationLog.java` | P1-2 Domain |
| `ruoyi-backend/.../mapper/WfFormDataMapper.java` | P1-1 Mapper |
| `ruoyi-backend/.../mapper/WfOperationLogMapper.java` | P1-2 Mapper |
| `ruoyi-backend/.../mapper/activiti/WfFormDataMapper.xml` | P1-1 Mapper XML |
| `ruoyi-backend/.../mapper/activiti/WfOperationLogMapper.xml` | P1-2 Mapper XML |

### 后端修改文件
| 文件 | 修改内容 |
|------|---------|
| `ProcessStartServiceImpl.java` | 注入 WfFormDataMapper/WfOperationLogMapper，startProcess 中调用 saveStructuredFormData + saveOperationLog |
| `ActTaskServiceImpl.java` | 注入 WfOperationLogMapper，approveTask/rejectTask/transferTask 中调用 saveOperationLog |
| `ActFlowDesignServiceImpl.java` | updateActFlowDesign 检查乐观锁冲突 |
| `ActFlowDesignMapper.xml` | updateActFlowDesign SQL 加 version 条件 |
| `FlowDesignController.java` | 新增 stats/count、stats/field、operation-log/list、operation-log/recent 端点 |

### 前端修改文件
| 文件 | 修改内容 |
|------|---------|
| `FormRenderer/index.vue` | P0-2 fieldPermissions prop、P3-1 visibleOn 条件显隐、P3-2 真实文件上传 |
| `task/index.vue` | P0-2 传递 fieldPermissions 给 FormRenderer |
| `model-create.vue` | P2 乐观锁冲突处理弹窗 |
