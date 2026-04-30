# 优化路线图

> 版本：1.0 | 更新日期：2026-04-30

## 1. 路线图总览

```
Phase 1          Phase 2          Phase 3          Phase 4
安全加固          核心修复          功能完善          商业增强
(1-2天)          (2-3天)          (1周)            (2-3周)
  │                │                │                │
  ├ JWT密钥         ├ 转换器去重      ├ 高级审批        ├ 流程监控仪表盘
  ├ Activiti配置    ├ 统一异常处理    ├ 消息通知        ├ 移动端适配
  ├ 权限注解        ├ 并发控制        ├ 流程模板        ├ 操作审计日志
  ├ postMessage     ├ 文件上传安全    ├ 设计器体验      ├ 数据库优化
  └ null值Bug       └ 资源泄露        └ 自动构建同步    └ Docker+CI/CD
```

---

## Phase 1：安全加固（1-2天）

> 目标：达到最小安全基线，可内部试用

### 1.1 修改JWT密钥（0.5小时）

**文件**：`ruoyi-backend/ruoyi-admin/src/main/resources/application.yml:40`

```yaml
# 修改前
token:
  secret: abcdefghijklmnopqrstuvwxyz

# 修改后
token:
  secret: ${JWT_SECRET:changeme-use-env-var-in-production}
```

生产环境通过环境变量注入。

### 1.2 关闭Activiti自动建表（5分钟）

**文件**：`application.yml:30`

```yaml
# 修改后（生产profile）
database-schema-update: false
```

### 1.3 添加Controller权限注解（2小时）

**文件**：`FlowDesignController.java`

```java
@PreAuthorize("@ss.hasPermi('flow:design:list')")
@GetMapping("/list")

@PreAuthorize("@ss.hasPermi('flow:design:save')")
@PostMapping("/save")

@PreAuthorize("@ss.hasPermi('flow:design:deploy')")
@PostMapping("/deploy")

@PreAuthorize("@ss.hasPermi('flow:design:remove')")
@DeleteMapping("/{id}")
```

### 1.4 修复postMessage安全（0.5小时）

**文件**：`FlowDesignTab.vue` + `embed/index.vue`

```javascript
// 修改前
window.parent.postMessage(msg, '*')

// 修改后
window.parent.postMessage(msg, window.location.origin)
```

接收端验证：
```javascript
if (event.origin !== window.location.origin) return
```

### 1.5 修复null值Bug（1小时）

**文件1**：`ApprovalNode.java:64` 入口加默认值

```java
ApprovalMultiEnum multi = this.getMulti() != null ? this.getMulti() : ApprovalMultiEnum.SINGLE;
```

**文件2**：`ConditionNode.java:118` 添加null检查

```java
if (this.getConditions() == null || this.getConditions().isEmpty()) {
    return;  // 或抛出明确异常
}
```

---

## Phase 2：核心Bug修复（2-3天）

> 目标：消除功能隐患，提升代码质量

### 2.1 消除转换器代码重复（4小时）

**方案A**（推荐）：抽取共享Maven模块

```
lowflow-common/          # 新建共享模块
├── pom.xml
└── src/main/java/com/lowflow/pojo/
    ├── ProcessModel.java
    ├── Node.java
    └── node/            # 所有Node子类
```

`ruoyi-activiti` 和 `lowflow-design-converter` 都依赖 `lowflow-common`。

**方案B**：主后端调用converter的REST API（不推荐，增加网络开销）

### 2.2 添加统一异常处理（2小时）

新建 `GlobalExceptionHandler.java`：

```java
@ControllerAdvice
public class GlobalExceptionHandler {

    @ExceptionHandler(Exception.class)
    public AjaxResult handleException(Exception e) {
        log.error("系统异常", e);
        return AjaxResult.error("系统繁忙，请稍后再试");
    }

    @ExceptionHandler(BusinessException.class)
    public AjaxResult handleBusinessException(BusinessException e) {
        return AjaxResult.error(e.getMessage());
    }
}
```

### 2.3 任务审批并发控制（2小时）

