# OA 生产部署踩坑记录

> 日期: 2026-05-01
> 供后续 AI 部署时避坑

## 一、核心问题：Spring Boot Loader 与 JDK 17 不兼容

### 现象
```
java -jar ruoyi-admin.jar
→ Exception: Failed to get nested archive for entry BOOT-INF/lib/spring-boot-2.2.6.RELEASE.jar
→ Caused by: Unable to find ZIP central directory records
→ 或: Invalid value for MonthOfYear (valid values 1 - 12): 0
```

### 根因
项目 Spring Boot 版本 2.2.6（2020年），其 Loader 的 ZIP 解析逻辑与 JDK 17 不兼容。JAR 文件本身完好（`unzip -t` 通过），但 Loader 读取嵌套 JAR 时崩溃。

### 踩过的无效尝试
- ❌ 升级 `spring-boot-maven-plugin` 到 2.7.18 — Loader 版本变了但嵌套 JAR 解析仍失败
- ❌ `jar tf` 校验 JAR — 服务器没有 `jar` 命令，误判为文件损坏
- ❌ 外部 Quartz 配置改 memory 模式 — 不是 Quartz 的问题

### 正确解法：解压后用 -cp 启动，绕过 Loader
```bash
cd /opt/ruoyi-lowflow
rm -rf app && mkdir app && cd app
unzip -q ../ruoyi-admin.jar

pm2 start java --name ruoyi-backend -- \
  -cp "BOOT-INF/classes:BOOT-INF/lib/*" \
  com.ruoyi.RuoYiApplication \
  --spring.profiles.active=prod \
  --spring.config.additional-location=file:../application-prod.yml
```

### 后续每次部署都要执行
```bash
# 1. 上传新 JAR
scp ruoyi-admin.jar ubuntu@42.193.116.137:/opt/ruoyi-lowflow/

# 2. SSH 到服务器
cd /opt/ruoyi-lowflow
rm -rf app && mkdir app && cd app && unzip -q ../ruoyi-admin.jar
pm2 restart ruoyi-backend
# 等 60 秒验证
sleep 60 && pm2 list | grep ruoyi-backend && curl -s -o /dev/null -w "%{http_code}" http://localhost:8080/
```

**不能再用 `java -jar ruoyi-admin.jar` 启动。**

---

## 二、Quartz 模块不需要

OA 系统没有定时任务需求。`ruoyi-quartz` 是若依框架自带模块，Activiti 的定时器用的是自己的 JobExecutor，不依赖 Quartz。

已在 `ruoyi-admin/pom.xml` 中注释掉 `ruoyi-quartz` 依赖。如果未来需要定时任务，用 Spring `@Scheduled` 即可。

---

## 三、DevTools 生产环境必须排除

`spring-boot-devtools` 会监听 classpath 变化触发自动重启。在解压部署模式下，文件时间戳变化会被误检测，导致无限重启循环。

已在 `ruoyi-admin/pom.xml` 中注释掉 `spring-boot-devtools` 依赖。

---

## 四、端口占用必查

每次启动前确认 8080 端口没有被孤儿进程占用：
```bash
ss -tlnp | grep 8080
# 如果有残留: kill -9 <pid>
```
PM2 删除进程后不会立即释放端口，建议 `sleep 3` 再启动。

---

## 五、JAR 校验用 unzip 不要用 jar

服务器可能没有 `jar` 命令（OpenJDK 17 headless），用 `unzip -t` 校验：
```bash
unzip -t ruoyi-admin.jar 2>&1 | tail -3
# 看到 "No errors detected" 就是完好的
```

---

## 六、pom.xml 修改摘要

文件: `ruoyi-backend/ruoyi-admin/pom.xml`

| 依赖 | 操作 | 原因 |
|------|------|------|
| `ruoyi-quartz` | 注释掉 | OA 不需要定时任务，Quartz Scheduler 在 PM2 重启时崩溃 |
| `spring-boot-devtools` | 注释掉 | 生产环境不需要，解压部署时触发无限重启 |
| `spring-boot-maven-plugin` | 版本升到 2.7.18 | 虽然 Loader 方案最终没用，但新版本有安全修复 |
