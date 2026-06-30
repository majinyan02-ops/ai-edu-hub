# Changelog

## [0.4.0] - 2026-06-30

### Added
- 课程服务（edu-course）：CRUD + ES 搜索 + 库存管理
- CourseService：课程分页列表、详情、创建、更新、发布
- CourseSearchService：ES 全文搜索，支持关键词高亮、分类过滤
- RabbitMQConfig：课程变更消息队列配置
- Redisson 分布式锁防超卖（@Lock 注解）
- 课程发布时同步 ES 索引 + 发送 MQ 通知
- sql/init.sql：追加 course、course_chapter 建表语句
- docs/api-guide.md：追加课程服务 10 个端点

---

## [0.3.0] - 2026-06-29

### Added
- API 网关（edu-gateway）：JWT 鉴权 + 请求路由
- AuthFilter：全局过滤器，解析 Bearer Token，提取 userId 传给下游
- AuthProperties：可配置的白名单路径
- 路由规则：users → user-service, courses → course-service, orders → trade-service, chat/sessions → ai-service
- docs/api-guide.md：追加网关路由规则文档

---

## [0.2.0] - 2026-06-29

### Added
- 用户服务（edu-user）：注册、登录、JWT 签发与解析
- JwtUtil：基于 jjwt 0.12.x 的 JWT 工具类
- UserService：用户注册（BCrypt 加密）、登录（密码验证 + Token 签发）、用户查询、余额扣减
- UserController：4 个 REST 端点（register、login、me、{id}）
- sql/init.sql：用户表建表语句
- docs/api-guide.md：用户服务 API 文档
- docs/faq.md：常见问题文档

---

## [0.1.0] - 2026-06-29

### Added
- 项目骨架：父 POM + 7 个模块
- edu-common 共享库：统一响应、异常处理、工具类、配置（25 个 Java 文件）
- edu-api Feign 接口 + 共享 DTO（9 个 Java 文件）
- docs/architecture.md：架构设计文档
- docs/dev-guide.md：开发环境指南
- docs/database.md：数据库设计文档
- README.md 初稿
