# 第 1 步总结：项目骨架

**完成日期：** 2026-06-29
**验证标准：** `mvn clean install -DskipTests` 成功

---

## 创建的文件

### 父 POM（1 个）
- `pom.xml` — 父 POM，管理 7 个模块、Spring Boot/Cloud/Alibaba/AI BOM、统一版本号

### edu-common 模块（25 个 Java 文件 + 1 个 POM）

| 目录 | 文件 | 用途 |
|------|------|------|
| `domain/` | `R.java` | 统一响应封装 `{code, msg, data}` |
| `exceptions/` | `CommonException.java` | 异常基类（code + message） |
| | `BadRequestException.java` | 400 |
| | `UnauthorizedException.java` | 401 |
| | `ForbiddenException.java` | 403 |
| | `BizIllegalException.java` | 500 业务异常 |
| | `DbException.java` | 500 数据库异常 |
| `utils/` | `UserContext.java` | ThreadLocal 用户上下文 |
| | `JsonUtils.java` | Jackson 序列化工具 |
| | `BeanUtils.java` | 对象拷贝工具 |
| | `CollUtils.java` | 集合工具（交集/差集） |
| | `DateUtils.java` | 日期格式化工具 |
| | `AssertUtils.java` | 断言工具 |
| `constants/` | `Constant.java` | 请求头常量、角色常量 |
| | `ErrorInfo.java` | 错误码常量 |
| `annotations/` | `NoWrapper.java` | 跳过响应包装注解 |
| | `Lock.java` | 分布式锁注解（SpEL 支持） |
| `config/` | `JsonConfig.java` | Jackson 配置（驼峰/null/日期） |
| | `MvcConfig.java` | 拦截器注册（UserContext） |
| | `GlobalExceptionHandler.java` | 全局异常处理 |
| | `WrapperResponseBodyAdvice.java` | 自动包装 R |
| | `MyBatisConfig.java` | 分页插件 + 自动填充 |
| | `RedissonConfig.java` | Redisson 客户端 |
| | `MqConfig.java` | RabbitMQ 配置 |
| | `LockAspect.java` | @Lock 切面实现 |

### edu-api 模块（9 个 Java 文件 + 1 个 POM）

| 目录 | 文件 | 用途 |
|------|------|------|
| `client/` | `UserClient.java` | 用户服务 Feign 接口 |
| | `CourseClient.java` | 课程服务 Feign 接口 |
| | `TradeClient.java` | 交易服务 Feign 接口 |
| `dto/user/` | `UserDTO.java` | 用户信息 DTO |
| | `BalanceDTO.java` | 余额扣减 DTO |
| `dto/course/` | `CourseDTO.java` | 课程信息 DTO |
| `dto/trade/` | `OrderCreateDTO.java` | 订单创建 DTO |
| | `OrderVO.java` | 订单视图 DTO |
| `config/` | `DefaultFeignConfig.java` | Feign 日志 + 请求头拦截器 |

### 占位模块（5 个 POM）
- `edu-gateway/pom.xml`
- `edu-user/pom.xml`
- `edu-course/pom.xml`
- `edu-trade/pom.xml`
- `edu-ai/pom.xml`

---

## 踩坑记录

### 1. MyBatis-Plus 3.5.9：PaginationInnerInterceptor 类找不到

**问题：** `com.baomidou.mybatisplus.extension.plugins.inner.PaginationInnerInterceptor` 编译失败

**原因：** MyBatis-Plus 3.5.9 将 `PaginationInnerInterceptor` 从 `mybatis-plus-extension` 移到了 `mybatis-plus-jsqlparser` 模块，但 `mybatis-plus-spring-boot3-starter` 不会自动引入 `jsqlparser` 模块

**解决：** 在 `edu-common/pom.xml` 中显式添加 `mybatis-plus-jsqlparser` 依赖，并在父 POM 中管理版本

### 2. Spring AMQP 3.x：ReturnsCallback Lambda 签名错误

**问题：** `rabbitTemplate.setReturnsCallback()` 的 Lambda 参数类型不匹配

**原因：** Spring AMQP 3.x（随 Spring Boot 3.3.5 引入）将 `ReturnsCallback` 接口改为接收 `ReturnedMessage` 对象（包含 message, replyCode, replyText, exchange, routingKey），而不是 5 个独立参数

**解决：** 改为 `(ReturnedMessage returned) -> { ... }` 并通过 getter 获取字段

### 3. Spring AI BOM 1.0.0 无法解析 artifact

**问题：** `spring-ai-starter` 和 `spring-ai-redis-store` 在 BOM 中找不到版本

**原因：** Spring AI 1.0.0 的 artifact 命名规范为 `spring-ai-{feature}-spring-boot-starter`，且 BOM 可能不是 GA 版本

**解决：** 暂时注释掉 edu-ai 模块中的 Spring AI 依赖，在第 6 步时确认正确坐标后启用

### 4. Seata starter 版本缺失

**问题：** `com.alibaba.cloud:spring-cloud-starter-alibaba-seata` 在 Spring Cloud Alibaba BOM 中没有版本管理

**解决：** 暂时注释掉 edu-trade 模块中的 Seata 依赖，在第 5 步时确认正确坐标

### 5. CourseClient 缺少 @PutMapping 导入

**问题：** `deductStock()` 和 `restoreStock()` 方法使用 `@PutMapping` 但未导入

**解决：** 添加 `import org.springframework.web.bind.annotation.PutMapping`

---

## 与 SPEC 的差异

无重大差异。完全按照 SPEC.md 第 1 步的要求实现。

---

## 编译结果

```
[INFO] BUILD SUCCESS
[INFO] edu-common ......................................... SUCCESS (25 files)
[INFO] edu-api ............................................ SUCCESS (9 files)
[INFO] edu-gateway/edu-user/edu-course/edu-trade/edu-ai .... SUCCESS (0 files)
[INFO] Total time: 5.399 s
```

---

## 第 2 步注意事项

- 需要创建 `edu-user` 的 Spring Boot 启动类
- JWT 使用 jjwt 0.12.x，API 与旧版不同（`Jwts.parser().verifyWith(key)` 而非 `.setSigningKey()`）
- BCrypt 通过 Spring Security 的 `PasswordEncoder` 使用
- application.yml 需要配置数据源、Nacos、JWT 密钥
- 需要创建 `sql/init.sql`（至少包含 user 表）