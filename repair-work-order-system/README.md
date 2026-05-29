# 报修工单系统 - 后端

Spring Boot 3.1.5 后端服务，提供 RESTful API。

## 技术栈

- Spring Boot 3.1.5
- MyBatis Plus 3.5.3
- MySQL 5.7+
- JWT 认证
- Flyway 数据库迁移
- SpringDoc OpenAPI (Swagger)

## 项目结构

```
repair-work-order-system/
├── src/main/java/com/repair/
│   ├── controller/      # 控制器
│   ├── service/         # 业务逻辑
│   ├── mapper/          # MyBatis Mapper
│   ├── entity/          # 实体类
│   ├── dto/             # 数据传输对象
│   ├── vo/              # 视图对象
│   ├── config/          # 配置类
│   ├── security/        # JWT & 权限
│   ├── exception/       # 异常处理
│   ├── interceptor/     # 拦截器
│   └── util/            # 工具类
├── src/main/resources/
│   ├── application.yml  # 应用配置
│   └── db/migration/    # Flyway 迁移脚本
├── src/test/            # 测试代码
└── pom.xml              # Maven 配置
```

## 快速开始

```bash
# 1. 配置数据库连接
# 编辑 src/main/resources/application.yml

# 2. 编译运行
mvn clean package
java -jar target/repair-work-order-system-1.0.0.jar

# 3. 访问 Swagger UI
# http://localhost:8080/swagger-ui.html
```

## API 文档

详见 [API_DOCUMENTATION.md](./API_DOCUMENTATION.md)

## 部署指南

详见 [DEPLOYMENT.md](./DEPLOYMENT.md)
