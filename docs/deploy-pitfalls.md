# OA 生产部署踩坑记录

> 日期: 2026-05-01
> 供后续 AI 部署时避坑
> ⚠️ 经实验验证，以下三个问题都是真实存在的，必须同时解决

## 根因链（因果顺序）

```
Quartz Scheduler 崩溃 → JVM进程退出 → 8080端口残留 → PM2重启新实例绑不上端口 → 无限重启循环
                ↑
         另一个独立问题：Spring Boot Loader + JDK17 不兼容，java -jar 根本起不来
```

三个问题必须同时解决，缺一个都不行。以下分别说明。

---

## 问题一：Quartz Scheduler 崩溃（已验证 ✅）

### 现象
```
Exception in thread "Quartz Scheduler [RuoyiScheduler]"
org.springframework.scheduling.SchedulingException: Could not start Quartz Scheduler after delay
Caused by: org.quartz.SchedulerException: The Scheduler cannot be restarted after shutdown() has been called.
```

### 根因
`ruoyi-quartz` 是若依框架自带模块，使用 JDBC JobStore。PM2 重启时旧 Scheduler 被 shutdown()，
新进程尝试 restart，但 Quartz 不允许 restart after shutdown。QRTZ 表中残留状态也加剧问题。

### 实验
用原版 pom.xml（含 quartz）部署 → 复现崩溃，3次重启，HTTP 500。

### 解法
OA 系统不需要定时任务（Activiti 用自己的 JobExecutor）。pom.xml 中注释掉 `ruoyi-quartz`。
如果未来需要定时任务，用 Spring `@Scheduled` 即可。

---

## 问题二：Spring Boot Loader 与 JDK 17 不兼容（已验证 ✅）

### 现象
去掉 Quartz 后用 `java -jar` 启动：
```
Failed to get nested archive for entry BOOT-INF/lib/spring-boot-2.2.6.RELEASE.jar
Caused by: Unable to find ZIP central directory records after reading 65792 bytes
或: Invalid value for MonthOfYear (valid values 1 - 12): 0
```

### 根因
项目 Spring Boot 2.2.6（2020年），其 Loader 的 ZIP 解析逻辑与 JDK 17 不兼容。
JAR 文件本身完好（`unzip -t` 通过），但 Loader 读取嵌套 JAR 时崩溃。
升级 `spring-boot-maven-plugin` 到 2.7.18 也无法解决。

### 解法：解压后用 -cp 启动，彻底绕过 Loader
```bash
cd /opt/ruoyi-lowflow
rm -rf app && mkdir app && cd app
unzip -q ../ruoyi-admin.jar
```
**不能再用 `java -jar ruoyi-admin.jar` 启动。**

---

## 问题三：8080 端口残留（已验证 ✅）

### 现象
```
APPLICATION FAILED TO START
Web server failed to start. Port 8080 was already in use.
```

### 根因
JVM 进程退出后（无论因为什么原因），8080 端口不会立即释放。
PM2 立即重启新实例 → 端口冲突 → 启动失败 → PM2 再重启 → 死循环。

### 解法
每次启动前必须确认端口干净：
```bash
fuser -k 8080/tcp 2>/dev/null   # 杀掉占用端口的进程
sleep 5                          # 等端口释放
ss -tlnp | grep 8080 || echo "端口干净"
```

---

## 完整部署流程（每次部署必执行）

```bash
# === 本地 ===
cd E:/newProject/ruoyi-lowflow/ruoyi-backend
mvn clean package -pl ruoyi-admin -am -DskipTests -q
scp ruoyi-admin/target/ruoyi-admin.jar ubuntu@42.193.116.137:/opt/ruoyi-lowflow/

# === 服务器 ===
cd /opt/ruoyi-lowflow

# 1. 停旧进程 + 清端口
pm2 delete ruoyi-backend 2>/dev/null
fuser -k 8080/tcp 2>/dev/null
sleep 5

# 2. 解压新 JAR
rm -rf app && mkdir app && cd app && unzip -q ../ruoyi-admin.jar

# 3. 启动（-cp 方式，不用 java -jar）
pm2 start java --name ruoyi-backend --max-restarts 3 -- \
  -cp "BOOT-INF/classes:BOOT-INF/lib/*" \
  com.ruoyi.RuoYiApplication \
  --spring.profiles.active=prod \
  --spring.config.additional-location=file:../application-prod.yml

# 4. 等60秒验证
sleep 60 && pm2 list | grep ruoyi-backend
curl -s -o /dev/null -w "%{http_code}" http://localhost:8080/
curl -s -o /dev/null -w "%{http_code}" https://www.masyun.site/oa/
```

---

## pom.xml 修改摘要

文件: `ruoyi-backend/ruoyi-admin/pom.xml`

| 依赖 | 操作 | 原因 |
|------|------|------|
| `ruoyi-quartz` | 注释掉 | OA 不需要定时任务，Quartz Scheduler 在 PM2 环境下崩溃 |
| `spring-boot-devtools` | 注释掉 | 生产环境不需要，解压部署模式下会触发无意义重启 |
| `spring-boot-maven-plugin` | 版本升到 2.7.18 | 新版本有安全修复 |

---

## 杂项避坑

- **JAR 校验用 `unzip -t`**，不要用 `jar tf` — 服务器 OpenJDK 17 可能没有 `jar` 命令
- **PM2 删进程后端口不立即释放**，必须 `sleep 5` + `fuser -k` 兜底
- **MD5 校验** — `md5sum` 比 `jar tf` 可靠，本地和服务器的 MD5 一致就说明传输没问题
