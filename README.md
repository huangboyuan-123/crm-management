# CRM Management System

企业级 CRM 客户关系管理系统，基于 Spring Boot + MyBatis + Element UI + Vue.js 构建。

## 技术栈

| 层级 | 技术 |
|------|------|
| 后端框架 | Spring Boot 2.5.2 |
| ORM | MyBatis + PageHelper |
| 数据库 | MySQL 8.x |
| 缓存 | Redis |
| 前端框架 | Vue.js + Element UI |
| 页面模板 | Thymeleaf |
| 图表 | ECharts |
| 构建工具 | Maven |

## 功能模块

- **系统管理** — 账号管理、职位管理、操作日志
- **客户管理** — 客户列表、标签管理、部门管理、公海池
- **销售管理** — 跟进记录、订单管理、回款管理、产品管理
- **数据分析** — 客户分布、销售漏斗、月度趋势、产品排名
- **通知消息** — 消息推送、已读标记

## 快速开始

```bash
# 配置数据库
# 修改 src/main/resources/application.yml 中的数据库连接信息

# 启动 Redis（默认 localhost:6379）

# 启动应用
mvn spring-boot:run
```

访问 `http://localhost:8090/`，默认账号 `admin` / `123456`。

## 项目结构

```
src/main/java/com/ruiyi/
├── controller/    # REST 控制器
├── service/       # 业务逻辑层
├── mapper/        # MyBatis 数据访问层
├── domain/        # 实体类
├── dto/           # 数据传输对象
├── config/        # Spring 配置
├── interceptor/   # 认证拦截器
├── aspect/        # AOP 操作日志
├── task/          # 定时任务
└── utils/         # 工具类
```

## License

MIT
