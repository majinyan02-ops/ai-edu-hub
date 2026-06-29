# 第 2 步总结：用户服务

**完成日期：** 2026-06-29
**验证标准：** `mvn clean install -DskipTests` 成功

---

## 创建的文件

### edu-user 模块（11 个 Java 文件 + 1 个 POM + 1 个 yml）

| 目录 | 文件 | 用途 |
|------|------|------|
| 启动类 | `UserApplication.java` | Spring Boot 启动类，@MapperScan + @EnableFeignClients |
| 配置 | `application.yml` | 端口 8081、数据源、Nacos、JWT 配置 |
| entity | `User.java` | 用户实体，@TableName("user") |
| mapper | `UserMapper.java` | 继承 BaseMapper<User> |
| dto | `LoginDTO.java` | 登录请求体（username, password） |
| dto | `RegisterDTO.java` | 注册请求体（username, password, nickname） |
| vo | `UserVO.java` | 用户视图（id, username, nickname, phone, balance, role） |
| vo | `LoginVO.java` | 登录响应（token, userId, username, nickname） |
| service | `UserService.java` | 接口：register, login, getUserById, getCurrentUser, deductBalance |
| service/impl | `UserServiceImpl.java` | 实现：BCrypt 加密、JWT 签发、余额扣减 |
| controller | `UserController.java` | 4 个端点：register, login, me, {id} |
| config | `JwtUtil.java` | JWT 签发与解析（jjwt 0.12.x） |

### SQL 文件
- `sql/init.sql` — 用户表建表语句

### 文档文件
- `docs/api-guide.md` — 用户服务 API 文档（4 个端点）
- `docs/faq.md` — 常见问题文档（7 个 FAQ）
- `CHANGELOG.md` — 变更日志

---

## 踩坑记录

### 1. BCrypt 依赖选择

**问题：** 需要 BCrypt 加密密码，但不想引入 spring-boot-starter-security 的自动配置

**解决：** 只引入 `spring-security-crypto` 依赖，手动创建 `BCryptPasswordEncoder`，避免 Security 自动配置干扰

---

## 与 SPEC 的差异

- SPEC 中 `deductBalance` 方法由 Feign 接口 `UserClient` 调用，当前步骤暂未测试 Feign 调用（需等网关完成）
- JWT 密钥通过 `application.yml` 配置，生产环境应使用环境变量

---

## 编译结果

```
[INFO] BUILD SUCCESS
[INFO] edu-common ......................................... SUCCESS
[INFO] edu-api ............................................ SUCCESS
[INFO] edu-user ........................................... SUCCESS
[INFO] Total time: 9.267 s
```

---

## 第 3 步注意事项

- 需要创建 `edu-gateway` 的 Spring Boot 启动类
- AuthFilter 需要 jjwt 解析 Token，需在 gateway pom.xml 中添加 jjwt 依赖
- 路由规则：`/users/**` → user-service, `/courses/**` → course-service 等
- 排除路径：`/users/login`、`/users/register` 不需要鉴权
