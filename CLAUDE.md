# CLAUDE.md

## 项目概述

**ai-edu-hub** 是一个 AI 驱动的在线教育平台（Java 后端简历项目），采用 Spring Cloud 微服务 + Spring AI 多智能体架构。

**业务闭环：** 用户注册登录 → 浏览搜索课程 → AI 对话推荐课程 → 下单购买 → 订单管理

**技术栈：** Java 17 / Spring Boot 3.3.5 / Spring Cloud 2023.0.3 / Spring Cloud Alibaba 2023.0.3.2 / Nacos / MyBatis-Plus 3.5.9 / MySQL 8.0 / Redis 7.x / Elasticsearch 7.12.1 / RabbitMQ 3.x / Seata 1.5.1 / XXL-Job 2.3.1 / Spring AI 1.0.0 / DashScope（通义千问）

---

## ⚠️ 文档纪律（最高优先级）

**文档与代码是同一交付物，不允许"先写代码后补文档"。**

### 每次对话必须执行

1. **对话开始时**：读取 `docs/DOCUMENTATION.md`，确认当前开发步骤对应的文档任务
2. **写代码前**：确认相关文档是否已创建/更新
3. **开发步骤完成后**：逐项核对 `docs/DOCUMENTATION.md` 中的对照表，将完成的文档状态从 `⬜ 待完成` 改为 `✅ 已完成`
4. **如果文档任务未完成**：主动提醒并询问是否现在完成

### 每步完成后的总结（防丢失）

**每个开发步骤完成后，必须创建 `docs/steps/STEP-{N}-summary.md`**，记录：
- 创建的文件清单（含路径）
- 踩坑记录（问题 → 原因 → 解决方案）
- 与 SPEC 的差异（如有）
- 下一步注意事项

> 步骤总结目录：`docs/steps/`，已完成的总结：[`STEP-1-summary.md`](docs/steps/STEP-1-summary.md)

### 文档清单速查

| 文档 | 路径 | 触发时机 |
|------|------|----------|
| README | `README.md` | 第 1 步初稿 → 第 7 步定稿 |
| 架构设计 | `docs/architecture.md` | 第 1 步 |
| API 文档 | `docs/api-guide.md` | 第 2-6 步逐模块追加 |
| 开发环境 | `docs/dev-guide.md` | 第 1 步 |
| 数据库设计 | `docs/database.md` | 第 1 步 |
| AI 智能体设计 | `docs/ai-agent-design.md` | 第 6 步 |
| 部署指南 | `docs/deploy-guide.md` | 第 7 步 |
| FAQ | `docs/faq.md` | 第 2 步起积累 |
| CHANGELOG | `CHANGELOG.md` | 每个里程碑 |
| 面试准备 | `docs/interview-prep.md` | 第 7 步 |

> 详细要求见 [`docs/DOCUMENTATION.md`](docs/DOCUMENTATION.md)

---

## 项目结构

```
ai-edu-hub/
├── pom.xml                    # 父 POM，groupId=com.eduhub
├── edu-common/                # 共享库：R.java、异常、工具类、自动配置
├── edu-api/                   # Feign 接口 + 共享 DTO
├── edu-gateway/               # API 网关（8080）
├── edu-user/                  # 用户服务（8081）
├── edu-course/                # 课程服务（8082）
├── edu-trade/                 # 交易服务（8083）
├── edu-ai/                    # AI 服务（8084）
├── sql/                       # DDL + 种子数据
└── docs/                      # 文档
```

---

## 开发顺序（7 步）

| 步骤 | 内容 | 验证标准 |
|------|------|----------|
| 1 | 项目骨架：父 POM + edu-common + edu-api | `mvn clean install -DskipTests` |
| 2 | 用户服务：注册/登录/JWT | 注册 → 登录 → 获取 Token |
| 3 | 网关：JWT 鉴权 + 路由 | 网关转发 → 登录 → 访问受保护接口 |
| 4 | 课程服务：CRUD + ES 搜索 + 库存 | 创建课程 → 发布 → ES 搜索 → 扣库存 |
| 5 | 交易服务：订单 + Seata + XXL-Job | 下单 → 回滚测试 → 超时取消 |
| 6 | AI 服务：多智能体 + SSE + RAG | AI 对话 → 意图路由 → 推荐 → 下单引导 |
| 7 | 集成测试 + README 定稿 | 端到端闭环 + 10 项验收标准 |

---

## 开发约定

### 代码规范
- **包名：** `com.eduhub.<module>`
- **父 POM groupId：** `com.eduhub`
- **配置文件前缀：** `tj.*`（如 `tj.jwt`、`tj.ai`）
- **端口：** Gateway 8080, User 8081, Course 8082, Trade 8083, AI 8084
- **统一响应：** `R<T>` 封装 `{code, msg, data}`，Controller 自动包装（`@NoWrapper` 除外）
- **异常处理：** 继承 `CommonException`，由 `GlobalExceptionHandler` 统一处理
- **用户上下文：** `UserContext`（ThreadLocal），网关解析 JWT 后通过 `user-id` 请求头传递
- **日期格式：** `yyyy-MM-dd HH:mm:ss`

### 模块间调用
- 服务间调用使用 **OpenFeign**，接口定义在 `edu-api` 模块
- 请求头 `user-id` 由 Feign 拦截器自动传递
- 分布式事务使用 **Seata AT 模式**，注解 `@GlobalTransactional`
- 分布式锁使用 `@Lock` 注解（基于 Redisson）

### 配置文件
- 每个模块的 `application.yml` 需配置：数据源、Nacos、端口
- 敏感信息（API Key、密码）使用环境变量，不硬编码
- Nacos 配置中心用于共享配置

---

## 基础设施依赖

开发前需确保以下服务可用：

| 组件 | 版本 | 端口 |
|------|------|------|
| MySQL | 8.0 | 3306 |
| Redis Stack | 7.x | 6379 |
| Elasticsearch | 7.12.1 | 9200 |
| RabbitMQ | 3.x | 5672 |
| Nacos | 2.3.x | 8848 |
| Seata Server | 1.5.1 | 8091 |
| XXL-Job Admin | 2.3.1 | 8080 |

---

## 参考资料

- 完整规格说明：[`SPEC.md`](SPEC.md)
- 文档任务清单：[`docs/DOCUMENTATION.md`](docs/DOCUMENTATION.md)