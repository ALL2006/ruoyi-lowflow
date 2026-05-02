---
name: ruoyi-lowflow API端点与数据结构
description: 吕梁野山坡OA系统的关键API端点、请求参数、数据结构、全链路测试步骤汇总
type: reference
originSessionId: 7be227f3-5514-48d8-be29-dc955e82f1bc
---
# ruoyi-lowflow API端点汇总

## 认证
- `POST /login` — 登录，body: `{"username","password","code","uuid"}`
- `GET /captchaImage` — 获取验证码（math类型），返回 `{uuid, img}`
- 验证码绕过：Redis写 `captcha_codes:{自定义uuid}` = `"\"1\""` (JSON序列化字符串)，然后 code="1", uuid=自定义uuid
- Token通过 `Authorization: Bearer {token}` 传递

## 流程设计 `/activiti/design`
- `GET /list` — 列表（分页，startPage自动处理）
- `GET /load/{id}` — 加载单个
- `POST /save` — 保存（有id则更新，无则新增），body: ActFlowDesign JSON
- `POST /deploy?id={id}` — 部署（form-data参数）
- `DELETE /{id}` — 删除

## 发起流程 `/process/start`
- `GET /list` — 列出可发起的流程（需要 `process:start:list` 权限）
- `POST /submit` — 发起流程（需要 `process:start:add` 权限）
  - body: `{"processDefinitionKey":"xxx", "processName":"xxx", "formData":{"field1":"value1"}}`
- `GET /myApplications` — 我的申请（需要 `process:application:list` 权限），params: processName, status(running/completed)
- `GET /formData/{businessKey}` — 查看表单数据（需要 `process:application:query` 权限）
- `GET /allInstances` — 全部流程实例（管理员视角，内存分页），params: pageNum, pageSize, processName, status。返回 TableDataInfo `{total, rows:[AllProcessInstanceVO]}`，AllProcessInstanceVO 含 starterName 字段

## 待办任务 `/task`
- `GET /list?pageNum=1&pageSize=10` — 待办列表（需要 `task:list` 权限）
- `GET /formDataShow/{taskID}` — 查看任务表单字段
- `POST /formDataSave/{taskID}` — 审批提交（需要 `task:edit` 权限），body: `[{controlId, controlValue, controlIsParam}]`
- `GET /startFormData/{taskID}` — 获取发起时的表单数据+设计器formJson
- `POST /approve/{taskID}` — 审批通过（需要 `task:edit` 权限），body: TaskApprovalDTO `{comment, action, formData[]}`
- `POST /reject/{taskID}` — 退回任务（需要 `task:edit` 权限），body: TaskRejectDTO `{comment, target}`
  - target: "previous"=退回上一步, "initiator"=退回发起人
- `POST /transfer/{taskID}` — 转办任务（需要 `task:edit` 权限），body: TaskTransferDTO `{targetUserId, comment}`

## 流程设计 扩展端点 `/activiti/design`
- `POST /field-permission/save` — 保存节点字段权限，body: `{designId, nodeId, permissions:[{fieldKey, permission}]}`
  - permission: 0=隐藏, 1=只读, 2=编辑
- `GET /field-permission/list?designId=&nodeId=` — 查询节点字段权限
- `GET /stats/count?designId=` — 统计流程提交次数
- `GET /stats/field?designId=&fieldKey=` — 统计某字段值分布
- `GET /operation-log/list?businessKey=` — 查询业务操作日志
- `GET /operation-log/recent?limit=50` — 最近操作日志

## 流程监控看板 `/activiti/dashboard`
- `GET /stats` — 总体统计（待办数/已完成数/进行中数）
- `GET /taskRanking` — 待办任务排行榜（按审批人分组统计）
- `GET /trend` — 流程趋势数据（按日期统计发起/完成数）

## 站内通知 `/notification`
- `GET /list?pageNum=1&pageSize=10` — 通知列表
- `GET /unreadCount` — 未读数量
- `POST /read/{id}` — 标记已读
- `POST /readAll` — 全部标记已读
- `GET /detail/{id}` — 通知详情

## 流程定义管理 `/processDefinition`
- `GET /list` — 流程定义列表（分页）
- `GET /{id}` — 流程定义详情
- `POST /upload` — 上传BPMN文件部署
- `DELETE /{deploymentId}` — 删除部署

