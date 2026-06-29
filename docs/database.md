# 数据库设计文档

## 1. ER 图

```mermaid
erDiagram
    USER {
        bigint id PK "主键，自增"
        varchar username UK "用户名，唯一"
        varchar password "BCrypt 加密密码"
        varchar nickname "昵称"
        varchar phone "手机号"
        decimal balance "账户余额"
        varchar role "角色：USER/ADMIN"
        tinyint status "状态：1-正常 0-禁用"
        datetime create_time "创建时间"
        datetime update_time "更新时间"
    }

    COURSE {
        bigint id PK "主键，自增"
        varchar name "课程名称"
        text description "课程描述（用于 RAG 向量化）"
        decimal price "课程价格"
        varchar cover_url "封面图片 URL"
        varchar teacher_name "讲师名称"
        varchar category "分类：Java/Python/前端/AI/架构"
        int stock "库存数量"
        varchar status "状态：DRAFT/PUBLISHED"
        datetime create_time "创建时间"
        datetime update_time "更新时间"
    }

    COURSE_CHAPTER {
        bigint id PK "主键，自增"
        bigint course_id FK "关联课程 ID"
        varchar title "章节标题"
        text description "章节描述"
        int order_num "排序号"
    }

    ORDER_INFO {
        bigint id PK "主键，自增"
        bigint user_id FK "用户 ID"
        bigint course_id FK "课程 ID"
        decimal amount "订单金额"
        varchar status "状态：UNPAID/PAID/CANCELLED"
        datetime create_time "创建时间"
        datetime pay_time "支付时间"
    }

    CHAT_SESSION {
        bigint id PK "主键，自增"
        bigint user_id FK "用户 ID"
        varchar title "会话标题"
        datetime create_time "创建时间"
        datetime update_time "更新时间"
    }

    USER ||--o{ ORDER_INFO : places
    USER ||--o{ CHAT_SESSION : has
    COURSE ||--o{ COURSE_CHAPTER : contains
    COURSE ||--o{ ORDER_INFO : referenced_by
```

---

## 2. 表详细说明

### 2.1 user — 用户表

**用途：** 存储用户账号、密码、余额等核心信息。

```sql
CREATE TABLE user (
    id BIGINT AUTO_INCREMENT PRIMARY KEY COMMENT '用户ID',
    username VARCHAR(50) NOT NULL UNIQUE COMMENT '用户名，用于登录',
    password VARCHAR(255) NOT NULL COMMENT 'BCrypt加密密码',
    nickname VARCHAR(50) COMMENT '用户昵称，展示用',
    phone VARCHAR(20) COMMENT '手机号',
    balance DECIMAL(10,2) DEFAULT 0 COMMENT '账户余额，支持两位小数',
    role VARCHAR(20) DEFAULT 'USER' COMMENT '角色：USER-普通用户, ADMIN-管理员',
    status TINYINT DEFAULT 1 COMMENT '状态：1-正常, 0-禁用',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    update_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间'
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='用户表';
```

| 字段 | 类型 | 约束 | 说明 |
|------|------|------|------|
| `id` | BIGINT | PK, AUTO_INCREMENT | 用户唯一标识 |
| `username` | VARCHAR(50) | UNIQUE, NOT NULL | 登录用户名 |
| `password` | VARCHAR(255) | NOT NULL | BCrypt 加密，不可逆 |
| `nickname` | VARCHAR(50) | - | 展示昵称 |
| `phone` | VARCHAR(20) | - | 手机号 |
| `balance` | DECIMAL(10,2) | DEFAULT 0 | 账户余额 |
| `role` | VARCHAR(20) | DEFAULT 'USER' | USER / ADMIN |
| `status` | TINYINT | DEFAULT 1 | 1=正常, 0=禁用 |
| `create_time` | DATETIME | DEFAULT NOW | 注册时间 |
| `update_time` | DATETIME | ON UPDATE | 最后修改时间 |

**索引策略：**
- `PRIMARY KEY (id)` — 主键索引
- `UNIQUE KEY (username)` — 唯一索引，登录查询用

**MyBatis-Plus 自动填充：**
- `create_time` → 插入时自动填充当前时间
- `update_time` → 插入和更新时自动填充当前时间

---

### 2.2 course — 课程表

**用途：** 存储课程基本信息，`description` 字段用于 RAG 向量化。

