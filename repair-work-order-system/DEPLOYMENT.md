# 通用报修工单管理系统 - 部署指南

## 系统要求

- Java 17+
- MySQL 5.7+
- Node.js 16+
- 微信开发者账号

## 后端部署

### 1. 数据库初始化

```bash
mysql -u root -p < src/main/resources/db/migration/V1__Initial_Schema.sql
```

### 2. 配置文件

编辑 `src/main/resources/application.yml`:

```yaml
spring:
  datasource:
    url: jdbc:mysql://localhost:3306/repair_work_order
    username: root
    password: your_password
```

### 3. 编译和运行

```bash
mvn clean package
java -jar target/repair-work-order-system-1.0.0.jar
```

## PC管理后台部署

### 1. 安装依赖

```bash
cd admin-console
npm install
```

### 2. 开发环境

```bash
npm run dev
```

### 3. 生产构建

```bash
npm run build
```

## 小程序部署

### 1. 报修人小程序

- 使用微信开发者工具打开 `mini-program-reporter` 目录
- 配置AppID和AppSecret
- 上传代码到微信平台

### 2. 维修人员小程序

- 使用微信开发者工具打开 `mini-program-repairer` 目录
- 配置AppID和AppSecret
- 上传代码到微信平台

## 初始化数据

### 创建管理员账户

```sql
INSERT INTO user (username, password, real_name, status, created_at, updated_at, deleted)
VALUES ('admin', '$2a$10$...', '管理员', 1, NOW(), 0);
```

### 创建默认角色

```sql
INSERT INTO role (name, description, created_at, updated_at, deleted)
VALUES ('admin', '管理员', NOW(), NOW(), 0);
```

## 常见问题

### 1. 数据库连接失败

检查MySQL服务是否运行，确认用户名和密码正确。

### 2. 小程序无法连接后端

检查后端服务是否运行，确认API地址配置正确。

### 3. 文件上传失败

检查文件上传目录权限，确保目录存在且可写。

## 技术支持

如有问题，请联系技术支持团队。
