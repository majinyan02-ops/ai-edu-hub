# ai-edu-hub 项目规格说明书

## 项目概述

**ai-edu-hub** 是一个 AI 驱动的在线教育平台，核心功能是用户可以通过 AI 对话获取课程推荐、课程咨询和购买引导。项目采用 Spring Cloud 微服务架构，集成 Spring AI 多智能体系统，是 Java 后端 + AI 方向简历项目。

**业务闭环：** 用户注册登录 → 浏览搜索课程 → AI 对话推荐课程 → 下单购买 → 订单管理

---

## 技术栈

| 层次 | 技术 | 版本 |
|------|------|------|
| 语言 | Java | 17 |
| 框架 | Spring Boot | 3.3.5 |
| 微服务 | Spring Cloud | 2023.0.3 |
| 微服务 Alibaba | Spring Cloud Alibaba | 2023.0.3.2 |
| 网关 | Spring Cloud Gateway | - |
| 注册中心/配置中心 | Nacos | 2.3.x |
| ORM | MyBatis-Plus | 3.5.9 |
| 数据库 | MySQL | 8.0 |
| 缓存 | Redis + Redisson | 7.x |
| 搜索引擎 | Elasticsearch | 7.12.1 |
| 消息队列 | RabbitMQ | 3.x |
| 分布式事务 | Seata | 1.5.1 |
| 定时任务 | XXL-Job | 2.3.1 |
| AI 框架 | Spring AI | 1.0.0 |
| AI 模型 | DashScope（通义千问） | - |
| 向量存储 | Redis Vector Store | - |
| 鉴权 | jjwt | 0.12.x |
| 服务调用 | OpenFeign | - |
| 工具库 | Hutool | 5.8.36 |
| 构建 | Maven | 3.9+ |

---

## 模块结构

```
ai-edu-hub/
├── pom.xml                    # 父 POM
├── edu-common/                # 共享库
├── edu-api/                   # Feign 接口 + 共享 DTO
├── edu-gateway/               # API 网关
├── edu-user/                  # 用户服务（8081）
├── edu-course/                # 课程服务（8082）
├── edu-trade/                 # 交易服务（8083）
├── edu-ai/                    # AI 服务（8084）
├── sql/                       # 建表 + 种子数据
└── docs/                      # 文档
```

---

## 模块一：edu-common（共享库）

### 职责
提供所有微服务共用的基础能力：统一响应、异常处理、用户上下文、分布式锁、消息队列工具、MyBatis 自动填充。

### 需要实现的文件

**domain/ — 通用领域对象**
- `R.java` — 统一响应 `{code: int, msg: string, data: T}`，静态方法 `ok(T data)`、`error(int code, String msg)`。

**exceptions/ — 异常体系**
- `CommonException.java` — 基类，构造参数 `(int code, String message)`
- `BadRequestException.java` — 400，继承 CommonException
- `UnauthorizedException.java` — 401，继承 CommonException
- `ForbiddenException.java` — 403，继承 CommonException
- `BizIllegalException.java` — 500 业务异常，继承 CommonException
- `DbException.java` — 500 数据库异常，继承 CommonException

**utils/ — 工具类**
- `UserContext.java` — ThreadLocal 存储当前登录用户 ID，提供 `setUser(Long userId)`、`getUser()`、`remove()` 方法
- `JsonUtils.java` — Jackson 序列化/反序列化工具
- `BeanUtils.java` — 对象属性拷贝
- `CollUtils.java` — 集合判空、交集、差集
- `DateUtils.java` — 日期格式化、解析
- `AssertUtils.java` — 断言工具，`assertNotNull(Object, String msg)` 抛 BizIllegalException

**constants/ — 常量**
- `Constant.java` — REQUEST_ID_HEADER、USER_ID_HEADER 等
- `ErrorInfo.java` — 错误码常量

**annotations/ — 注解**
- `NoWrapper.java` — 标记在 Controller 方法上，表示不需要自动包装为 R