```sql
CREATE TABLE course (
    id BIGINT AUTO_INCREMENT PRIMARY KEY COMMENT '课程ID',
    name VARCHAR(200) NOT NULL COMMENT '课程名称',
    description TEXT COMMENT '课程描述，用于RAG向量化检索',
    price DECIMAL(10,2) DEFAULT 0 COMMENT '课程价格',
    cover_url VARCHAR(500) COMMENT '封面图片URL',
    teacher_name VARCHAR(50) COMMENT '讲师名称',
    category VARCHAR(50) COMMENT '课程分类：Java/Python/前端/AI/架构',
    stock INT DEFAULT 100 COMMENT '库存数量',
    status VARCHAR(20) DEFAULT 'DRAFT' COMMENT '状态：DRAFT-草稿, PUBLISHED-已发布',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    update_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    INDEX idx_category (category),
    INDEX idx_status (status)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='课程表';
```

| 字段 | 类型 | 约束 | 说明 |
|------|------|------|------|
| `id` | BIGINT | PK | 课程唯一标识 |
| `name` | VARCHAR(200) | NOT NULL | 课程名称 |
| `description` | TEXT | - | 课程描述，**RAG 向量化的核心数据源** |
| `price` | DECIMAL(10,2) | DEFAULT 0 | 课程价格 |
| `cover_url` | VARCHAR(500) | - | 封面图片 URL |
| `teacher_name` | VARCHAR(50) | - | 讲师名称 |
| `category` | VARCHAR(50) | - | 分类：Java / Python / 前端 / AI / 架构 |
| `stock` | INT | DEFAULT 100 | 库存，下单时扣减 |
| `status` | VARCHAR(20) | DEFAULT 'DRAFT' | DRAFT=草稿, PUBLISHED=已发布 |
| `create_time` | DATETIME | DEFAULT NOW | 创建时间 |
| `update_time` | DATETIME | ON UPDATE | 更新时间 |

**索引策略：**
- `PRIMARY KEY (id)` — 主键索引
- `INDEX idx_category (category)` — 分类过滤查询
- `INDEX idx_status (status)` — 按状态查询（如：只查已发布课程）

**状态流转：**
```
DRAFT ──发布──▶ PUBLISHED
  │                 │
  └──下线──◀────────┘
```

---

### 2.3 course_chapter — 课程章节表

**用途：** 存储课程章节信息，一个课程可以有多个章节。

```sql
CREATE TABLE course_chapter (
    id BIGINT AUTO_INCREMENT PRIMARY KEY COMMENT '章节ID',
    course_id BIGINT NOT NULL COMMENT '关联课程ID',
    title VARCHAR(200) NOT NULL COMMENT '章节标题',
    description TEXT COMMENT '章节描述',
    order_num INT DEFAULT 0 COMMENT '排序号，数字越小越靠前',
    INDEX idx_course_id (course_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='课程章节表';
```

| 字段 | 类型 | 约束 | 说明 |
|------|------|------|------|
| `id` | BIGINT | PK | 章节唯一标识 |
| `course_id` | BIGINT | NOT NULL | 关联课程 ID |
| `title` | VARCHAR(200) | NOT NULL | 章节标题 |
| `description` | TEXT | - | 章节描述 |
| `order_num` | INT | DEFAULT 0 | 排序号，升序排列 |

**索引策略：**
- `PRIMARY KEY (id)` — 主键索引
- `INDEX idx_course_id (course_id)` — 按课程查询章节

**与课程的关系：** `course.id` ← `course_chapter.course_id`（一对多）

---

### 2.4 order_info — 订单表

**用途：** 存储订单信息，Seata 分布式事务的核心表。

```sql
CREATE TABLE order_info (
    id BIGINT AUTO_INCREMENT PRIMARY KEY COMMENT '订单ID',
    user_id BIGINT NOT NULL COMMENT '下单用户ID',
    course_id BIGINT NOT NULL COMMENT '购买的课程ID',
    amount DECIMAL(10,2) NOT NULL COMMENT '订单金额',
    status VARCHAR(20) DEFAULT 'UNPAID' COMMENT '状态：UNPAID-待支付, PAID-已支付, CANCELLED-已取消',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    pay_time DATETIME COMMENT '支付时间',
    INDEX idx_user_id (user_id),
    INDEX idx_status_time (status, create_time)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='订单表';
```

