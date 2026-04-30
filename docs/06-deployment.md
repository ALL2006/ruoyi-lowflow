# 部署指南

> 版本：1.0 | 更新日期：2026-04-30

## 1. 环境要求

| 依赖 | 最低版本 | 推荐版本 | 说明 |
|------|---------|---------|------|
| JDK | 8 | 8/11/17 | 后端运行环境 |
| MySQL | 5.7 | 8.0 | 数据库 |
| Redis | 3.0 | 6.x+ | Token缓存、字典缓存 |
| Node.js | 12 | 16+ | 前端构建 |
| npm | 6 | 8+ | 包管理 |
| pnpm | 8 | 8+ | 设计器开发用 |
| Maven | 3.5 | 3.8+ | 后端构建 |

## 2. 数据库初始化

### 2.1 创建数据库

```sql
CREATE DATABASE `ruoyi-vue-activiti7` CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci;
```

### 2.2 导入SQL脚本（按顺序）

```bash
# 1. 若依基础表（用户/角色/菜单/部门等）
#    位于 ruoyi-backend/sql/ 目录下（若依自带）

# 2. 流程设计表
mysql -u root -p ruoyi-vue-activiti7 < sql/act_flow_design.sql

# 3. 流程设计V2迁移（新增9个字段+字典+菜单）
mysql -u root -p ruoyi-vue-activiti7 < sql/act_flow_design_v2.sql

# 4. 路由重复修复（可选）
mysql -u root -p ruoyi-vue-activiti7 < sql/fix_duplicate_routes.sql

# 5. Activiti引擎表（首次启动自动创建，需 database-schema-update: true）
```

### 2.3 表结构一览

| 表 | 来源 | 说明 |
|----|------|------|
| sys_user, sys_role, sys_menu... | 若依 | 系统管理基础表 |
| act_flow_design | sql/act_flow_design.sql | 流程设计表 |
| act_workflow_formdata | 若依Activiti集成 | 动态表单数据 |
| workflow_leave | 若依Activiti集成 | 请假业务表 |
| ACT_RE_*, ACT_RU_*, ACT_HI_*, ACT_GE_* | Activiti自动创建 | 引擎运行表 |

## 3. 后端配置与启动

### 3.1 修改数据库连接

文件：`ruoyi-backend/ruoyi-admin/src/main/resources/application-druid.yml`

```yaml
spring:
  datasource:
    druid:
      master:
        url: jdbc:mysql://localhost:3306/ruoyi-vue-activiti7?...
        username: root
        password: 你的密码
```

### 3.2 修改Redis连接

文件：`ruoyi-backend/ruoyi-admin/src/main/resources/application.yml`

```yaml
spring:
  redis:
    host: localhost
    port: 6379
    password:        # 如果有密码
```

### 3.3 修改JWT密钥（生产环境必须）

文件：`ruoyi-backend/ruoyi-admin/src/main/resources/application.yml`

```yaml
token:
  secret: 你的随机密钥   # 至少64字符，建议使用UUID
```

### 3.4 构建与启动

```bash
cd ruoyi-backend

# 构建（跳过测试）
mvn package -pl ruoyi-admin -am -DskipTests

# 启动
java -jar ruoyi-admin/target/ruoyi-admin.jar

# 或开发模式（需要先启动Redis）
mvn spring-boot:run -pl ruoyi-admin
```

启动成功后访问：`http://localhost:8080`

### 3.5 关键配置项

| 配置 | 文件 | 默认值 | 生产建议 |
|------|------|--------|---------|
| 服务端口 | application.yml | 8080 | 8080或8081 |
| JWT密钥 | application.yml | 硬编码 | ⚠️ 必须改为随机值 |
| Activiti自动建表 | application.yml | true | ⚠️ 生产环境设为false |
| 日志级别 | application.yml | debug | ⚠️ 生产环境设为info或warn |
| 文件上传大小 | application.yml | 10MB | 按需调整 |

## 4. 前端配置与启动

### 4.1 安装依赖

```bash
cd ruoyi-ui
npm install
```

### 4.2 API代理配置

文件：`ruoyi-ui/vue.config.js`

```javascript
proxy: {
  [process.env.VUE_APP_BASE_API]: {
    target: 'http://localhost:8080',   // 后端地址
    changeOrigin: true,
    pathRewrite: { ['^' + process.env.VUE_APP_BASE_API]: '' }
  }
}
```

### 4.3 启动开发服务器

```bash
npm run dev    # 端口80，访问 http://localhost
```

### 4.4 生产构建

```bash
npm run build  # 输出到 dist/ 目录
# 部署到Nginx等Web服务器
```

## 5. 流程设计器构建

### 5.1 开发模式

```bash
cd lowflow-design
pnpm install
pnpm dev    # 端口3200
```

### 5.2 生产构建与集成

```bash
pnpm build  # 输出到 dist/

# 复制构建产物到主前端
# Windows:
xcopy /E /Y dist\* ..\ruoyi-ui\public\lowflow\
# Linux/Mac:
cp -r dist/* ../ruoyi-ui/public/lowflow/
```

### 5.3 注意事项

- 设计器的 `vite.config.ts` 中 `base` 已设置为 `/lowflow/`
- 构建产物必须放在 `ruoyi-ui/public/lowflow/` 目录下
- 修改设计器源码后必须重新构建并复制
- 认证通过Cookie共享，无需额外配置

## 6. 生产部署建议

### 6.1 Nginx配置参考

```nginx
server {
    listen 80;
    server_name oa.example.com;

    # 前端静态资源
    location / {
        root /var/www/ruoyi-ui/dist;
        try_files $uri $uri/ /index.html;
    }

    # 后端API代理
    location /prod-api/ {
        proxy_pass http://127.0.0.1:8080/;
        proxy_set_header Host $host;
        proxy_set_header X-Real-IP $remote_addr;
        proxy_set_header X-Forwarded-For $proxy_add_x_forwarded_for;
    }
}
```

### 6.2 安全加固清单

- [ ] 修改JWT密钥为随机值
- [ ] 设置 `database-schema-update: false`
- [ ] 关闭debug日志
- [ ] 配置HTTPS
- [ ] 启用Redis密码认证
- [ ] MySQL只开放内网访问
- [ ] 配置防火墙规则

## 7. 默认账号

| 角色 | 账号 | 密码 | 说明 |
|------|------|------|------|
| 管理员 | admin | admin123 | 超级管理员，拥有所有权限 |
| 普通用户 | ry | admin123 | 示例用户 |

**生产环境请务必修改默认密码。**
