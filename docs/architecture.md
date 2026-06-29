# 架构设计文档

## 1. 微服务拆分决策

### 1.1 拆分原则

本项目采用 **按业务域拆分** 的策略，将系统划分为 4 个核心微服务 + 1 个网关。拆分遵循以下原则：

- **单一职责**：每个服务只负责一个业务域
- **高内聚低耦合**：服务内部高度内聚，服务间通过 Feign 接口通信
- **独立部署**：每个服务可独立构建、测试、部署
- **数据隔离**：每个服务拥有独立的数据库表，不跨服务直接访问数据库

### 1.2 服务职责

```
┌─────────────────────────────────────────────────────────┐
│                     API Gateway (:8080)                  │
│              JWT 鉴权 · 路由转发 · 限流                  │
└──────┬──────────────┬──────────────┬──────────────────┘
       │              │              │
       ▼              ▼              ▼
┌──────────────┐ ┌──────────────┐ ┌──────────────┐ ┌──────────────┐
│  User Service│ │Course Service│ │ Trade Service│ │  AI Service  │
│    (:8081)   │ │   (:8082)    │ │   (:8083)    │ │   (:8084)    │
├──────────────┤ ├──────────────┤ ├──────────────┤ ├──────────────┤
│ · 注册       │ │ · 课程 CRUD  │ │ · 订单管理   │ │ · 意图路由   │
│ · 登录       │ │ · ES 搜索    │ │ · 预下单     │ │ · 课程推荐   │
│ · JWT 签发   │ │ · 库存管理   │ │ · 分布式事务 │ │ · 课程咨询   │
│ · 用户信息   │ │ · 章节管理   │ │ · 超时取消   │ │ · 购买引导   │
│ · 余额管理   │ │ · ES 索引同步│ │ · 支付模拟   │ │ · SSE 流式   │
└──────────────┘ └──────────────┘ └──────────────┘ └──────────────┘
       │              │              │              │
       └──────────────┴──────────────┴──────────────┘
                            │
              ┌─────────────┴─────────────┐
              │       Nacos 注册中心       │
              │   服务发现 · 配置管理      │
              └───────────────────────────┘
```

### 1.3 为什么不合并某些服务？

| 方案 | 决策 | 理由 |
|------|------|------|
| 用户 + 交易合并？ | ❌ 不合并 | 交易涉及分布式事务，独立部署便于 Seata 管理 |
| 课程 + AI 合并？ | ❌ 不合并 | AI 服务有独立的向量存储和模型调用，资源需求不同 |
| 课程 + 搜索合并？ | ✅ 已合并 | ES 搜索是课程服务的子功能，不独立成服务 |

---

## 2. 服务间调用关系

```mermaid
sequenceDiagram
    participant GW as Gateway
    participant U as User Service
    participant C as Course Service
    participant T as Trade Service
    participant AI as AI Service
    participant MQ as RabbitMQ

    Note over GW,AI: 下单流程（跨 3 个服务）
    GW->>T: POST /orders
    T->>C: Feign: deductStock(courseId)
    C-->>T: 扣减成功
    T->>U: Feign: deductBalance(userId, amount)
    U-->>T: 扣减成功
    T->>T: 保存订单
    T->>MQ: 发送订单创建消息
    T-->>GW: 下单成功

    Note over GW,AI: 课程发布流程
    GW->>C: PUT /courses/{id}/publish
    C->>C: 更新状态为 PUBLISHED
    C->>C: 同步 ES 索引
    C->>MQ: 发送课程变更消息
    C-->>GW: 发布成功

    Note over GW,AI: AI 对话流程
    GW->>AI: POST /chat (SSE)
    AI->>AI: RouteAgent 意图路由
    AI->>AI: 调用对应 Agent
    AI->>C: Feign: getCourseById(id)
    C-->>AI: 课程信息
    AI->>T: Feign: createOrder(dto)
    T-->>AI: 订单确认
    AI-->>GW: SSE 流式响应
```

---

## 3. 技术选型理由

| 技术 | 选型理由 |
|------|----------|
| **Spring Boot 3.3.5** | 最新稳定版，支持 GraalVM 原生编译、虚拟线程 |
| **Spring Cloud Gateway** | 基于 Reactor 的响应式网关，性能优于 Zuul |
| **Nacos** | 阿里开源，同时支持注册中心和配置中心，比 Eureka + Config 更简洁 |
| **MyBatis-Plus 3.5.9** | 零 SQL 的 CRUD，分页插件，MetaObjectHandler 自动填充 |
| **MySQL 8.0** | 关系型数据存储，支持窗口函数、CTE 等高级特性 |
| **Redis 7.x + Redisson** | Redisson 提供分布式锁、分布式集合等高级功能 |
| **Redis Stack** | 支持向量搜索，替代独立的向量数据库（如 Milvus），降低架构复杂度 |
| **Elasticsearch 7.12.1** | 成熟的全文搜索引擎，RestHighLevelClient 稳定 |
| **RabbitMQ 3.x** | 消息队列，课程变更通知、订单事件解耦 |
| **Seata 1.5.1** | AT 模式对业务无侵入，只需加 `@GlobalTransactional` 注解 |
| **XXL-Job 2.3.1** | 轻量级分布式任务调度，可视化控制台，比 Quartz 更易运维 |
| **Spring AI 1.0.0** | Spring 官方 AI 框架，统一抽象屏蔽不同 LLM 提供商差异 |
| **DashScope** | 阿里云灵积平台，通义千问模型，国内访问稳定，价格实惠 |
| **jjwt 0.12.x** | 轻量级 JWT 库，无额外依赖 |

