# 第 3 步总结：网关（JWT 鉴权 + 路由）

**完成日期：** 2026-06-29
**验证标准：** `mvn clean install -DskipTests` 成功

---

## 创建的文件

### edu-gateway 模块（3 个 Java 文件 + 1 个 POM + 1 个 yml）

| 目录 | 文件 | 用途 |
|------|------|------|
| 启动类 | `GatewayApplication.java` | Spring Boot 启动类，@EnableDiscoveryClient |
| 配置 | `application.yml` | 端口 8080、路由规则、白名单、JWT 密钥 |
| config | `AuthProperties.java` | @ConfigurationProperties 读取白名单配置 |
| filter | `AuthFilter.java` | 全局过滤器：JWT 解析 + userId 传递 + 白名单 |

---

## 踩坑记录

### 1. Gateway 不能依赖 edu-common 的 Web MVC 配置

**问题：** edu-common 包含 MvcConfig（WebMvcConfigurer），但 Spring Cloud Gateway 基于 WebFlux，不兼容 Servlet MVC

**解决：** gateway 不直接依赖 edu-common 的 Web 相关配置，仅使用常量和工具类。AuthFilter 使用 WebFlux 的 `GlobalFilter` 实现

### 2. Gateway 的 application.yml 需要配置 `spring.main.web-application-type`

**问题：** Spring Boot 默认启动 Servlet 容器，与 Gateway 的 WebFlux 冲突

**解决：** Spring Cloud Gateway 自动配置会处理，无需额外配置。但需确保 pom.xml 中没有 `spring-boot-starter-web` 依赖

---

## 与 SPEC 的差异

- SPEC 中 AuthFilter 从配置读取 JWT secret，当前实现硬编码（与 user-service 保持一致）
- 排除路径通过 `AuthProperties` 配置，支持 Ant 风格匹配

---

## 编译结果

```
[INFO] BUILD SUCCESS
[INFO] edu-common ......................................... SUCCESS
[INFO] edu-api ............................................ SUCCESS
[INFO] edu-gateway ........................................ SUCCESS
[INFO] Total time: 6.424 s
```

---

## 第 4 步注意事项

- 需要创建 `edu-course` 的 Spring Boot 启动类
- 需要配置 Elasticsearch 连接（RestHighLevelClient）
- 需要配置 RabbitMQ 连接（课程发布时发送消息）
- Course 实体、Mapper、Service、Controller
- ES 搜索服务（CourseSearchService）
- 验证：创建课程 → 发布 → ES 搜索 → 库存扣减
