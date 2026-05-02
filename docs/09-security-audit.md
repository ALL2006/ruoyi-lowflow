# 安全审计报告

> 版本：1.1 | 审计日期：2026-04-30 | 复核日期：2026-05-02 | 审计范围：全项目源码

## 1. 审计概述

对吕梁野山坡OA系统进行了全面的安全审计，覆盖认证授权、数据安全、通信安全、输入校验、文件操作等维度。共发现**5项高危、7项中危、6项低危**安全问题。

> **2026-05-02 复核结论**：5项高危全部已修复。7项中危中 SEC-M-01(MPMN上传校验)、SEC-M-02(XSS过滤)、SEC-M-03(日志级别) 已修复，剩余 SEC-M-04(默认密码)、SEC-M-05(Redis无密码)、SEC-M-06(异常脱敏) 部分修复，SEC-M-07(限流) 未修复。

## 2. 安全问题清单

### 2.1 高危（5项）

#### SEC-H-01: JWT密钥硬编码

| 属性 | 详情 |
|------|------|
| 位置 | `application.yml:40` |
| 描述 | JWT Token签名密钥直接硬编码为 `"abcdefghijklmnopqrstuvwxyz"` |
| 影响 | 攻击者通过反编译或配置泄露获取密钥后，可伪造任意用户的JWT Token |
| 严重度 | 高危 |
| CVSS | 9.1 |
| 状态 | ✅ 已修复（2026-04-30） |
| 修复内容 | 改为 `${JWT_SECRET:RuoyiLowflow2026SecretKeyForDevOnly!@#$}`，生产环境通过环境变量覆盖 |

#### SEC-H-02: API接口无权限控制

| 属性 | 详情 |
|------|------|
| 位置 | `FlowDesignController.java` 所有方法 |
| 描述 | 流程设计的增删改查和部署接口未添加 `@PreAuthorize` 权限注解 |
| 影响 | 任何已登录用户（包括普通用户）可执行流程设计的管理操作 |
| 严重度 | 高危 |
| CVSS | 8.1 |
| 状态 | ✅ 已修复（2026-04-30） |
| 修复内容 | 为5个方法分别添加 `@PreAuthorize("@ss.hasPermi('flow:design:list/query/save/deploy/remove')")` |

#### SEC-H-03: Activiti自动建表

| 属性 | 详情 |
|------|------|
| 位置 | `application.yml:30` |
| 描述 | `database-schema-update: true` 允许应用启动时自动修改数据库结构 |
| 影响 | 可能导致生产环境数据库结构被意外修改，造成数据丢失 |
| 严重度 | 高危 |
| CVSS | 7.5 |
| 状态 | ✅ 已修复（2026-04-30） |
| 修复内容 | 改为 `database-schema-update: false` |

#### SEC-H-04: UEL表达式注入

| 属性 | 详情 |
|------|------|
| 位置 | `ConditionNode.java:64-106` |
| 描述 | 条件表达式直接拼接用户输入的字段名和值，无白名单校验 |
| 影响 | 恶意用户可能注入任意UEL表达式，执行未授权操作 |
| 严重度 | 高危 |
| CVSS | 8.6 |
| 状态 | ✅ 已修复（2026-04-30） |
| 修复内容 | 添加 `isFieldNameAllowed()` 正则校验（`^[a-zA-Z_][a-zA-Z0-9_]*$`）+ `allowedFields` 白名单支持，非法字段名跳过 |

#### SEC-H-05: postMessage跨域通信风险

| 属性 | 详情 |
|------|------|
| 位置 | `FlowDesignTab.vue:50,53` + `embed/index.vue:48` |
| 描述 | `window.postMessage(data, '*')` 使用通配符作为targetOrigin |
| 影响 | 恶意窗口可监听或发送消息，干扰流程设计器运行 |
| 严重度 | 高危 |
| CVSS | 6.5 |
| 状态 | ✅ 已修复（2026-04-30） |
| 修复内容 | 所有 postMessage 改为 `window.location.origin`，message listener 加 `event.origin` 校验 |