---

## 4. 数据流设计

### 4.1 用户请求流程

```
浏览器 ──HTTPS──▶ Gateway (:8080)
                    │
                    ├─ 解析 Authorization Header → 提取 Bearer Token
                    ├─ jjwt 解析 Token → 获取 userId
                    ├─ 将 userId 写入 user-id 请求头
                    │
                    ├─ /users/**    → User Service (:8081)
                    ├─ /courses/**  → Course Service (:8082)
                    ├─ /orders/**   → Trade Service (:8083)
                    └─ /chat/**     → AI Service (:8084)
```

### 4.2 用户上下文传递

```
Gateway                         Downstream Service
┌──────────────────┐            ┌──────────────────────┐
│ AuthFilter        │            │ MvcConfig Interceptor│
│                   │            │                      │
│ JWT → userId ─────┼─user-id──▶│ 读取 user-id         │
│                   │   Header   │ → UserContext.set()  │
└──────────────────┘            └──────────────────────┘
                                         │
                                Feign 调用时：
                                DefaultFeignConfig
                                RequestInterceptor
                                → 自动传递 user-id
```

---

## 5. AI 多智能体架构

### 5.1 整体架构

```
┌─────────────────────────────────────────────────────────┐
│                    AgentServiceImpl                     │
│                    （智能体编排器）                       │
│                                                         │
│  1. 接收用户消息                                         │
│  2. RouteAgent 同步识别意图                              │
│  3. 根据意图分发到具体 Agent                             │
│  4. 返回 SSE 流                                          │
└─────────────────────────────────────────────────────────┘
         │                    │                    │
         ▼                    ▼                    ▼
┌─────────────┐    ┌──────────────┐    ┌──────────────┐
│ RouteAgent  │    │ 业务 Agent    │    │ 业务 Agent    │
│ (同步调用)   │    │ RecommendAgent│    │  BuyAgent     │
│             │    │  ConsultAgent │    │               │
│ · 无工具    │    │               │    │ · OrderTools  │
│ · 无记忆    │    │ · CourseTools │    │ · 无 RAG      │
│ · 仅分类    │    │ · RAG(Vector) │    │               │
└─────────────┘    └──────────────┘    └──────────────┘
         │
    ┌────┴────┬─────────┬──────────┐
    │         │         │          │
    ▼         ▼         ▼          ▼
RECOMMEND  CONSULT    BUY      直接回答
```

### 5.2 SSE 流式输出流程

```
ChatController
  │
  ▼
AgentServiceImpl.chat()
  │
  ├─ RouteAgent.process() — 同步获取意图
  │
  └─ Agent.processStream()
       │
       ├─ doFirst: GENERATE_STATUS.put(requestId, true)
       │
       ├─ chatClient.prompt()
       │     .user(question)
       │     .advisors(QuestionAnswerAdvisor + ChatMemory)
       │     .tools(CourseTools/OrderTools)
       │     .stream()
       │     .chatResponse()
       │
       ├─ takeWhile: GENERATE_STATUS.get(requestId) == true
       │     (支持用户停止生成)
       │
       ├─ map: ChatResponse → ChatEventVO(DATA)
       │
       ├─ doOnError: 清理状态
       │
       ├─ doOnComplete: 
       │     检查 ToolResultHolder → 追加 PARAM 事件 + STOP 事件
       │
       └─ doOnCancel: 保存部分输出到 ChatMemory
```

### 5.3 RAG 向量检索方案

```
启动时 (CourseEmbeddingRunner)
  │
  ├─ CourseClient 获取所有已发布课程
  ├─ 拼接课程文本（名称 + 描述 + 章节标题）
  ├─ DashScopeEmbeddingModel 生成向量
  └─ 存入 Redis Vector Store

运行时 (RecommendAgent / ConsultAgent)
  │
  ├─ QuestionAnswerAdvisor 拦截用户问题
  ├─ 同样用 DashScope 生成问题向量
  ├─ Redis Vector Store 相似度检索 (similarity=0.6, topK=6)
  ├─ 检索结果作为上下文注入 Prompt
  └─ LLM 基于上下文生成回答

增量更新 (CourseChangeListener)
  │
  ├─ 监听 RabbitMQ course.change.queue
  ├─ 获取变更课程 → 重新生成向量
  └─ 更新 Redis Vector Store 中的文档
```

---

## 6. 分布式事务方案

### 6.1 Seata AT 模式