**config/ — 自动配置**
- `JsonConfig.java` — Jackson ObjectMapper 配置：日期格式 yyyy-MM-dd HH:mm:ss、驼峰命名、null 值不序列化
- `MvcConfig.java` — 实现 WebMvcConfigurer，添加拦截器：从请求头 `user-id` 读取并设置 UserContext，请求结束后清除
- `GlobalExceptionHandler.java` — @RestControllerAdvice，处理 CommonException 及其子类，返回 R.error()
- `WrapperResponseBodyAdvice.java` — 实现 ResponseBodyAdvice，当返回类型不是 R 且方法没有 @NoWrapper 时自动包装为 R.ok()
- `MyBatisConfig.java` — MyBatis-Plus 分页插件、MetaObjectHandler（自动填充 createTime、updateTime）
- `RedissonConfig.java` — RedissonClient Bean，读取 yml 中的 Redis 配置
- `MqConfig.java` — RabbitTemplate 配置、RabbitMqHelper 工具类（封装消息发送、重试）
- `LockAspect.java` — @Lock 注解的切面实现，基于 Redisson 的分布式锁

---

## 模块二：edu-api（API 契约）

### 职责
定义微服务间的 Feign 调用接口和共享 DTO，所有服务依赖此模块获取调用其他服务的能力。

### 需要实现的文件

**client/ — Feign 客户端**
- `client/UserClient.java` — `@FeignClient("user-service")`：
  - `UserDTO getUserById(@PathVariable Long id)`
  - `void deductBalance(@PathVariable Long userId, @RequestBody BalanceDTO dto)`
- `client/CourseClient.java` — `@FeignClient("course-service")`：
  - `CourseDTO getCourseById(@PathVariable Long id)`
  - `List<CourseDTO> getCourseListByIds(@RequestBody List<Long> ids)`
  - `void deductStock(@PathVariable Long courseId)`
  - `void restoreStock(@PathVariable Long courseId)`
- `client/TradeClient.java` — `@FeignClient("trade-service")`：
  - `OrderVO createOrder(@RequestBody OrderCreateDTO dto)`

**dto/ — 共享 DTO**
- `dto/user/UserDTO.java` — id, username, nickname, phone, balance
- `dto/user/BalanceDTO.java` — amount(扣减金额)
- `dto/course/CourseDTO.java` — id, name, description, price, coverUrl, teacherName, category, stock
- `dto/trade/OrderCreateDTO.java` — userId, courseId, amount
- `dto/trade/OrderVO.java` — id, userId, courseId, courseName, amount, status, createTime

**config/ — Feign 配置**
- `config/DefaultFeignConfig.java` — Feign 日志级别、请求拦截器（传递 user-id 请求头）

---

## 模块三：edu-gateway（API 网关）

### 职责
系统唯一入口，负责 JWT 鉴权和请求路由。所有前端请求先到网关，网关解析 JWT 后将 userId 通过请求头传递给下游服务。

### 需要实现的文件

- `GatewayApplication.java` — @SpringBootApplication + @EnableDiscoveryClient
- `filter/AuthFilter.java` — 实现 GlobalFilter, Ordered：
  - 从 `Authorization` 请求头提取 Bearer Token
  - 用 jjwt 解析 Token 获取 userId
  - 将 userId 设入 `user-id` 请求头传给下游
  - 排除路径：`/users/login`、`/users/register`、`/error/**`
  - 解析失败返回 401
- `config/AuthProperties.java` — @ConfigurationProperties("tj.auth")：`List<String> excludePaths`
- `application.yml`：
  - 端口 8080
  - 路由规则：
    - `/users/**` → `user-service`
    - `/courses/**` → `course-service`
    - `/orders/**` → `trade-service`
    - `/chat/**` → `ai-service`
    - `/sessions/**` → `ai-service`

---

## 模块四：edu-user（用户服务）

### 职责
用户注册、登录、JWT 签发与解析、用户信息管理、余额管理。

### 需要实现的文件

**启动类与配置**
- `UserApplication.java` — @SpringBootApplication + @MapperScan + @EnableDiscoveryClient + @EnableFeignClients
- `application.yml` — 端口 8081、数据源、Nacos、JWT 密钥和过期时间

