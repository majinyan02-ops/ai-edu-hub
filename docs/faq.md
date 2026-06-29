# 常见问题 FAQ

## 环境启动类问题

### Q1: MySQL 连接失败 `Communications link failure`

**原因：** MySQL 服务未启动或端口配置错误

**解决：**
1. 确认 MySQL 已启动：`netstat -ano | findstr 3306`
2. 检查 `application.yml` 中的 `url`、`username`、`password`
3. 确认数据库 `edu_hub` 已创建

---

### Q2: Nacos 连接失败 `Connection refused`

**原因：** Nacos 服务未启动

**解决：**
1. 启动 Nacos：`startup.cmd -m standalone`（单机模式）
2. 访问 `http://localhost:8848/nacos` 确认服务正常
3. 检查 `application.yml` 中 `spring.cloud.nacos.discovery.server-addr`

---

## 常见报错

### Q3: `用户名已存在` 注册失败

**原因：** 数据库中已存在相同用户名

**解决：** 更换用户名，或直接操作数据库删除旧记录

---

### Q4: `用户名或密码错误` 登录失败

**原因：** 用户名不存在或密码不匹配

**解决：**
1. 确认用户名拼写正确
2. 密码使用 BCrypt 加密存储，不能直接查库比对
3. 通过注册接口创建新用户后再登录

---

### Q5: Token 解析失败 401

**原因：** Token 过期或格式错误

**解决：**
1. Token 默认有效期 24 小时，过期需重新登录
2. 确保请求头格式为 `Authorization: Bearer <token>`
3. 通过网关访问时，网关会解析 Token 并传递 `user-id` 请求头

---

## 调试技巧

### Q6: 如何直接访问用户服务（绕过网关）

直接访问 `http://localhost:8081`，通过请求头 `user-id` 模拟已登录用户：

```bash
curl -H "user-id: 1" http://localhost:8081/users/me
```

### Q7: 网关返回 401 但 Token 看起来正确

**原因：** JWT 密钥不一致（网关和用户服务使用不同的 secret）

**解决：** 确认 `edu-gateway/application.yml` 和 `edu-user/application.yml` 中 `tj.jwt.secret` 完全一致

---

### Q8: 网关路由转发失败 `502 Bad Gateway`

**原因：** 目标服务未启动或 Nacos 中未注册

**解决：**
1. 确认目标服务已启动（如 user-service 端口 8081）
2. 确认 Nacos 控制台中服务已注册
3. 检查路由配置的 `uri: lb://user-service` 是否正确

---

### Q9: 如何查看 JWT Token 内容

使用 [jwt.io](https://jwt.io/) 在线解析 Token，查看 payload 中的 `sub`（userId）和 `role` 字段