在 `ActTaskServiceImpl.formDataSave()` 中添加乐观锁检查。

### 2.4 修复文件上传安全（1小时）

`ProcessDefinitionServiceImpl.java:125` 校验XML结构：

```java
// 检查是否为合法的BPMN XML
if (!xmlContent.contains("http://www.omg.org/spec/BPMN/20100524")) {
    throw new BusinessException("非法的BPMN文件格式");
}
```

### 2.5 修复InputStream资源泄露（0.5小时）

```java
try (InputStream is = ...) {
    // 处理流
}
```

---

## Phase 3：功能完善（1周）

> 目标：达到功能完整度85%+

### 3.1 完善任务审批功能（3天）

| 功能 | 预估时间 | 说明 |
|------|---------|------|
| 审批意见 | 0.5天 | 任务完成时可添加审批意见 |
| 退回到上一步 | 1天 | 支持驳回到上一个审批节点 |
| 转办 | 0.5天 | 将任务转给其他人处理 |
| 委派 | 0.5天 | 委托他人处理，完成后回到自己 |

### 3.2 实现消息通知（2天）

- NotifyNode → 对接邮件发送（JavaMail）
- CcNode → 抄送通知（站内信 + 邮件）
- 任务分配通知 → 新任务到达时通知审批人

### 3.3 流程模板管理（1天）

- 保存当前设计为模板
- 从模板创建新流程
- 模板列表管理

### 3.4 设计器体验优化（1天）

- 添加撤销/重做功能（操作历史栈）
- 添加画布平移功能
- 添加loading骨架屏

### 3.5 自动构建同步脚本（0.5天）

```bash
# scripts/build-designer.sh
cd lowflow-design
pnpm build
cp -r dist/* ../ruoyi-ui/public/lowflow/
echo "设计器构建产物已同步"
```

---

## Phase 4：商业增强（2-3周）

> 目标：达到正式交付标准

### 4.1 流程监控仪表盘（3天）

- 流程实例统计（运行中/已完成/已终止）
- 审批效率分析（平均审批时长、超时率）
- 节点停留时间热力图
- 部门/人员工作量统计

### 4.2 移动端适配（5天）

- 响应式布局改造
- 移动端审批页面
- H5独立页面（可选）

### 4.3 操作审计日志（2天）

- 记录所有关键操作（登录/设计/部署/审批）
- 支持按时间/用户/操作类型查询
- 导出审计报告

### 4.4 数据库优化（2天）

```sql
-- 索引优化
CREATE INDEX idx_design_code ON act_flow_design(code);
CREATE INDEX idx_design_group ON act_flow_design(group_id);
CREATE INDEX idx_design_enable ON act_flow_design(enable);
CREATE INDEX idx_formdata_bk ON act_workflow_formdata(business_key);
```

- Redis缓存字典数据
- 大流程JSON分页加载

### 4.5 Docker + CI/CD（3天）

```dockerfile
# Dockerfile.backend
FROM openjdk:8-jdk
COPY ruoyi-admin/target/ruoyi-admin.jar /app.jar
EXPOSE 8080
ENTRYPOINT ["java", "-jar", "/app.jar"]
```

```dockerfile
# Dockerfile.frontend
FROM nginx:alpine
COPY ruoyi-ui/dist /usr/share/nginx/html
COPY nginx.conf /etc/nginx/conf.d/
```

- GitHub Actions / Gitee CI 自动构建
- 自动部署到测试/生产环境

---

## 时间线总结

| Phase | 时间 | 人力 | 交付物 |
|-------|------|------|--------|
| Phase 1 | 1-2天 | 1人 | 安全加固版本，可内部试用 |
| Phase 2 | 2-3天 | 1人 | 稳定版本，无已知Bug |
| Phase 3 | 1周 | 1人 | 功能完善版本，85%+完整度 |
| Phase 4 | 2-3周 | 1-2人 | 生产就绪版本，可正式交付 |

**从当前状态到正式交付预计总工作量：4-5周（1人）或2-3周（2人协作）。**