**实体与数据层**
- `entity/User.java` — @TableName("user")：id, username, password, nickname, phone, balance, role, status, createTime, updateTime
- `mapper/UserMapper.java` — 继承 BaseMapper<User>

**DTO/VO**
- `dto/LoginDTO.java` — username, password
- `dto/RegisterDTO.java` — username, password, nickname
- `vo/UserVO.java` — id, username, nickname, phone, balance, role
- `vo/LoginVO.java` — token, userId, username, nickname

**业务层**
- `service/UserService.java` — 接口：register(RegisterDTO)、login(LoginDTO)、getUserById(Long)、getCurrentUser()、deductBalance(Long, BigDecimal)
- `service/impl/UserServiceImpl.java`：
  - register：校验用户名唯一 → BCrypt 加密密码 → 保存用户
  - login：查询用户 → BCrypt 验证密码 → 生成 JWT（载荷：userId、role，过期 24h）→ 返回 LoginVO
  - getUserById：查数据库 → 返回 UserVO
  - getCurrentUser：从 UserContext 获取 userId → 查数据库
  - deductBalance：扣减余额，余额不足抛 BizIllegalException

**控制器**
- `controller/UserController.java`：
  - `POST /users/register` — 注册
  - `POST /users/login` — 登录
  - `GET /users/me` — 当前用户信息
  - `GET /users/{id}` — 根据 ID 查询（Feign 用）

**JWT 工具**
- `config/JwtUtil.java` — @ConfigurationProperties("tj.jwt")：
  - `createToken(Long userId, String role)` → String
  - `parseToken(String token)` → Long userId
  - 使用 HS256 算法，jjwt 库

---

## 模块五：edu-course（课程服务）

### 职责
课程 CRUD、课程搜索（Elasticsearch）、课程库存管理、发布课程时同步 ES 索引。

### 需要实现的文件

**启动类与配置**
- `CourseApplication.java` — @SpringBootApplication + @MapperScan + @EnableDiscoveryClient + @EnableFeignClients
- `application.yml` — 端口 8082、数据源、ES 连接、RabbitMQ 连接、Seata 配置

**实体与数据层**
- `entity/Course.java` — @TableName("course")：id, name, description, price, coverUrl, teacherName, category, stock, status(DRAFT/PUBLISHED), createTime, updateTime
- `entity/CourseChapter.java` — @TableName("course_chapter")：id, courseId, title, description, orderNum
- `mapper/CourseMapper.java` — 继承 BaseMapper<Course>
- `mapper/CourseChapterMapper.java` — 继承 BaseMapper<CourseChapter>

**DTO/VO**
- `dto/CoursePageQuery.java` — keyword, category, minPrice, maxPrice, pageNo, pageSize, sortBy
- `dto/CourseSaveDTO.java` — name, description, price, coverUrl, teacherName, category, stock, chapters
- `vo/CourseVO.java` — id, name, description, price, coverUrl, teacherName, category, stock, chapters(List<ChapterVO>)
- `vo/CourseSearchVO.java` — id, name, description, price, coverUrl, teacherName, category, highlightName, highlightDesc

**业务层**
- `service/CourseService.java` — CRUD、search、deductStock、restoreStock
- `service/impl/CourseServiceImpl.java`：
  - 列表查询：MyBatis-Plus 分页 + 分类过滤
  - 全文搜索：使用 RestHighLevelClient 查询 ES，支持关键词高亮、分类过滤、价格区间
  - 发布课程：status → PUBLISHED → 同步写入 ES 索引 → 发 RabbitMQ 消息通知 AI 服务
  - 扣减库存：`@Lock("course_stock_#{courseId}")` Redisson 分布式锁防超卖
  - 恢复库存：订单取消时调用

**ES 配置**
- `config/ElasticsearchConfig.java` — RestHighLevelClient Bean，连接 ES 7.x
- `service/CourseSearchService.java` — ES 索引管理：创建索引、同步文档、搜索查询

**消息队列**
- `config/RabbitMQConfig.java` — 声明队列 `course.change.queue`、交换机 `course.change.exchange`、绑定
- 课程发布时发送消息（课程 ID）到队列

