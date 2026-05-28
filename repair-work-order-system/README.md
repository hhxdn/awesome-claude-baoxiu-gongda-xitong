# 通用报修工单管理系统 - README

## 项目概述

通用报修工单管理系统是一套轻量化的线上报修解决方案，专为企业园区、学校、医院、厂区等单位设计。系统实现了报修→派单→维修→验收的完整闭环流程，支持数据统计和报表生成。

## 系统架构

### 后端
- Spring Boot 3.1.5
- MyBatis Plus 3.5.3
- MySQL 5.7+
- JWT认证
- Flyway数据库迁移

### PC管理后台
- Vue 3
- Vite
- Element Plus
- Axios
- ECharts

### 小程序
- 微信原生小程序
- 报修人小程序
- 维修人员小程序
- 离线支持

## 核心功能

### 1. 工单管理
- 工单创建、查询、修改、取消
- 工单全生命周期管理
- 工单超时预警
- 工单导出

### 2. 派单管理
- 手动派单
- 智能派单
- 派单改派
- 派单历史记录

### 3. 维修执行
- 接单/拒单
- 维修进度更新
- 现场反馈
- 完工提交
### 4. 验收评价
- 线上验收
- 满意度评价
- 多维度评分
- 评价统计

### 5. 数据统计
- 工单统计
- 故障分析
- 人员工作量
- 报表导出

### 6. 系统管理
- 组织架构管理
- 用户管理
- 角色权限管理
- 故障分类管理
- 区域管理
- 操作日志
- 数据备份

## 快速开始

### 后端启动

```bash
# 1. 克隆项目
git clone <repository>

# 2. 进入后端目录
cd repair-work-order-system

# 3. 配置数据库
# 编辑 src/main/resources/application.yml

# 4. 编译运行
mvn clean package
java -jar target/repair-work-order-system-1.0.0.jar
```

### PC管理后台启动

```bash
# 1. 进入前端目录
cd admin-console

# 2. 安装依赖
npm install

# 3. 开发环境运行
npm run dev

# 4. 生产构建
npm run build
```

### 小程序开发

使用微信开发者工具打开对应小程序目录即可开发。

## 项目结构

```
repair-work-order-system/
├── src/
│   ├── main/
│   │   ├── java/com/repair/
│   │   │   ├── controller/      # 控制器
│   │   ├── service/         # 业务逻辑
│   │   │   ├── mapper/          # 数据访问
│   │   │   ├── entity/          # 实体类
│   │   │   ├── dto/             # 数据传输对象
│   │   │   ├── vo/           # 视图对象
│   │   │   ├── config/          # 配置类
│   │   │   ├── security/        # 安全相关
│   │   │   ├── exception/       # 异常处理
│   │   │   └── util/            # 工具类
│   │   └── resources/
│   │       ├── application.yml  # 应用配置
│   │       └── db/migration/    # 数据库迁移脚本
│   └── test/              # 测试代码
├── admin-console/               # PC管理后台
├── mini-program-reporter/       # 报修人小程序
├── mini-program-repairer/       # 维修人员小程序
├── pom.xml                 # Maven配置
└── README.md                    # 本文件
```

## 技术栈

| 层级 | 技术 | 版本 |
|------|------|------|
| 后端框架 | Spring Boot | 3.1.5 |
| ORM框架 | MyBatis Plus | 3.5.3 |
| 数据库 | MySQL | 5.7+ |
| 认证 | JWT | 0.12.3 |
| 前端框架 | Vue | 3.3.4 |
| 构建工具 | Vite | 4.4.9 |
| UI库 | Element Plus | 2.4.0 |
| 图表库 | ECharts | 5.4.2 |

## 部署指南

详见 [DEPLOYMENT.md](./DEPLOYMENT.md)

## API文档

详见 [API_DOCUMENTATION.md](./API_DOCUMENTATION.md)

## 许可证

MIT License

## 联系方式

如有问题或建议，请联系技术支持团队。