## 流程历史 `/historyFromData`
- `GET /ByInstanceId/{instanceId}` — 按实例查表单历史

## 抄送记录 `/cc`
- `GET /myList?pageNum=1&pageSize=10` — 抄送给我的列表（无需特定权限，登录即可），返回分页 `{total, rows:[ActCcRecord]}`
- `GET /unreadCount` — 未读抄送数量
- `POST /read/{id}` — 标记抄送已读
- `POST /readAll` — 全部标记已读

### ActCcRecord 数据结构
| 字段 | 说明 |
|------|------|
| id | 主键 |
| processInstanceId | 流程实例ID |
| processName | 流程名称 |
| senderId | 发送人用户ID |
| senderName | 发送人昵称 |
| receiverId | 接收人用户ID |
| receiverName | 接收人昵称 |
| nodeId | 抄送节点ID |
| nodeName | 抄送节点名称 |
| businessKey | 业务key（用于查看表单详情） |
| readFlag | 已读标记（0未读/1已读） |
| createTime | 创建时间 |

---

## 关键数据结构

### ActFlowDesign 实体字段（对应四Tab）

| Tab | 字段 | 说明 |
|-----|------|------|
| 公共 | id, code, name, enable, version, sort, delFlag, remark | code是流程标识(唯一), enable=1启用 |
| ①基础设置 | icon, iconColor, groupId, admins | admins是管理员用户ID(逗号分隔) |
| ②表单设计 | formJson | JSON字符串，见下方formJson结构 |
| ③流程设计 | processJson | JSON字符串，见下方processJson结构 |
| ④高级设置 | withdrawEnabled, withdrawDays, titleType(0默认/1自定义), titleExpression, printEnabled, duplicateHandler | 撤销/标题/打印/重复审批人处理 |
| 系统 | createBy, createTime, updateBy, updateTime | 自动填充 |

---

### processJson 完整节点结构

processJson通过 `@JsonTypeInfo` 实现多态反序列化，每个节点通过 `type` 字段决定类型。

**通用字段（所有节点都有）：**
- `type`: 节点类型（决定反序列化为哪个类）
- `id`: 节点唯一标识
- `pid`: 父节点ID（**必须设置**，用于生成SequenceFlow的sourceRef）
- `name`: 节点显示名称
- `next`: 下一个节点（嵌套结构，链式）
- `executionListeners`: 执行监听器列表

#### 各节点类型详细字段

**`start` — 开始节点 (StartNode)**
```json
{"type":"start","id":"start","name":"开始","formProperties":[],"next":{...}}
```
- formProperties: 表单属性列表 `[{id,name,readonly,hidden,required}]`

**`approval` — 审批节点 (ApprovalNode，继承AssigneeNode)**
```json
{
  "type":"approval","id":"approval1","pid":"start","name":"部门审批",
  "assigneeType":"user",
  "users":["1","2"],
  "roles":["admin"],
  "leader":1,
  "orgLeader":1,
  "choice":true,
  "self":false,
  "formProperties":[],
  "operations":{"add":true,"reject":true},
  "multi":"single",
  "multiPercent":50,
  "nobody":"pass",
  "nobodyUsers":["1"],
  "taskListeners":[],
  "next":{...}
}
```

assigneeType枚举值（**小写**）：
| 值 | 含义 |
|----|------|
| `user` | 指定用户，配合users字段 |
| `role` | 指定角色，配合roles字段 |
| `choice` | 发起人自选 |
| `self` | 发起人自己 |
| `leader` | 直接主管 |
| `orgLeader` | 组织主管 |
| `formUser` | 表单内用户字段 |
| `formRole` | 表单内角色字段 |
| `autoRefuse` | 自动拒绝 |
| `autoPass` | 自动通过 |

multi枚举值：
| 值 | 含义 |
|----|------|
| `sequential` | 依次审批（串行） |
| `joint` | 会签（全部通过/按比例） |
| `single` | 或签（一人通过即可） |

nobody枚举值（审批人为空时）：`refuse` / `pass` / `admin` / `assign`

**assignee动态分配机制：**
- 审批节点创建时，assignee = `${nodeIdItem}`
- 多实例inputDataItem = `${nodeIdCollection}`
- `ProcessStartServiceImpl.extractAssigneeVariables()` 从processJson中提取所有approval节点的 `users` → `${id}Collection` 作为流程变量