**控制器**
- `controller/CourseController.java`：
  - `GET /courses` — 分页列表
  - `GET /courses/search` — ES 全文搜索
  - `GET /courses/{id}` — 课程详情（含章节）
  - `POST /courses` — 管理员创建课程
  - `PUT /courses/{id}` — 管理员更新课程
  - `PUT /courses/{id}/publish` — 发布课程
  - `GET /courses/{id}/baseInfo` — 基础信息（Feign 用）
  - `POST /courses/batch` — 批量查询（Feign 用）

---

## 模块六：edu-trade（交易服务）

### 职责
订单创建、订单查询、订单取消、Seata 分布式事务（跨 course + user + trade）、XXL-Job 订单超时自动取消。

### 需要实现的文件

**启动类与配置**
- `TradeApplication.java` — @SpringBootApplication + @MapperScan + @EnableDiscoveryClient + @EnableFeignClients
- `application.yml` — 端口 8083、数据源、RabbitMQ、Seata、XXL-Job

**实体与数据层**
- `entity/Order.java` — @TableName("order_info")：id, userId, courseId, amount, status(UNPAID/PAID/CANCELLED), createTime, payTime
- `mapper/OrderMapper.java` — 继承 BaseMapper<Order>

**DTO/VO**
- `dto/OrderCreateDTO.java` — courseId, userId
- `vo/OrderConfirmVO.java` — courseId, courseName, amount, message
- `vo/OrderVO.java` — id, courseId, courseName, amount, status, createTime, payTime

**业务层**
- `service/OrderService.java` — prePlaceOrder、createOrder、cancelOrder、listUserOrders、cancelTimeoutOrders
- `service/impl/OrderServiceImpl.java`：
  - `prePlaceOrder(courseId)`：调用 courseClient.getCourseById → 返回 OrderConfirmVO
  - `createOrder(OrderCreateDTO)`：**核心方法，@GlobalTransactional**
    1. 调用 `courseClient.deductStock(courseId)` — 扣库存
    2. 调用 `userClient.deductBalance(userId, amount)` — 扣余额
    3. 本地保存订单（status=PAID）
    4. 发 RabbitMQ 消息通知（订单创建成功）
    5. 任意一步失败 → Seata 自动回滚所有数据
  - `cancelOrder(orderId)`：更新订单状态 → CANCELLED → 调用 courseClient.restoreStock
  - `cancelTimeoutOrders()`：查询 status=UNPAID 且 createTime 超过 15 分钟 → 批量取消 → 恢复库存

**定时任务**
- `job/OrderJobHandler.java` — XXL-Job Handler：
  - `@XxlJob("cancelTimeoutOrders")` — 每 30 秒执行一次

**控制器**
- `controller/OrderController.java`：
  - `POST /orders/pre-place` — 预下单预览
  - `POST /orders` — 确认下单（触发 Seata 分布式事务）
  - `GET /orders` — 我的订单列表
  - `POST /orders/{id}/cancel` — 手动取消订单
  - `POST /orders/{id}/pay` — 模拟支付（UNPAID → PAID）

---

## 模块七：edu-ai（AI 服务，核心亮点）

### 职责
多智能体 AI 对话系统，支持 SSE 流式输出。包含意图路由、课程推荐（RAG）、课程咨询（RAG）、购买引导四种智能体。集成 Spring AI 的 Function Calling 和 Vector Store。

### 需要实现的文件

**启动类与配置**
- `AIApplication.java` — @SpringBootApplication + @MapperScan + @EnableDiscoveryClient + @EnableFeignClients
- `application.yml` — 端口 8084、数据源、Redis、DashScope API Key、提示词、向量存储配置

**智能体框架（核心架构）**
- `agent/Agent.java` — 接口：
  ```java
  Flux<ChatEventVO> processStream(ChatDTO chatDTO);
  String process(ChatDTO chatDTO);
  AgentTypeEnum getAgentType();
  void stop(String sessionId);
  String systemMessage();
  Map<String, Object> systemMessageParams();
  Object[] tools();
  List<Advisor> advisors();
  Map<String, Object> toolContext();
  Map<String, Object> advisorParams();
  ```