```
TradeService.createOrder()  @GlobalTransactional
  │
  ├─ Step 1: courseClient.deductStock(courseId)
  │     ├─ 前置镜像：UPDATE 前保存库存快照
  │     ├─ 执行 SQL：UPDATE course SET stock = stock - 1
  │     └─ 后置镜像：UPDATE 后保存库存快照
  │
  ├─ Step 2: userClient.deductBalance(userId, amount)
  │     ├─ 前置镜像：UPDATE 前保存余额快照
  │     ├─ 执行 SQL：UPDATE user SET balance = balance - amount
  │     └─ 后置镜像：UPDATE 后保存余额快照
  │
  ├─ Step 3: orderMapper.insert(order)
  │     └─ 本地保存订单
  │
  └─ 任意步骤失败 → Seata 自动回滚：
        ├─ 根据后置镜像 → 恢复成前置镜像
        └─ undo_log 表记录回滚日志
```

### 6.2 回滚场景

| 失败步骤 | 回滚内容 |
|----------|----------|
| 扣库存成功，扣余额失败 | 恢复库存 + 订单不创建 |
| 扣库存成功，扣余额成功，保存订单失败 | 恢复库存 + 恢复余额 |
| 全部成功 | 提交事务，清理 undo_log |

---

## 7. 缓存与锁策略

### 7.1 分布式锁

```java
// 库存扣减场景
@Lock("course_stock_#{courseId}")  // SpEL 表达式
public void deductStock(Long courseId) {
    // 1. 查询库存
    // 2. 判断库存 > 0
    // 3. 扣减库存
    // 锁自动释放
}
```

- **实现**：Redisson RLock，基于 Redis
- **粒度**：按课程 ID 加锁，不同课程不互斥
- **等待时间**：默认 3 秒
- **持有时间**：默认 30 秒（自动续期）

### 7.2 缓存策略

| 场景 | 策略 | 过期时间 |
|------|------|----------|
| 用户信息 | 按 ID 缓存，更新时失效 | 30 分钟 |
| 课程详情 | 按 ID 缓存，发布/更新时失效 | 1 小时 |
| 课程列表 | 不缓存（变化频繁） | - |
| ES 搜索结果 | 不缓存（ES 本身已很快） | - |
| 向量数据 | Redis Vector Store 持久化 | 永久 |

---

## 8. 消息队列设计

```
┌──────────────┐          ┌──────────────┐
│ Course Service│          │  AI Service   │
│              │          │              │
│ 发布课程 ─────┼──MQ─────▶│ 更新向量索引  │
│ 更新课程 ─────┼──MQ─────▶│ 更新向量索引  │
│ 下线课程 ─────┼──MQ─────▶│ 删除向量索引  │
└──────────────┘          └──────────────┘

┌──────────────┐          ┌──────────────┐
│ Trade Service│          │  通知服务     │
│              │          │  (可扩展)    │
│ 订单创建 ─────┼──MQ─────▶│ 发送通知      │
│ 订单支付 ─────┼──MQ─────▶│ 发送通知      │
│ 订单取消 ─────┼──MQ─────▶│ 发送通知      │
└──────────────┘          └──────────────┘
```

**队列设计：**

| 队列 | 交换机 | 路由键 | 消费者 |
|------|--------|--------|--------|
| `course.change.queue` | `course.change.exchange` | `course.change` | AI 服务 |
| `order.event.queue` | `order.event.exchange` | `order.*` | 可扩展 |

---

## 9. 安全设计

### 9.1 认证流程

```
1. 用户注册 → 密码 BCrypt 加密存储
2. 用户登录 → 验证密码 → 签发 JWT（HS256）
   JWT 载荷：{ userId, role, exp: 24h }
3. 后续请求 → Authorization: Bearer <token>
4. Gateway AuthFilter 解析 JWT → 提取 userId → 写入 user-id 请求头
5. 下游服务通过 UserContext（ThreadLocal）读取当前用户
```

### 9.2 免认证路径

- `POST /users/login`
- `POST /users/register`
- `GET /error/**`

### 9.3 密码安全

- 存储：BCrypt 加密（不可逆）
- 传输：HTTPS（生产环境）
- 日志：不打印密码明文

---

## 10. 扩展性设计

### 10.1 水平扩展

- 所有服务无状态，可水平扩展
- Nacos 负载均衡 + 服务发现
- 分布式锁通过 Redis 保证互斥
- 分布式事务通过 Seata TC 协调

### 10.2 预留扩展点

| 扩展点 | 当前实现 | 可替换为 |
|--------|----------|----------|
| AI 模型 | DashScope 通义千问 | OpenAI / 文心一言 / 本地模型 |
| 向量存储 | Redis Vector Store | Milvus / Pinecone / pgvector |
| 搜索引擎 | Elasticsearch 7.x | ES 8.x / OpenSearch |
| 消息队列 | RabbitMQ | RocketMQ / Kafka |
| 注册中心 | Nacos | Consul / Eureka |
| 分布式事务 | Seata AT | Seata TCC / Saga |
| 定时任务 | XXL-Job | Elastic-Job / PowerJob |
| 支付 | 模拟支付 | 支付宝 / 微信支付 SDK |

---

## 参考

- [SPEC.md](../SPEC.md) — 完整技术规格
- [database.md](database.md) — 数据库设计
- [ai-agent-design.md](ai-agent-design.md) — AI 智能体详细设计