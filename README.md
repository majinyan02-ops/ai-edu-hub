# ai-edu-hub

AI 驱动的在线教育平台 —— 用户通过 AI 对话获取课程推荐、咨询和购买引导。

采用 **Spring Cloud 微服务 + Spring AI 多智能体** 架构，集成 RAG 向量检索、SSE 流式对话、分布式事务等企业级能力，是 Java 后端 + AI 方向的简历项目。

**业务闭环：** 用户注册登录 → 浏览搜索课程 → AI 对话推荐课程 → 下单购买 → 订单管理

---

## 技术栈

| 层次 | 技术 | 版本 |
|------|------|------|
| 语言 | Java | 17 |
| 框架 | Spring Boot | 3.3.5 |
| 微服务 | Spring Cloud + Alibaba | 2023.0.3 / 2023.0.3.2 |
| 网关 | Spring Cloud Gateway | - |
| 注册/配置 | Nacos | 2.3.x |
| ORM | MyBatis-Plus | 3.5.9 |
| 数据库 | MySQL | 8.0 |
| 缓存 | Redis + Redisson | 7.x |
| 搜索 | Elasticsearch | 7.12.1 |
| 消息队列 | RabbitMQ | 3.x |
| 分布式事务 | Seata (AT 模式) | 1.5.1 |
| 定时任务 | XXL-Job | 2.3.1 |
| AI 框架 | Spring AI | 1.0.0 |
| AI 模型 | DashScope（通义千问） | - |
| 向量存储 | Redis Vector Store | - |
| 鉴权 | jjwt | 0.12.x |
| 服务调用 | OpenFeign | - |
| 构建 | Maven | 3.9+ |

---

## 项目结构

```
ai-edu-hub/
├── pom.xml                    # 父 POM（com.eduhub）
├── edu-common/                # 共享库：统一响应、异常、工具类、自动配置
├── edu-api/                   # Feign 接口 + 共享 DTO（服务间契约）
├── edu-gateway/               # API 网关（8080）：JWT 鉴权 + 路由转发
├── edu-user/                  # 用户服务（8081）：注册/登录/余额管理
├── edu-course/                # 课程服务（8082）：CRUD/ES 搜索/库存管理
├── edu-trade/                 # 交易服务（8083）：下单/Seata 分布式事务/超时取消
├── edu-ai/                    # AI 服务（8084）：多智能体/SSE 流式/RAG 向量检索
├── sql/                       # DDL 建表 + 种子数据
└── docs/                      # 项目文档
```

---

## 架构概览

```mermaid
graph TB
    subgraph 客户端
        WEB[前端/浏览器]
    end

    subgraph 网关层
        GW[Gateway :8080<br/>JWT 鉴权 + 路由]
    end

    subgraph 业务服务
        USER[User Service :8081<br/>注册/登录/余额]
        COURSE[Course Service :8082<br/>课程CRUD/ES搜索/库存]
        TRADE[Trade Service :8083<br/>订单/Seata分布式事务]
        AI[AI Service :8084<br/>多智能体/SSE流式/RAG]
    end

    subgraph 基础设施
        Nacos[Nacos<br/>注册+配置]
        MySQL[(MySQL 8.0)]
        Redis[(Redis Stack<br/>缓存+向量)]
        ES[(Elasticsearch<br/>全文搜索)]
        MQ[RabbitMQ<br/>消息队列]
        Seata[Seata Server<br/>分布式事务]
        XXL[XXL-Job<br/>定时任务]
    end

    subgraph 外部
        LLM[DashScope<br/>通义千问]
    end

    WEB --> GW
    GW --> USER
    GW --> COURSE
    GW --> TRADE
    GW --> AI
    USER --> Nacos
    COURSE --> Nacos
    TRADE --> Nacos
    AI --> Nacos
    USER --> MySQL
    COURSE --> MySQL
    TRADE --> MySQL
    AI --> MySQL
    COURSE --> ES
    COURSE --> MQ
    TRADE --> MQ
    AI --> MQ
    AI --> Redis
    USER --> Redis
    TRADE --> Seata
    AI --> LLM
    TRADE --> XXL
```

---

## 核心亮点

### 1. AI 多智能体系统

```
用户输入 → RouteAgent（意图路由）
              ├── RECOMMEND → RecommendAgent（RAG 课程推荐）
              ├── CONSULT   → ConsultAgent（RAG 课程咨询）
              ├── BUY       → BuyAgent（购买引导 + Function Calling）
              └── 其他      → 直接 LLM 回答
```