- `agent/AbstractAgent.java` — 抽象基类：
  - 注入 ChatClient.Builder、ChatMemory
  - `processStream()` 实现 SSE 流式逻辑：
    ```
    doFirst: GENERATE_STATUS.put(requestId, true)
    ↓
    chatClient.prompt().user(question).advisors().tools().stream().chatResponse()
    ↓
    takeWhile: GENERATE_STATUS.get(requestId) == true
    ↓
    map: ChatResponse → ChatEventVO(DATA)
    ↓
    doOnError: GENERATE_STATUS.remove(requestId)
    ↓
    doOnComplete: 检查 ToolResultHolder → concatWith PARAM 事件 + STOP 事件
    ↓
    doOnCancel: 保存部分输出到 ChatMemory
    ```
  - 使用 ConcurrentHashMap 管理 GENERATE_STATUS
  - 使用 IdUtil.fastSimpleUUID() 生成 requestId

**具体智能体**
- `agent/RouteAgent.java` — @Component：
  - systemMessage：返回路由提示词（意图分类规则）
  - getAgentType：ROUTE
  - process()：同步调用 LLM 返回意图分类结果
  - 无 tools、无 advisors

- `agent/RecommendAgent.java` — @Component：
  - systemMessage：课程推荐提示词
  - getAgentType：RECOMMEND
  - tools：返回 CourseTools
  - advisors：QuestionAnswerAdvisor + Redis VectorStore（similarity=0.6, topK=6）
  - toolContext：传入 USER_ID、REQUEST_ID

- `agent/ConsultAgent.java` — @Component：
  - systemMessage：课程咨询提示词（含 {now} 时间占位符）
  - getAgentType：CONSULT
  - tools：返回 CourseTools
  - advisors：QuestionAnswerAdvisor + Redis VectorStore
  - systemMessageParams：传入 {"now": 当前时间}

- `agent/BuyAgent.java` — @Component：
  - systemMessage：购买引导提示词
  - getAgentType：BUY
  - tools：返回 OrderTools
  - 无 advisors

**工具（Spring AI Function Calling）**
- `tools/CourseTools.java` — @Component：
  - `@Tool(description = "根据课程ID查询课程详细信息，包括课程名称、价格、简介、章节等")`
  - `queryCourseById(@ToolParam(description = "课程ID") Long courseId, ToolContext toolContext)`
  - 实现：调用 CourseClient.getCourseById() → 存入 ToolResultHolder
  - 返回 CourseInfo 供 LLM 参考

- `tools/OrderTools.java` — @Component：
  - `@Tool(description = "为用户预下单购买课程，返回订单确认信息。用户确认后才会真正下单")`
  - `prePlaceOrder(@ToolParam(description = "课程ID列表") List<Long> courseIds, ToolContext toolContext)`
  - 实现：从 toolContext 获取 userId → 设置 UserContext → 调用 TradeClient.createOrder() → 存入 ToolResultHolder

**工具结果**
- `tools/result/CourseInfo.java` — id, name, price, description, teacherName, coverUrl, chapters
- `tools/result/PrePlaceOrder.java` — courseId, courseName, amount, message

**配置**
- `config/SpringAiConfig.java` — @Configuration：
  - `ChatClient chatClient(ChatModel, ChatMemory, Advisor...)` — 构建 ChatClient，配置默认 advisors（日志 + 记忆），不配默认 tools
  - `ChatMemory chatMemory()` — MessageWindowChatMemory，最大 100 条消息
  - `SimpleLoggerAdvisor loggingAdvisor()` — 日志 advisor
  - `MessageChatMemoryAdvisor messageChatMemoryAdvisor(ChatMemory)` — 记忆 advisor

- `config/SystemPromptConfig.java` — @ConfigurationProperties("tj.ai.prompts")：
  - 从 application.yml 加载四个智能体的系统提示词
  - 使用 AtomicReference<String> 存储，保证线程安全