**`cc` — 抄送节点 (CcNode，继承AssigneeNode)**
```json
{
  "type":"cc","id":"cc1","pid":"approval1","name":"抄送通知",
  "assigneeType":"user","users":["3"],
  "formProperties":[],"operations":{},
  "next":{...}
}
```
- 转为ServiceTask，implementation=`${ccDelegate}`

**`condition` — 条件节点 (ConditionNode)**
```json
{
  "type":"condition","id":"cond1","pid":"exclusive1","name":"条件1",
  "def":false,
  "conditions":{},
  "operatorMap":{},
  "next":{...}
}
```
- 用于ExclusiveNode的branches内，转为带条件表达式的SequenceFlow
- `def=true` 表示默认分支

**`exclusive` — 排他网关 (ExclusiveNode，继承BranchNode)**
```json
{
  "type":"exclusive","id":"exclusive1","pid":"approval1","name":"金额判断",
  "branches":[
    {"type":"condition","id":"cond1","name":"大于1000","def":false,"conditions":{},"next":{...}},
    {"type":"condition","id":"cond2","name":"默认","def":true,"next":{...}}
  ]
}
```
- 转为ExclusiveGateway，每个branch生成一条条件SequenceFlow

**`timer` — 定时器节点 (TimerNode)**
```json
{
  "type":"timer","id":"timer1","pid":"approval1","name":"等待3天",
  "waitType":"duration",
  "unit":"DAY",
  "duration":3,
  "timeDate":"",
  "next":{...}
}
```
- waitType: `"duration"`(固定时长) / `"date"`(指定日期)
- 转为IntermediateCatchEvent + TimerEventDefinition

**`notify` — 通知节点 (NotifyNode)**
```json
{
  "type":"notify","id":"notify1","pid":"approval1","name":"发送通知",
  "types":["site","email"],
  "subject":"审批通知",
  "content":"您的申请已通过",
  "next":{...}
}
```
- types枚举: `site` / `email` / `sms` / `wechat` / `dingtalk` / `feishu`
- 转为ServiceTask，implementation=`${notifyDelegate}`

**`service` — 服务节点 (ServiceNode)**
```json
{
  "type":"service","id":"svc1","pid":"approval1","name":"调用接口",
  "implementationType":"class",
  "implementation":"com.example.MyDelegate",
  "next":{...}
}
```
- 转为ServiceTask

**`end` — 结束节点 (EndNode)**
```json
{"type":"end","id":"end","pid":"approval1","name":"结束"}
```

---

### processJson 示例模板

**简单线性流程（开始→审批→结束）：**
```json
{
  "code":"simple_flow","name":"简单流程",
  "process":{
    "type":"start","id":"start","name":"开始",
    "next":{
      "type":"approval","id":"ap1","pid":"start","name":"审批","assigneeType":"user","users":["1"],
      "next":{"type":"end","id":"end","pid":"ap1","name":"结束"}
    }
  }
}
```

**带条件分支的流程（开始→审批→排他网关→两条路径→结束）：**
```json
{
  "code":"cond_flow","name":"条件分支流程",
  "process":{
    "type":"start","id":"start","name":"开始",
    "next":{
      "type":"approval","id":"ap1","pid":"start","name":"主管审批","assigneeType":"user","users":["1"],
      "next":{
        "type":"exclusive","id":"gw1","pid":"ap1","name":"金额判断",
        "branches":[
          {"type":"condition","id":"c1","name":"大于1000","def":false,
            "next":{"type":"approval","id":"ap2","pid":"c1","name":"总监审批","assigneeType":"user","users":["2"],
              "next":{"type":"end","id":"end1","pid":"ap2","name":"结束"}}},
          {"type":"condition","id":"c2","name":"默认","def":true,
            "next":{"type":"end","id":"end2","pid":"c2","name":"结束"}}
        ]
      }
    }
  }
}
```

**带抄送和定时器的流程：**
```json
{
  "code":"cc_timer_flow","name":"抄送+定时流程",
  "process":{
    "type":"start","id":"start","name":"开始",
    "next":{
      "type":"approval","id":"ap1","pid":"start","name":"审批","assigneeType":"user","users":["1"],
      "next":{
        "type":"cc","id":"cc1","pid":"ap1","name":"抄送HR","assigneeType":"user","users":["3"],
        "next":{
          "type":"timer","id":"t1","pid":"cc1","name":"等待2天","waitType":"duration","duration":2,"unit":"DAY",
          "next":{"type":"end","id":"end","pid":"t1","name":"结束"}
        }
      }
    }
  }
}
```

