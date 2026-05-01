# 开发者14 — OA生产加固进度接续文档

> 由开发者14(上一轮)编写，供下一轮开发者14接续使用。
> 日期: 2026-05-01

## 已完成

### P0-1：表单版本快照 ✅ 已完成并部署

**改动文件:**
- 新增 `ruoyi-backend/sql/wf_form_version.sql` — 建表SQL
- 新增 `WfFormVersion.java` — Domain实体
- 新增 `WfFormVersionMapper.java` + `.xml` — Mapper
- 修改 `ActFlowDesignServiceImpl.java` — `deployFlowDesign()` 部署前保存快照 + version+1
- 修改 `ProcessStartServiceImpl.java` — `startProcess()` 存 `_formJsonSnapshot` 到流程变量; `getFormDataByBusinessKey()` 优先读快照
- 修改 `ActTaskServiceImpl.java` — `getStartFormData()` 优先读快照

**数据库:** `wf_form_version` 表已在服务器创建，后端已部署并验证API正常。

**前端无需改动** — FormRenderer 本身是接收 formJson 渲染的，后端已确保返回快照而非最新 formJson。

---

### P0-2：字段权限控制 ⚠️ 后端完成，前端未做

**后端已完成（已commit）:**
- 新增 `ruoyi-backend/sql/wf_node_field_permission.sql` — 建表SQL（服务器已创建）
- 新增 `WfNodeFieldPermission.java` — Domain
- 新增 `WfNodeFieldPermissionMapper.java` + `.xml` — 批量插入/按节点查询/删除
- 修改 `FlowDesignController.java` — 新增2个接口:
  - `POST /activiti/design/field-permission/save` — 保存节点字段权限
  - `GET /activiti/design/field-permission/list?designId=&nodeId=` — 查询权限
- 修改 `ActTaskServiceImpl.java` — `getStartFormData()` 返回 `fieldPermissions` Map
  - 格式: `{"amount": "readonly", "title": "editable", "secret_field": "hidden"}`

**前端待完成:**
1. **FormRenderer** 增加 `fieldPermissions` prop，渲染时:
   - `hidden`: 过滤掉该字段
   - `readonly`: disabled=true
   - `editable` 或未配置: 正常渲染
2. **审批页面** (`task/index.vue`) — 从 `getStartFormData` 返回值取 `fieldPermissions`，传给 FormRenderer
3. **流程设计器节点属性面板** — 选中 UserTask 时显示字段权限配置（可选，优先级低）

---

## 未开始（按优先级）

### P1-1：表单数据结构化存储
- SQL: `wf_form_data` 表
- 后端: startProcess/approveTask 解析 formData 写入结构化表 + 统计接口
- 前端: 看板页增加 ECharts 图表

### P1-2：操作日志
- SQL: `wf_operation_log` 表
- 后端: `@OperLog` 注解 + AOP 切面
- 前端: 流程详情页增加"操作记录"Tab

### P2：乐观锁防并发覆盖
- 后端: updateActFlowDesign SQL 加 version 条件判断
- 前端: model-create.vue catch 冲突错误弹窗

### P3-1：字段条件显隐
- 纯前端: FormDesigner 增加 `visibleOn` 配置, FormRenderer 增加条件计算

### P3-2：文件上传
- 前端: FormRenderer 的 el-upload 改用真实上传接口 `/common/upload`

---

## 服务器部署注意

### 后端重启命令
```bash
ssh -i ~/.ssh/id_ecdsa ubuntu@42.193.116.137
cd /opt/ruoyi-lowflow
# 必须带 --spring.profiles.active=prod，否则用默认root账号连不上MySQL
pm2 delete ruoyi-backend 2>/dev/null
pm2 start 'java -jar ruoyi-admin.jar --spring.profiles.active=prod --spring.devtools.restart.enabled=false' --name ruoyi-backend
```

### Quartz 启动报错
Quartz Scheduler 的 "cannot be restarted after shutdown" 错误是 PM2 重启时的已知问题。
如果反复崩溃，执行：
```bash
mysql -u ruoyi -p'RuoyiLowflow2026!' ruoyi-vue-activiti7 -e "DELETE FROM QRTZ_SCHEDULER_STATE; DELETE FROM QRTZ_FIRED_TRIGGERS;"
pm2 delete ruoyi-backend 2>/dev/null; sleep 5
pm2 start 'java -jar ruoyi-admin.jar --spring.profiles.active=prod --spring.devtools.restart.enabled=false' --name ruoyi-backend
```

### 构建部署流程
```bash
# 后端
cd E:/newProject/ruoyi-lowflow/ruoyi-backend
mvn clean package -pl ruoyi-admin -am -DskipTests -q
scp -i ~/.ssh/id_ecdsa ruoyi-admin/target/ruoyi-admin.jar ubuntu@42.193.116.137:/opt/ruoyi-lowflow/

# 前端
cd E:/newProject/ruoyi-lowflow/ruoyi-ui
npm run build:prod
scp -r -i ~/.ssh/id_ecdsa dist/* ubuntu@42.193.116.137:/opt/ruoyi-lowflow/dist/
```

---

## 数据库连接信息
- Host: localhost (on server)
- DB: ruoyi-vue-activiti7
- User: ruoyi
- Pass: RuoyiLowflow2026!

## 当前已有的新表
- `wf_form_version` — P0-1 表单版本快照
- `wf_node_field_permission` — P0-2 字段权限（后端已用，前端未用）

## 待创建的表
- `wf_form_data` — P1-1
- `wf_operation_log` — P1-2