| 字段 | 类型 | 约束 | 说明 |
|------|------|------|------|
| `id` | BIGINT | PK | 订单唯一标识 |
| `user_id` | BIGINT | NOT NULL | 下单用户 ID |
| `course_id` | BIGINT | NOT NULL | 购买的课程 ID |
| `amount` | DECIMAL(10,2) | NOT NULL | 订单金额 |
| `status` | VARCHAR(20) | DEFAULT 'UNPAID' | UNPAID / PAID / CANCELLED |
| `create_time` | DATETIME | DEFAULT NOW | 创建时间 |
| `pay_time` | DATETIME | - | 支付时间 |

**索引策略：**
- `PRIMARY KEY (id)` — 主键索引
- `INDEX idx_user_id (user_id)` — 按用户查询订单列表
- `INDEX idx_status_time (status, create_time)` — **联合索引**，订单超时取消扫描用

**状态流转：**
```
UNPAID ──支付──▶ PAID
  │
  └──超时/手动取消──▶ CANCELLED
```

**XXL-Job 超时扫描 SQL：**
```sql
SELECT * FROM order_info
WHERE status = 'UNPAID'
  AND create_time < DATE_SUB(NOW(), INTERVAL 15 MINUTE)
```

`idx_status_time` 联合索引在此场景下高效命中。

---

### 2.5 chat_session — AI 会话表

**用途：** 存储 AI 对话会话，一个用户可以有多个会话。

```sql
CREATE TABLE chat_session (
    id BIGINT AUTO_INCREMENT PRIMARY KEY COMMENT '会话ID',
    user_id BIGINT NOT NULL COMMENT '用户ID',
    title VARCHAR(200) COMMENT '会话标题',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    update_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    INDEX idx_user_id (user_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='AI对话会话表';
```

| 字段 | 类型 | 约束 | 说明 |
|------|------|------|------|
| `id` | BIGINT | PK | 会话唯一标识 |
| `user_id` | BIGINT | NOT NULL | 用户 ID |
| `title` | VARCHAR(200) | - | 会话标题（如首条消息摘要） |
| `create_time` | DATETIME | DEFAULT NOW | 创建时间 |
| `update_time` | DATETIME | ON UPDATE | 最后活跃时间 |

**索引策略：**
- `PRIMARY KEY (id)` — 主键索引
- `INDEX idx_user_id (user_id)` — 按用户查询会话列表

**注意：** 对话消息内容存储在 Redis（ChatMemory），不持久化到 MySQL。会话仅记录元数据。

---

### 2.6 undo_log — Seata AT 回滚日志

**用途：** Seata AT 模式自动创建和管理，用于分布式事务回滚。

```sql
CREATE TABLE undo_log (
    id BIGINT AUTO_INCREMENT PRIMARY KEY COMMENT '主键',
    branch_id BIGINT NOT NULL COMMENT '分支事务ID',
    xid VARCHAR(100) NOT NULL COMMENT '全局事务XID',
    context VARCHAR(128) NOT NULL COMMENT '上下文',
    rollback_info LONGBLOB NOT NULL COMMENT '回滚信息（前后镜像数据）',
    log_status INT NOT NULL COMMENT '日志状态',
    log_created DATETIME NOT NULL COMMENT '创建时间',
    log_modified DATETIME NOT NULL COMMENT '修改时间',
    UNIQUE KEY ux_undo_log (xid, branch_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='Seata AT模式回滚日志';
```

**说明：**
- 此表由 Seata 框架自动管理，开发人员无需手动操作
- 每个参与分布式事务的数据库都需要创建此表
- 回滚信息包含数据的前置镜像（before image）和后置镜像（after image）
- 事务提交后，相应的 undo_log 记录会被清理

---

## 3. 索引策略总结

| 表 | 索引 | 类型 | 用途 |
|----|------|------|------|
| user | `PRIMARY (id)` | 主键 | 按 ID 查询 |
| user | `UNIQUE (username)` | 唯一 | 登录校验 |
| course | `PRIMARY (id)` | 主键 | 按 ID 查询 |
| course | `idx_category` | 普通 | 分类过滤 |
| course | `idx_status` | 普通 | 状态过滤 |
| course_chapter | `PRIMARY (id)` | 主键 | 按 ID 查询 |
| course_chapter | `idx_course_id` | 普通 | 关联查询 |
| order_info | `PRIMARY (id)` | 主键 | 按 ID 查询 |
| order_info | `idx_user_id` | 普通 | 用户订单列表 |
| order_info | `idx_status_time` | 联合 | 超时订单扫描 |
| chat_session | `PRIMARY (id)` | 主键 | 按 ID 查询 |
| chat_session | `idx_user_id` | 普通 | 用户会话列表 |
| undo_log | `PRIMARY (id)` | 主键 | Seata 管理 |
| undo_log | `ux_undo_log` | 唯一联合 | Seata 事务查找 |