---

### formJson 结构

```json
{
  "drawingList": [
    {"vModel":"field1","label":"单行文本","type":"input","required":true,"placeholder":"请输入"},
    {"vModel":"field2","label":"多行文本","type":"textarea"},
    {"vModel":"field3","label":"数字","type":"input-number","min":0,"precision":2},
    {"vModel":"field4","label":"日期","type":"date","format":"yyyy-MM-dd","value-format":"yyyy-MM-dd"},
    {"vModel":"field5","label":"下拉选择","type":"select","options":[{"label":"选项1","value":"1"}]},
    {"vModel":"field6","label":"多选","type":"checkbox","options":[{"label":"A","value":"a"}]},
    {"vModel":"field7","label":"单选","type":"radio","options":[{"label":"是","value":"yes"}]},
    {"vModel":"field8","label":"金额","type":"input","required":true}
  ]
}
```

支持的字段类型（16基础+14高级）：
- 基础：input, textarea, input-number, select, radio, checkbox, date, time, rate, switch, slider, color-picker, upload
- 高级：有children的布局组件等（具体参考前端DraggableItem.vue）

---

## 数据库
- 库名: `ruoyi-vue-activiti7`
- 连接: root / MyServer84@Pass / localhost:3306
- 连接需加 `--ssl-mode=DISABLED`
- 关键表: act_flow_design, act_ru_task, act_ru_execution, sys_menu, sys_role_menu

## 后端项目结构
- Controller层: `ruoyi-activiti/src/main/java/com/ruoyi/activiti/controller/`
  - FlowDesignController → `/activiti/design`（含字段权限+统计+操作日志）
  - ProcessStartController → `/process/start`
  - TaskController → `/task`（含审批/退回/转办）
  - DashboardController → `/activiti/dashboard`（监控看板）
  - NotificationController → `/notification`（站内信5端点）
  - ProcessDefinitionController → `/processDefinition`（流程定义管理）
  - ActivitiHistoryController → `/activiti/history`（流程历史）
  - HistoryFormDataCoroller → `/historyFromData`（表单历史，注意文件名拼写缺少l）
- Service层: `ruoyi-activiti/src/main/java/com/ruoyi/activiti/service/impl/`
  - ActFlowDesignServiceImpl (部署逻辑: processJson→ProcessModel→BPMN→XML→deploy)
  - ProcessStartServiceImpl (发起/我的申请/表单数据)
  - ActTaskServiceImpl (待办查询/审批)
- 委托类: `ruoyi-activiti/src/main/java/com/ruoyi/activiti/delegate/`
  - CcDelegate (抄送节点，bean名ccDelegate，目前仅打日志)
  - NotifyDelegate (通知节点，bean名notifyDelegate，目前仅打日志)
- 低代码节点模型: `lowflow-design-converter/src/main/java/com/lowflow/pojo/node/`（ruoyi-activiti通过Maven依赖引用，不再有本地副本）
  - Node(基类, @JsonTypeInfo多态), StartNode, ApprovalNode, EndNode, ConditionNode, ExclusiveNode, CcNode, TimerNode, NotifyNode, ServiceNode

## 已知问题与Workaround（代码已修复，不需要再改）
- `taskService.createTaskQuery().taskAssignee("1")` 在Activiti 7中可能返回空
  - 已修复：`.list()` 查全部任务后Java过滤 `.filter(t -> userId.equals(t.getAssignee()))`
- 空表单审批insertActWorkflowFormDatas([]) SQL报错
  - 已修复：空列表时跳过insert直接返回1
- 登录验证码需JSON序列化存储到Redis: `SET "captcha_codes:{uuid}" "\"1\""`
- CcNode(抄送)使用`${ccDelegate}`，NotifyNode(通知)使用`${notifyDelegate}`——需要对应Spring Bean
  - 已修复：创建了`CcDelegate`和`NotifyDelegate`(`ruoyi-activiti/.../delegate/`)，目前仅打印日志

## 已知已修复的安全问题（2026-05-01 Developer 4/7 修复）
- ✅ **JWT密钥**：已改为 `${JWT_SECRET:...}` 环境变量注入
- ✅ **FlowDesignController权限注解**：所有方法已添加 `@PreAuthorize`
- ✅ **postMessage通配符origin**：已改为 `window.location.origin`
- ✅ **UEL表达式白名单校验**：ConditionNode 已添加正则校验 + allowedFields白名单
- ⚠️ **Token过期快**：若依JWT token约30分钟过期，复杂测试需频繁重新登录（未改）

