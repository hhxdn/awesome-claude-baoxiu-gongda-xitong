# 通用报修工单管理系统

轻量化线上报修解决方案，专为企业园区、学校、医院、厂区等单位设计，实现**报修 → 派单 → 维修 → 验收**完整闭环。

## 项目结构

```
awesome-claude-baoxiu-gongda-xitong/
├── repair-work-order-system/      # Spring Boot 后端
│   ├── src/main/java/com/repair/  # Java 源码
│   ├── src/main/resources/        # 配置文件 & SQL
│   └── pom.xml                    # Maven 配置
├── admin-console/                 # Vue 3 + Element Plus 管理后台
├── mini-program-reporter/         # 微信小程序 - 报修人端
├── mini-program-repairer/         # 微信小程序 - 维修人员端
├── openspec/                      # 项目规格文档
└── README.md                      # 本文件
```

## 技术栈

| 层级 | 技术 | 说明 |
|------|------|------|
| 后端框架 | Spring Boot 3.1.5 | Java 17, Maven |
| ORM | MyBatis Plus 3.5.3 | 数据库访问 |
| 数据库 | MySQL 5.7+ | 主数据库，Flyway 迁移 |
| 认证 | JWT + 微信 OAuth | PC + 小程序双通道 |
| 管理后台 | Vue 3 + Element Plus + ECharts | Vite 构建 |
| 小程序 | 微信原生 | 报修人端 + 维修人员端 |

## 快速开始

### 后端

```bash
cd repair-work-order-system
# 配置 src/main/resources/application.yml 中数据库连接
mvn clean package
java -jar target/repair-work-order-system-1.0.0.jar
```

### PC 管理后台

```bash
cd admin-console
npm install
npm run dev
```

### 小程序

使用微信开发者工具打开 `mini-program-reporter/` 或 `mini-program-repairer/` 目录。

## 相关文档

- [后端部署指南](repair-work-order-system/DEPLOYMENT.md)
- [API 接口文档](repair-work-order-system/API_DOCUMENTATION.md)
- [OpenSpec 规格文档](openspec/)