- 基于 **Spring AI** 的 Function Calling 实现课程查询和下单工具
- **Redis Vector Store** 存储课程向量，实现 RAG 检索增强生成
- **SSE 流式输出**，支持停止生成，工具调用结果实时回传前端

### 2. 分布式事务

下单流程跨 **课程服务（扣库存）→ 用户服务（扣余额）→ 交易服务（创建订单）** 三个服务，使用 Seata AT 模式保证数据一致性。

### 3. 防超卖设计

库存扣减使用 **Redisson 分布式锁**（`@Lock` 注解），确保高并发下不超卖。

### 4. 订单超时自动取消

基于 **XXL-Job** 定时任务，每 30 秒扫描超时未支付订单并自动取消，恢复库存。

---

## 快速开始

### 环境要求

| 组件 | 版本 | 必需 |
|------|------|------|
| JDK | 17+ | ✅ |
| Maven | 3.9+ | ✅ |
| MySQL | 8.0 | ✅ |
| Redis Stack | 7.x | ✅ |
| Elasticsearch | 7.12.1 | ✅ |
| RabbitMQ | 3.x | ✅ |
| Nacos | 2.3.x | ✅ |
| Seata Server | 1.5.1 | ✅ |
| XXL-Job Admin | 2.3.1 | ✅ |
| DashScope API Key | - | ✅ |

### 启动步骤

```bash
# 1. 克隆项目
git clone <repo-url>
cd ai-edu-hub

# 2. 启动基础设施（Docker Compose 一键启动）
docker-compose -f docs/docker-compose.yml up -d

# 3. 初始化数据库
mysql -u root -p < sql/init.sql

# 4. 编译项目
mvn clean install -DskipTests

# 5. 按顺序启动服务
# 顺序：User → Course → Trade → AI → Gateway
cd edu-user && mvn spring-boot:run &
cd edu-course && mvn spring-boot:run &
cd edu-trade && mvn spring-boot:run &
cd edu-ai && mvn spring-boot:run &
cd edu-gateway && mvn spring-boot:run &

# 6. 验证
curl -X POST http://localhost:8080/users/register \
  -H "Content-Type: application/json" \
  -d '{"username":"test","password":"123456","nickname":"测试用户"}'
```

---

## API 概览

| 服务 | 端点 | 方法 | 说明 | 认证 |
|------|------|------|------|------|
| 用户 | `/users/register` | POST | 注册 | 否 |
| 用户 | `/users/login` | POST | 登录 | 否 |
| 用户 | `/users/me` | GET | 当前用户 | 是 |
| 课程 | `/courses` | GET | 课程列表 | 否 |
| 课程 | `/courses/search` | GET | ES 搜索 | 否 |
| 课程 | `/courses/{id}` | GET | 课程详情 | 否 |
| 交易 | `/orders/pre-place` | POST | 预下单 | 是 |
| 交易 | `/orders` | POST | 确认下单 | 是 |
| 交易 | `/orders` | GET | 订单列表 | 是 |
| AI | `/chat` | POST | 流式对话（SSE） | 是 |
| AI | `/chat/stop` | POST | 停止生成 | 是 |
| AI | `/chat/text` | POST | 非流式对话 | 是 |

> 完整 API 文档见 [docs/api-guide.md](docs/api-guide.md)

---

## 文档索引

| 文档 | 说明 |
|------|------|
| [SPEC.md](SPEC.md) | 项目规格说明书（完整技术细节） |
| [docs/architecture.md](docs/architecture.md) | 架构设计文档 |
| [docs/dev-guide.md](docs/dev-guide.md) | 开发环境搭建指南 |
| [docs/database.md](docs/database.md) | 数据库设计文档 |
| [docs/api-guide.md](docs/api-guide.md) | API 接口文档 |
| [docs/ai-agent-design.md](docs/ai-agent-design.md) | AI 智能体设计文档 |
| [docs/deploy-guide.md](docs/deploy-guide.md) | 部署指南 |
| [docs/faq.md](docs/faq.md) | 常见问题 |

---

## 开发进度

- [ ] 第 1 步：项目骨架（父 POM + edu-common + edu-api）
- [ ] 第 2 步：用户服务
- [ ] 第 3 步：API 网关
- [ ] 第 4 步：课程服务
- [ ] 第 5 步：交易服务
- [ ] 第 6 步：AI 服务
- [ ] 第 7 步：集成测试

---

## License

MIT