## 已修复的排他网关问题（2026-04-30修复，commit 26d36fc）
- **排他网关(ExclusiveNode) NPE** — 三个子问题叠加：
  1. 条件节点`pid`为null → SequenceFlow sourceRef=null → 补齐`branch.setPid(this.getId())`
  2. 多分支直接汇聚到非网关节点 → BpmnAutoLayout崩溃 → 创建merge ExclusiveGateway形成标准菱形结构
  3. `collectAssigneeVariables`未遍历`branches`数组 → 分支内审批节点变量未提取 → 增加branches遍历
- **NotifyDelegate缺失** → 新建`NotifyDelegate.java`（参照CcDelegate）

## 已完成的初始化（不需要重复执行）
- SQL `phase2_part2_menus.sql` 已执行，菜单ID 2020-2025（发起流程/我的申请/任务权限）
- 角色 role_id=1 已关联上述菜单权限
- 后端代码bug已修复并编译部署过

---

## 全链路API测试复现步骤

### 前置：编译启动后端
```bash
cd E:/newProject/ruoyi-lowflow/ruoyi-backend
mvn clean package -pl ruoyi-admin -am -DskipTests -q
"C:/Program Files/Java/jdk-17/bin/java.exe" -jar ruoyi-admin/target/ruoyi-admin.jar --spring.devtools.restart.enabled=false &
# 等待约15秒，curl -s -o /dev/null -w "%{http_code}" "http://localhost:8080/captchaImage" 返回200表示就绪
```

### Step 1: 登录获取Token
```bash
"D:/Redis-x64-3.0.504/redis-cli.exe" SET "captcha_codes:test-api-001" "\"1\"" EX 300
TOKEN=$(curl -s -X POST "http://localhost:8080/login" \
  -H "Content-Type: application/json" \
  -d '{"username":"admin","password":"admin123","code":"1","uuid":"test-api-001"}' \
  | python3 -c "import sys,json; print(json.load(sys.stdin).get('token',''))")
```

### Step 2: 创建流程设计
```bash
# 简单流程可以直接curl
curl -s -X POST "http://localhost:8080/activiti/design/save" \
  -H "Authorization: Bearer $TOKEN" -H "Content-Type: application/json" \
  -d '{
    "code":"test_flow","name":"测试流程","icon":"money","iconColor":"#1890FF",
    "groupId":"default","enable":1,"version":1,"sort":0,
    "formJson":"{\"drawingList\":[{\"vModel\":\"field1\",\"label\":\"字段1\",\"type\":\"input\"}]}",
    "processJson":"{\"code\":\"test_flow\",\"name\":\"测试流程\",\"process\":{\"type\":\"start\",\"id\":\"start\",\"name\":\"开始\",\"next\":{\"type\":\"approval\",\"id\":\"approval1\",\"pid\":\"start\",\"name\":\"审批\",\"assigneeType\":\"user\",\"users\":[\"1\"],\"next\":{\"type\":\"end\",\"id\":\"end\",\"pid\":\"approval1\",\"name\":\"结束\"}}}}",
    "remark":"测试流程"
  }'
```

**复杂流程（多层嵌套JSON）推荐直接写数据库，避免shell转义问题：**
```bash
# 先用API创建基础信息
curl -s -X POST "http://localhost:8080/activiti/design/save" \
  -H "Authorization: Bearer $TOKEN" -H "Content-Type: application/json" \
  -d '{"code":"complex_flow","name":"复杂流程","enable":1}'

# 再直接写DB更新processJson和formJson
mysql -u root -p"MyServer84@Pass" -h localhost -P 3306 --ssl-mode=DISABLED ruoyi-vue-activiti7 -e \
  "UPDATE act_flow_design SET process_json='...' WHERE id=<ID>;"
```

### Step 3: 部署流程
```bash
curl -s -X POST "http://localhost:8080/activiti/design/deploy?id=<ID>" -H "Authorization: Bearer $TOKEN"
```

### Step 4: 发起流程
```bash
curl -s -X POST "http://localhost:8080/process/start/submit" \
  -H "Authorization: Bearer $TOKEN" -H "Content-Type: application/json" \
  -d '{"processDefinitionKey":"test_flow","processName":"测试申请","formData":{"field1":"测试值"}}'
```