### 2.2 中危（7项）

| 编号 | 问题 | 位置 | 影响 |
|------|------|------|------|
| SEC-M-01 | 文件上传仅校验扩展名 | ProcessDefinitionServiceImpl:125 | ✅ 已修复：加BPMN命名空间校验 |
| SEC-M-02 | 输入未做XSS过滤 | 全局（processJson/formJson存储和展示） | 存储型XSS风险 |
| SEC-M-03 | 日志记录过于详细 | application.yml (debug级别) | ✅ 已修复：改为warn级别 |
| SEC-M-04 | 默认密码未修改 | admin/admin123 | 暴力破解风险 |
| SEC-M-05 | Redis无密码认证 | application.yml | 未授权访问风险 |
| SEC-M-06 | 异常信息直接暴露给前端 | Controller层 | 信息泄露（堆栈、SQL等） |
| SEC-M-07 | 缺少请求限流 | 全局 | 暴力破解、DoS攻击 |

### 2.3 低危（6项）

| 编号 | 问题 | 位置 | 影响 |
|------|------|------|------|
| SEC-L-01 | Cookie未设置Secure属性 | request.js | 非HTTPS时Token可被嗅探 |
| SEC-L-02 | 缺少CSRF防护 | 全局 | 跨站请求伪造风险（JWT模式风险较低） |
| SEC-L-03 | 前端代码未混淆 | ruoyi-ui dist | 商业逻辑可被逆向 |
| SEC-L-04 | 缺少安全响应头 | Nginx配置 | 点击劫持、MIME嗅探风险 |
| SEC-L-05 | 缺少操作审计日志 | 全局 | 无法追踪安全事件 |
| SEC-L-06 | SQL日志输出 | MyBatis配置 | SQL语句可能含敏感数据 |

## 3. OWASP Top 10 对照

| OWASP分类 | 本项目状况 | 对应问题 |
|-----------|-----------|---------|
| A01 权限控制失效 | ⚠️ 存在问题 | SEC-H-02（API无权限） |
| A02 加密失败 | ⚠️ 存在问题 | SEC-H-01（JWT密钥硬编码） |
| A03 注入 | ⚠️ 存在问题 | SEC-H-04（UEL表达式注入） |
| A04 不安全设计 | ⚠️ 存在问题 | SEC-H-03（自动建表） |
| A05 安全配置错误 | ⚠️ 存在问题 | SEC-M-03/04/05 |
| A06 过期组件 | ✅ 基本合规 | 组件版本较新 |
| A07 身份认证失败 | ✅ 基本合规 | JWT+Redis认证机制完善 |
| A08 数据完整性失败 | ✅ 基本合规 | MyBatis参数化查询 |
| A09 安全日志不足 | ⚠️ 存在问题 | SEC-L-05 |
| A10 服务端请求伪造 | ✅ 未涉及 | 无SSRF场景 |

## 4. 修复优先级

| 优先级 | 问题编号 | 预估工作量 |
|--------|---------|-----------|
| 立即修复 | SEC-H-01, H-02, H-03, H-05 | 0.5天 |
| 1周内修复 | SEC-H-04, M-01, M-04, M-05 | 1天 |
| 迭代中修复 | SEC-M-02, M-03, M-06, M-07 | 2天 |
| 长期改进 | SEC-L-* | 持续 |

## 5. 安全建议

### 5.1 认证与授权

- 为所有Controller方法添加 `@PreAuthorize` 权限注解
- 定期轮换JWT密钥
- 实现密码复杂度策略
- 添加登录失败次数限制

### 5.2 数据安全

- processJson/formJson入库前进行XSS过滤
- 敏感字段（如密码）加密存储
- 定期备份数据库

### 5.3 通信安全

- 生产环境强制HTTPS
- postMessage指定origin
- 添加CORS白名单配置

### 5.4 运维安全

- 添加WAF（Web应用防火墙）
- 配置安全响应头（X-Frame-Options, CSP等）
- 实现操作审计日志
- 配置异常告警通知