- `config/ToolResultHolder.java` — @Component：
  - `ConcurrentHashMap<String, Object>` 按 requestId 存储工具调用结果
  - `put(String requestId, Object data)`、`get(String requestId)`、`remove(String requestId)`

**服务层**
- `service/ChatService.java` — 接口：
  - `Flux<ChatEventVO> chat(ChatDTO chatDTO)` — 流式对话
  - `void stop(String sessionId)` — 停止生成
  - `String chatText(ChatDTO chatDTO)` — 非流式对话
  - `static String getConversationId(Long userId)` — 生成会话 ID

- `service/impl/AgentServiceImpl.java` — 智能体编排器：
  - `chat()` 流程：
    1. 获取 RouteAgent → 调用 process() 同步获取意图
    2. 解析意图 → RECOMMEND/CONSULT/BUY/直接回答
    3. 如果是直接回答 → 直接返回 SSE 流
    4. 否则 → 根据意图找到对应 Agent → 调用 processStream()
  - `stop()`：根据 sessionId 找到 Agent → 设置 GENERATE_STATUS 为 false
  - `findAgentByType()`：从 Spring 容器中按 AgentTypeEnum 查找 Bean

- `service/ChatSessionService.java` — 会话管理
- `service/impl/ChatSessionServiceImpl.java` — 会话 CRUD

**向量初始化**
- `runner/CourseEmbeddingRunner.java` — 实现 ApplicationRunner 或 @PostConstruct：
  - 启动时通过 CourseClient 获取所有已发布课程
  - 将每门课程的内容（名称 + 描述 + 章节标题拼接）创建为 Document
  - 使用 DashScopeEmbeddingModel 生成向量嵌入
  - 存入 Redis VectorStore
  - 监听 RabbitMQ 课程变更消息 → 增量更新对应课程的向量

- `listener/CourseChangeListener.java` — @RabbitListener 监听 `course.change.queue`：
  - 收到消息 → 获取课程 → 重新生成向量 → 更新 VectorStore

**实体与数据层**
- `entity/ChatSession.java` — @TableName("chat_session")：id, userId, title, createTime, updateTime
- `mapper/ChatSessionMapper.java` — 继承 BaseMapper<ChatSession>

**DTO/VO/枚举**
- `dto/ChatDTO.java` — question(String), sessionId(String)
- `vo/ChatEventVO.java` — eventData(Object), eventType(int)
- `vo/SessionVO.java` — sessionId, title, createTime
- `enums/AgentTypeEnum.java` — ROUTE, RECOMMEND, CONSULT, BUY
- `enums/ChatEventTypeEnum.java` — DATA(1001), STOP(1002), PARAM(1003)

**控制器**
- `controller/ChatController.java`：
  - `POST /chat` — produces TEXT_EVENT_STREAM_VALUE，接受 ChatDTO，返回 Flux<ChatEventVO>，标注 @NoWrapper
  - `POST /chat/stop` — 停止生成，@RequestParam sessionId
  - `POST /chat/text` — 非流式对话，返回 R<String>
- `controller/SessionController.java`：
  - `POST /sessions` — 创建会话
  - `GET /sessions` — 我的会话列表
  - `DELETE /sessions/{id}` — 删除会话
- `controller/EmbeddingController.java`：
  - `POST /admin/embeddings/refresh` — 手动刷新所有课程向量