### Step 5: 查询待办
```bash
curl -s "http://localhost:8080/task/list?pageNum=1&pageSize=10" -H "Authorization: Bearer $TOKEN"
```

### Step 6: 审批通过
```bash
curl -s -X POST "http://localhost:8080/task/formDataSave/<TASK_ID>" \
  -H "Authorization: Bearer $TOKEN" -H "Content-Type: application/json" -d '[]'
```

### Step 7: 验证我的申请
```bash
curl -s "http://localhost:8080/process/start/myApplications" -H "Authorization: Bearer $TOKEN"
```

### Step 8: 查看表单数据
```bash
curl -s "http://localhost:8080/process/start/formData/<BUSINESS_KEY>" -H "Authorization: Bearer $TOKEN"
```

---

## 多用户审批测试踩坑记录（开发者12，2026-05-01）

> **重要：做多用户审批测试前必看**

### 1. processJson必须用外层包装格式

`POST /activiti/design/save` 的 processJson 字段**必须**是 `{"code":"xxx","name":"xxx","process":{...}}` 格式，不能直接传裸的 process 节点 `{"type":"start",...}`。

```bash
# ✅ 正确 — 外层有 code + name + process 三层
processJson='{"code":"flow_code","name":"流程名","process":{"type":"start","id":"start",...}}'

# ❌ 错误 — 直接从 process 节点开始，部署时报错
# "Cannot deserialize value of type `java.lang.Long` from String \"start\""
processJson='{"type":"start","id":"start",...}'
```

**Why**: 后端 `ProcessModel` 的 JSON 反序列化期望外层有 `code`/`name`/`process` 三个字段。裸 process 节点的 `id:"start"` 被当作 `Long` 类型解析导致类型转换异常。

### 2. 非admin用户需要三步权限配置

多用户审批测试中，非admin用户调用 `/task/list` 等接口会返回 403，需要同时满足：

1. **用户有角色** — `sys_user_role` 表中必须有记录
   ```sql
   -- 检查用户角色
   SELECT u.user_id, u.user_name, ur.role_id FROM sys_user u LEFT JOIN sys_user_role ur ON u.user_id = ur.user_id;
   -- 给无角色用户分配 role_id=2（普通角色）
   INSERT IGNORE INTO sys_user_role (user_id, role_id) VALUES (100, 2);
   ```

2. **角色有OA菜单权限** — `sys_role_menu` 表中需要 2020-2030 全部菜单
   ```sql
   -- 给 role_id=2 加OA菜单权限
   INSERT IGNORE INTO sys_role_menu (role_id, menu_id) VALUES
     (2,2020),(2,2021),(2,2022),(2,2023),(2,2024),(2,2025),(2,2026),(2,2027),(2,2028),(2,2029),(2,2030);
   ```

3. **用户密码正确** — 非默认用户密码可能未知，直接从admin复制BCrypt hash：
   ```sql
   -- 先查admin密码hash
   SELECT password FROM sys_user WHERE user_name='admin';
   -- 批量复制给其他用户（密码统一为 admin123）
   UPDATE sys_user SET password='$2a$10$7JB720yubVSZvUI0rEqK/.VqGOZTH.ulu33dHOiBE8ByOhJIrdAu2' WHERE user_id IN (100,101,102,103,104);
   ```

**验证**：用目标用户的token调 `GET /task/list?pageNum=1&pageSize=10`，返回200而非403。

### 3. 已有系统用户清单（user_id → role_id 对照）

| user_id | username | nick_name | role_id | 备注 |
|---------|----------|-----------|---------|------|
| 1 | admin | 若依 | 1 | 超级管理员，密码 admin123 |
| 2 | ry | 若依 | 2 | 普通角色，密码 admin123 |
| 100 | guanxing | 关兴 | 2 | 普通角色，密码已同步 |
| 101 | guanyu | 关羽 | 100 | 自定义角色，密码已同步 |
| 102 | zhugeliang | 诸葛亮 | 100 | 自定义角色，密码已同步 |
| 103 | zhaoyun | 赵云 | 100 | 自定义角色，密码已同步 |
| 104 | zhoucang | 周仓 | 2 | 原无角色，已分配role_id=2，密码已同步 |