**索引设计原则：**
- 高频查询字段建索引（username、user_id、course_id）
- 联合索引遵循最左前缀原则（status + create_time）
- 避免过度索引（写入性能开销）
- 所有表使用 InnoDB 引擎（支持事务、行锁、MVCC）

---

## 4. 种子数据

### 4.1 课程种子数据

`sql/seed.sql` 包含 8 门课程，覆盖主流技术方向：

| # | 课程名称 | 价格 | 分类 | 描述长度 |
|---|----------|------|------|----------|
| 1 | Java 从入门到精通 | ￥199 | Java | 200-500 字 |
| 2 | Spring Boot 微服务实战 | ￥299 | Java | 200-500 字 |
| 3 | Python 数据分析 | ￥249 | Python | 200-500 字 |
| 4 | Vue3 前端实战 | ￥199 | 前端 | 200-500 字 |
| 5 | AI 大模型应用开发 | ￥399 | AI | 200-500 字 |
| 6 | 云原生架构设计 | ￥349 | 架构 | 200-500 字 |
| 7 | MySQL 性能优化 | ￥149 | 架构 | 200-500 字 |
| 8 | Redis 深度解析 | ￥129 | 架构 | 200-500 字 |

**描述写作要求：**
- 200-500 字，保证 RAG 向量检索效果
- 包含：课程定位、目标人群、核心内容、前置知识、学完能做什么
- 每门课程 3-5 个章节，章节标题要具体

### 4.2 种子数据示例

```sql
-- 课程 1：Java 从入门到精通
INSERT INTO course (name, description, price, cover_url, teacher_name, category, stock, status)
VALUES (
    'Java 从入门到精通',
    '本课程面向零基础学员，系统讲解 Java 编程语言的核心知识。'
    '从基础语法、面向对象编程思想，到集合框架、IO 流、多线程与并发编程，'
    '再到 JDK 新特性，全面覆盖 Java 开发所需技能。'
    '课程包含大量动手实践项目，包括学生管理系统、聊天室、Web 爬虫等。'
    '适合编程初学者、转行人员、计算机专业在校生。'
    '前置知识：无需编程基础，会使用电脑即可。'
    '学完本课程后，你将能够独立开发 Java 桌面应用程序，'
    '具备进入企业级 Java 开发的基础能力。',
    199.00,
    'https://example.com/covers/java.jpg',
    '张三',
    'Java',
    100,
    'PUBLISHED'
);

INSERT INTO course_chapter (course_id, title, description, order_num) VALUES
(1, 'Java 基础语法', '变量、数据类型、运算符、流程控制', 1),
(1, '面向对象编程', '类与对象、继承、多态、接口、抽象类', 2),
(1, '集合框架', 'List、Set、Map、Collections 工具类', 3),
(1, 'IO 与文件操作', '字节流、字符流、NIO、文件操作', 4),
(1, '多线程与并发', '线程创建、同步、线程池、JUC 并发工具', 5);
```

---

## 5. 字符集与存储引擎

| 配置 | 选择 | 原因 |
|------|------|------|
| 字符集 | `utf8mb4` | 支持 emoji 和特殊字符，MySQL 推荐的 UTF-8 完整实现 |
| 排序规则 | `utf8mb4_unicode_ci` | 不区分大小写，适合中文环境 |
| 存储引擎 | `InnoDB` | 支持事务、行锁、外键、MVCC、崩溃恢复 |
| 自增步长 | 默认 1 | 单库单表，无需调整 |

---

## 6. 注意事项

1. **password 字段**：存储 BCrypt 加密结果，不可逆。登录时使用 BCrypt 的 `matches()` 方法验证
2. **balance 字段**：使用 DECIMAL 而非 FLOAT/DOUBLE，避免浮点数精度问题
3. **description 字段**：TEXT 类型存储课程描述，是 RAG 向量化的核心数据源，内容质量直接影响检索效果
4. **undo_log 表**：每个微服务数据库都需要创建，由 Seata 自动管理，不需要手动操作
5. **chat_session 表**：仅存储会话元数据，对话内容存储在 Redis ChatMemory 中，服务重启后丢失
6. **order_info 表**：没有外键约束，通过应用层保证数据一致性（Seata 分布式事务）

---

## 参考

- [SPEC.md](../SPEC.md) — 完整数据库 DDL
- [architecture.md](architecture.md) — 分布式事务方案详解