# API 接口文档

## 基础信息

- **网关地址：** `http://localhost:8080`
- **用户服务：** `http://localhost:8081`
- **统一响应格式：**
  ```json
  {
    "code": 200,
    "msg": "success",
    "data": {}
  }
  ```

---

## 网关路由规则

| 路径前缀 | 目标服务 | 端口 |
|----------|----------|------|
| `/users/**` | user-service | 8081 |
| `/courses/**` | course-service | 8082 |
| `/orders/**` | trade-service | 8083 |
| `/chat/**` | ai-service | 8084 |
| `/sessions/**` | ai-service | 8084 |

**鉴权规则：**
- 需要 Token 的路径：所有路径（除白名单外）
- 白名单（不需要 Token）：`/users/login`、`/users/register`、`/error/**`
- Token 格式：`Authorization: Bearer <jwt-token>`
- 网关解析 Token 后，将 `userId` 通过 `user-id` 请求头传递给下游服务

**访问示例：**
```bash
# 通过网关注册（不需要 Token）
curl -X POST http://localhost:8080/users/register \
  -H "Content-Type: application/json" \
  -d '{"username":"zhangsan","password":"123456","nickname":"张三"}'

# 通过网关登录（不需要 Token）
curl -X POST http://localhost:8080/users/login \
  -H "Content-Type: application/json" \
  -d '{"username":"zhangsan","password":"123456"}'

# 通过网关访问受保护接口（需要 Token）
curl -X GET http://localhost:8080/users/me \
  -H "Authorization: Bearer <token>"
```

---

## edu-user 用户服务

### 1. 用户注册

- **端点：** `POST /users/register`
- **认证：** 不需要 Token
- **请求体：**
  ```json
  {
    "username": "zhangsan",
    "password": "123456",
    "nickname": "张三"
  }
  ```
- **请求示例：**
  ```bash
  curl -X POST http://localhost:8081/users/register \
    -H "Content-Type: application/json" \
    -d '{"username":"zhangsan","password":"123456","nickname":"张三"}'
  ```
- **响应示例：**
  ```json
  {
    "code": 200,
    "msg": "success",
    "data": null
  }
  ```
- **错误码：**
  | code | 说明 |
  |------|------|
  | 500 | 用户名已存在 |

---

### 2. 用户登录

- **端点：** `POST /users/login`
- **认证：** 不需要 Token
- **请求体：**
  ```json
  {
    "username": "zhangsan",
    "password": "123456"
  }
  ```
- **请求示例：**
  ```bash
  curl -X POST http://localhost:8081/users/login \
    -H "Content-Type: application/json" \
    -d '{"username":"zhangsan","password":"123456"}'
  ```
- **响应示例：**
  ```json
  {
    "code": 200,
    "msg": "success",
    "data": {
      "token": "eyJhbGciOiJIUzI1NiJ9...",
      "userId": 1,
      "username": "zhangsan",
      "nickname": "张三"
    }
  }
  ```
- **错误码：**
  | code | 说明 |
  |------|------|
  | 500 | 用户名或密码错误 |

---

### 3. 获取当前用户信息

- **端点：** `GET /users/me`
- **认证：** 需要 Token（通过网关）
- **请求示例：**
  ```bash
  curl -X GET http://localhost:8081/users/me \
    -H "user-id: 1"
  ```
- **响应示例：**
  ```json
  {
    "code": 200,
    "msg": "success",
    "data": {
      "id": 1,
      "username": "zhangsan",
      "nickname": "张三",
      "phone": null,
      "balance": 0.00,
      "role": "USER"
    }
  }
  ```

---

### 4. 根据 ID 查询用户

- **端点：** `GET /users/{id}`
- **认证：** 不需要 Token（Feign 内部调用）
- **路径参数：**
  | 参数 | 类型 | 说明 |
  |------|------|------|
  | id | Long | 用户 ID |
- **请求示例：**
  ```bash
  curl -X GET http://localhost:8081/users/1
  ```
- **响应示例：**
  ```json
  {
    "code": 200,
    "msg": "success",
    "data": {
      "id": 1,
      "username": "zhangsan",
      "nickname": "张三",
      "phone": null,
      "balance": 0.00,
      "role": "USER"
    }
  }
  ```