**注意**：role_id=100 是自定义角色，不是若依默认的。给role_id=100加权限时同样需要 `INSERT IGNORE INTO sys_role_menu`。

### 4. API响应格式差异

不同端点的响应格式不一致，解析时要注意：
- `GET /task/list` → `{"total":N, "rows":[...], "code":200, "msg":"..."}`（顶层rows）
- `GET /process/start/myApplications` → `{"code":200, "data":[...]}`（用data不是rows，没有total）
- `POST /activiti/design/save` → `{"code":200, "data":id, "msg":"..."}`（data是数字ID）

### 5. 多用户测试的Token管理策略

Token约5-10分钟过期，多用户流程测试中每个人操作前都要重新登录。推荐用一个bash变量管理当前操作人的token：

```bash
# 每次操作前刷新token
redis-cli SET "captcha_codes:t-$USER-$(date +%s)" '"1"' EX 300
TOKEN=$(curl -s -X POST "http://localhost:8080/login" -H "Content-Type: application/json" \
  -d "{\"username\":\"$USER\",\"password\":\"admin123\",\"code\":\"1\",\"uuid\":\"t-$USER-$(date +%s)\"}" \
  | python3 -c "import sys,json;print(json.load(sys.stdin).get('token',''))")
```

### 6. 多用户审批测试结论（开发者12，2026-05-01）

三个场景全部通过，完整测试报告见 `deploy/test-report-multi-user-approval.md`。

| 场景 | 流程设计 | 参与用户 | 结果 |
|------|---------|---------|------|
| 双用户简单审批 | two_user_flow_2026 (id=6) | admin → ry | **PASS** |
| 五用户4节点链式 | complex_multi_user_2026 (id=7) | admin→zhugeliang→guanyu→ry→admin | **PASS** |
| 退回+重新审批闭环 | complex_multi_user_2026 | 同上，中间ry reject退回guanyu后重走 | **PASS** |

新增的流程设计(id=6, id=7)不要删除。

### 7. 排他网关修复踩坑记录（开发者12，2026-05-01）

修复排他网关(exclusive gateway)时踩了4个连环坑：

**坑1: BpmnAutoLayout NPE** — exclusive网关`next==null`时每个分支各自EndEvent，BpmnAutoLayout无法处理多个独立EndEvent。
- 修复：ExclusiveNode.java，当`next==null && branchId==null`时自动创建汇聚网关+共享EndEvent
- 修改文件：`lowflow-design-converter/.../node/ExclusiveNode.java`

**坑2: injectAllowedFields不遍历分支** — ProcessModel.injectFieldsToNode()只沿`next`链遍历，不进入exclusive的`branches`。导致分支内ConditionNode的allowedFields始终null，条件表达式全部被拒绝。
- 修复：injectFieldsToNode增加BranchNode的branches遍历
- 修改文件：`lowflow-design-converter/.../ProcessModel.java`

**坑3: UEL函数格式不兼容** — 原代码用`var:gt(amount, 1000)`格式，需要自定义UEL函数解析器，Activiti 7.1.0.M6不识别。
- 报错：`Error parsing '${var:gt(amount, 1000)}': syntax error at position 5`
- 修复：ConditionNode.java的operatorMap改为标准UEL语法（`%s > %s`等）
- 修改文件：`lowflow-design-converter/.../node/ConditionNode.java`

**坑4: formData字段不在流程变量中** — ProcessStartServiceImpl.startProcess()只设assignee变量，formData只存自定义表。UEL条件找不到变量。
- 报错：`Unknown property used in expression: ${amount > 1000}`
- 修复：startProcess时将formData合并到variables，并对字符串做数值类型转换(Integer/Double)
- 修改文件：`ruoyi-backend/ruoyi-activiti/.../impl/ProcessStartServiceImpl.java`

**排他网关测试结果**：

| 测试 | 金额 | 预期分支 | 结果 |
|------|------|---------|------|
| 小金额 | 500 | 默认分支→直接结束 | ✅ completed |
| 大金额 | 5000 | 总监审批→结束 | ✅ completed |
| 边界值 | 1000 | 默认(gt不满足)→直接结束 | ✅ completed |

新增流程设计：exclusive_multi_end_2026 (id=9) 不要删除。

**已知遗留**：排他网关汇聚后继续(next!=null)场景仍有mxGraph布局错误(`getAbsolutePoints() NPE`)，需后续排查。