**提示词（application.yml）**
```yaml
tj:
  ai:
    dashscope:
      api-key: ${DASHSCOPE_API_KEY:your-api-key}
    chat-type: ROUTE
    prompts:
      route-agent: |
        你是一个智能路由助手。根据用户的输入，判断用户意图并返回对应的智能体名称。
        意图分类规则：
        - 如果用户想推荐课程、寻找适合自己的课程、想学什么 → 返回 RECOMMEND
        - 如果用户咨询课程内容、课程详情、课程大纲、课程难度 → 返回 CONSULT
        - 如果用户想购买课程、下单、支付 → 返回 BUY
        - 如果以上都不匹配 → 直接回答用户的问题
        请只返回智能体名称（RECOMMEND/CONSULT/BUY）或直接回答，不要返回其他内容。
      recommend-agent: |
        你是一个专业的课程推荐助手。根据用户的需求、兴趣和背景，从课程库中推荐最合适的课程。
        使用 queryCourseById 工具查询你不能确定的课程详细信息。
        推荐时请说明推荐理由，列出课程名称、价格和核心卖点。
        如果用户需求不明确，主动询问用户的学习目标、基础和预算。
      consult-agent: |
        你是一个课程咨询助手。回答用户关于课程的任何问题，包括课程内容、难度、适合人群、学习路径等。
        当前时间是：{now}
        使用 queryCourseById 工具查询课程详细信息，包括章节内容。
        回答要准确、详细，如果课程信息不足，如实说明并建议用户查看课程详情页。
      buy-agent: |
        你是一个课程购买助手。帮助用户完成课程购买流程。
        使用 prePlaceOrder 工具为用户生成预下单订单。
        在用户确认购买意向后，调用工具生成订单。
        请友好地引导用户完成购买，确认课程名称和价格后再下单。
```

---

## 数据库设计

### 表结构

**user** — 用户表
```sql
CREATE TABLE user (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    username VARCHAR(50) NOT NULL UNIQUE,
    password VARCHAR(255) NOT NULL COMMENT 'BCrypt加密',
    nickname VARCHAR(50),
    phone VARCHAR(20),
    balance DECIMAL(10,2) DEFAULT 0 COMMENT '账户余额',
    role VARCHAR(20) DEFAULT 'USER' COMMENT 'USER/ADMIN',
    status TINYINT DEFAULT 1 COMMENT '1-正常 0-禁用',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP,
    update_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;
```

**course** — 课程表
```sql
CREATE TABLE course (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    name VARCHAR(200) NOT NULL,
    description TEXT COMMENT '课程描述，用于RAG向量化',
    price DECIMAL(10,2) DEFAULT 0,
    cover_url VARCHAR(500),
    teacher_name VARCHAR(50),
    category VARCHAR(50) COMMENT 'Java/Python/前端/AI/架构',
    stock INT DEFAULT 100,
    status VARCHAR(20) DEFAULT 'DRAFT' COMMENT 'DRAFT/PUBLISHED',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP,
    update_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    INDEX idx_category (category),
    INDEX idx_status (status)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;
```

**course_chapter** — 课程章节表
```sql
CREATE TABLE course_chapter (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    course_id BIGINT NOT NULL,
    title VARCHAR(200) NOT NULL,
    description TEXT,
    order_num INT DEFAULT 0,
    INDEX idx_course_id (course_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;
```

**order_info** — 订单表
```sql
CREATE TABLE order_info (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    user_id BIGINT NOT NULL,
    course_id BIGINT NOT NULL,
    amount DECIMAL(10,2) NOT NULL,
    status VARCHAR(20) DEFAULT 'UNPAID' COMMENT 'UNPAID/PAID/CANCELLED',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP,
    pay_time DATETIME,
    INDEX idx_user_id (user_id),
    INDEX idx_status_time (status, create_time)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;
```

**chat_session** — AI 会话表
```sql
CREATE TABLE chat_session (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    user_id BIGINT NOT NULL,
    title VARCHAR(200),
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP,
    update_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    INDEX idx_user_id (user_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;
```

**undo_log** — Seata AT 模式回滚日志
```sql
CREATE TABLE undo_log (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    branch_id BIGINT NOT NULL,
    xid VARCHAR(100) NOT NULL,
    context VARCHAR(128) NOT NULL,
    rollback_info LONGBLOB NOT NULL,
    log_status INT NOT NULL,
    log_created DATETIME NOT NULL,
    log_modified DATETIME NOT NULL,
    UNIQUE KEY ux_undo_log (xid, branch_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;
```

### 种子数据

`sql/seed.sql` 需包含 6-8 门课程，每门 3-5 章，描述 200-500 字（保证 RAG 检索效果）：

1. **Java 从入门到精通**（￥199）— 零基础学 Java，涵盖基础语法、面向对象、集合、IO、多线程
2. **Spring Boot 微服务实战**（￥299）— Spring Boot 3 + Spring Cloud 微服务架构全栈
3. **Python 数据分析**（￥249）— Pandas、NumPy、Matplotlib 数据分析和可视化
4. **Vue3 前端实战**（￥199）— Vue3 + TypeScript + Vite 从入门到项目实战
5. **AI 大模型应用开发**（￥399）— LLM、RAG、Agent、Fine-tuning 全流程
6. **云原生架构设计**（￥349）— Docker、K8s、CI/CD、服务网格
7. **MySQL 性能优化**（￥149）— 索引优化、SQL 调优、分库分表
8. **Redis 深度解析**（￥129）— 数据结构、缓存策略、集群、分布式锁

---

## 开发顺序

### 第 1 步：创建项目骨架
1. 创建父 POM（`ai-edu-hub/pom.xml`）— groupId `com.eduhub`，modules 6 个
2. 创建 `edu-common` 模块，实现所有共享组件
3. 创建 `edu-api` 模块，定义 Feign 接口和 DTO
4. 验证：`mvn clean install -DskipTests` 成功

### 第 2 步：用户服务
1. 创建 `edu-user` 模块
2. 实现 User 实体、Mapper、Service、Controller
3. 实现 JwtUtil（JWT 签发和解析）
4. 验证：启动服务 → 注册 → 登录 → 获取 Token

### 第 3 步：网关
1. 创建 `edu-gateway` 模块
2. 实现 AuthFilter（JWT 解析 + user-id 请求头传递）
3. 配置路由规则
4. 验证：网关转发请求 → 登录 → 访问受保护接口

### 第 4 步：课程服务
1. 创建 `edu-course` 模块
2. 实现 Course 实体、Mapper、Service、Controller
3. 实现 ES 搜索（RestHighLevelClient）
4. 实现 RabbitMQ 消息发送
5. 验证：创建课程 → 发布 → ES 搜索 → 库存扣减

### 第 5 步：交易服务
1. 创建 `edu-trade` 模块
2. 实现 Order 实体、Mapper、Service、Controller
3. 实现 Seata @GlobalTransactional 下单
4. 实现 XXL-Job 超时取消
5. 验证：下单 → Seata 回滚测试 → 超时取消

### 第 6 步：AI 服务（核心）
1. 创建 `edu-ai` 模块
2. 实现 Agent 接口 + AbstractAgent 基类
3. 实现 4 个具体 Agent
4. 实现 CourseTools + OrderTools
5. 实现 AgentServiceImpl 编排
6. 实现 SpringAiConfig、SystemPromptConfig、ToolResultHolder
7. 实现 CourseEmbeddingRunner（向量初始化）
8. 实现 ChatController（SSE 流式）
9. 验证：AI 对话 → 意图路由 → 课程推荐 → 下单引导

### 第 7 步：集成测试
1. 编写端到端测试脚本
2. 验证完整业务闭环
3. 编写 README.md（架构图 + 技术选型 + 运行指南）

---

## 验收标准

1. ✅ 所有 6 个模块 `mvn clean install` 成功
2. ✅ 注册用户 → 登录获取 Token
3. ✅ 通过网关访问所有服务接口
4. ✅ ES 搜索课程，关键词高亮，分类过滤
5. ✅ AI 对话 SSE 流式输出（"推荐我学 Java"）
6. ✅ AI 对话中出现课程推荐卡片（Tool Result 回传）
7. ✅ 下单成功（Seata 分布式事务跨 3 个服务）
8. ✅ 订单超时自动取消（XXL-Job）
9. ✅ 库存扣减防超卖（Redisson 分布式锁）
10. ✅ 课程向量初始化 + RAG 检索生效

---

## 环境要求

- JDK 17
- Maven 3.9+
- MySQL 8.0
- Redis 7.x（需 Redis Stack，支持向量搜索）
- Elasticsearch 7.12.1
- RabbitMQ 3.x
- Nacos 2.3.x
- Seata Server 1.5.1
- XXL-Job Admin 2.3.1
- DashScope API Key（阿里云灵积）