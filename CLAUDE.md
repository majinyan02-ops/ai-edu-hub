# CLAUDE.md

## 项目概述

**ai-edu-hub** 是一个 AI 驱动的在线教育平台（Java 后端简历项目），采用 Spring Cloud 微服务 + Spring AI 多智能体架构。

**业务闭环：** 用户注册登录 → 浏览搜索课程 → AI 对话推荐课程 → 下单购买 → 订单管理

**技术栈：** Java 17 / Spring Boot 3.3.5 / Spring Cloud 2023.0.3 / Spring Cloud Alibaba 2023.0.3.2 / Nacos / MyBatis-Plus 3.5.9 / MySQL 8.0 / Redis 7.x / Elasticsearch 7.12.1 / RabbitMQ 3.x / Seata 1.5.1 / XXL-Job 2.3.1 / Spring AI 1.0.0 / DashScope（通义千问）

---

## ⚠️ 文档纪律（最高优先级）

**文档与代码是同一交付物，不允许"先写代码后补文档"。**

### 每次对话必须执行

1. **对话开始时**：读取 `docs/DOCUMENTATION.md`，确认当前开发步骤对应的文档任务
2. **写代码前**：确认相关文档是否已创建/更新
3. **开发步骤完成后**：逐项核对 `docs/DOCUMENTATION.md` 中的对照表，将完成的文档状态从 `⬜ 待完成` 改为 `✅ 已完成`
4. **如果文档任务未完成**：主动提醒并询问是否现在完成

### 每步完成后的总结（防丢失）

**每个开发步骤完成后，必须创建 `docs/steps/STEP-{N}-summary.md`**，记录：
- 创建的文件清单（含路径）
- 踩坑记录（问题 → 原因 → 解决方案）
- 与 SPEC 的差异（如有）
- 下一步注意事项

> 步骤总结目录：`docs/steps/`，已完成的总结：[`STEP-1-summary.md`](docs/steps/STEP-1-summary.md)

### 文档清单速查

| 文档 | 路径 | 触发时机 |
|------|------|----------|
| README | `README.md` | 第 1 步初稿 → 第 7 步定稿 |
| 架构设计 | `docs/architecture.md` | 第 1 步 |
| API 文档 | `docs/api-guide.md` | 第 2-6 步逐模块追加 |
| 开发环境 | `docs/dev-guide.md` | 第 1 步 |
| 数据库设计 | `docs/database.md` | 第 1 步 |
| AI 智能体设计 | `docs/ai-agent-design.md` | 第 6 步 |
| 部署指南 | `docs/deploy-guide.md` | 第 7 步 |
| FAQ | `docs/faq.md` | 第 2 步起积累 |
| CHANGELOG | `CHANGELOG.md` | 每个里程碑 |
| 面试准备 | `docs/interview-prep.md` | 第 7 步 |

> 详细要求见 [`docs/DOCUMENTATION.md`](docs/DOCUMENTATION.md)

---

## 项目结构

```
ai-edu-hub/
├── pom.xml                    # 父 POM，groupId=com.eduhub
├── edu-common/                # 共享库：R.java、异常、工具类、自动配置
├── edu-api/                   # Feign 接口 + 共享 DTO
├── edu-gateway/               # API 网关（8080）
├── edu-user/                  # 用户服务（8081）
├── edu-course/                # 课程服务（8082）
├── edu-trade/                 # 交易服务（8083）
├── edu-ai/                    # AI 服务（8084）
├── sql/                       # DDL + 种子数据
└── docs/                      # 文档
```

---

## 开发顺序（7 步）

| 步骤 | 内容 | 验证标准 |
|------|------|----------|
| 1 | 项目骨架：父 POM + edu-common + edu-api | `mvn clean install -DskipTests` |
| 2 | 用户服务：注册/登录/JWT | 注册 → 登录 → 获取 Token |
| 3 | 网关：JWT 鉴权 + 路由 | 网关转发 → 登录 → 访问受保护接口 |
| 4 | 课程服务：CRUD + ES 搜索 + 库存 | 创建课程 → 发布 → ES 搜索 → 扣库存 |
| 5 | 交易服务：订单 + Seata + XXL-Job | 下单 → 回滚测试 → 超时取消 |
| 6 | AI 服务：多智能体 + SSE + RAG | AI 对话 → 意图路由 → 推荐 → 下单引导 |
| 7 | 集成测试 + README 定稿 | 端到端闭环 + 10 项验收标准 |

---

## 开发约定

### 代码规范
- **包名：** `com.eduhub.<module>`
- **父 POM groupId：** `com.eduhub`
- **配置文件前缀：** `tj.*`（如 `tj.jwt`、`tj.ai`）
- **端口：** Gateway 8080, User 8081, Course 8082, Trade 8083, AI 8084
- **统一响应：** `R<T>` 封装 `{code, msg, data}`，Controller 自动包装（`@NoWrapper` 除外）
- **异常处理：** 继承 `CommonException`，由 `GlobalExceptionHandler` 统一处理
- **用户上下文：** `UserContext`（ThreadLocal），网关解析 JWT 后通过 `user-id` 请求头传递
- **日期格式：** `yyyy-MM-dd HH:mm:ss`
- **注释语言：** 所有代码注释必须使用中文

### 模块间调用
- 服务间调用使用 **OpenFeign**，接口定义在 `edu-api` 模块
- 请求头 `user-id` 由 Feign 拦截器自动传递
- 分布式事务使用 **Seata AT 模式**，注解 `@GlobalTransactional`
- 分布式锁使用 `@Lock` 注解（基于 Redisson）

### 配置文件
- 每个模块的 `application.yml` 需配置：数据源、Nacos、端口
- 敏感信息（API Key、密码）使用环境变量，不硬编码
- Nacos 配置中心用于共享配置

---

## 基础设施依赖（全部部署在 Docker 中）

**⚠️ 重要：所有中间件都通过 Docker 容器运行，数据库操作必须通过 Docker 执行。**

### Docker 容器信息

| 组件 | 容器名 | 版本 | 端口映射 | Docker 命令 |
|------|--------|------|----------|-------------|
| MySQL | edu-hub-mysql | 8.0 | 3307→3306 | `docker exec -i edu-hub-mysql mysql -u root -proot <数据库>` |
| Redis | edu-hub-redis | 7.x | 6379→6379 | - |
| Elasticsearch | edu-hub-es | 7.12.1 | 9200→9200 | - |
| RabbitMQ | edu-hub-rabbitmq | 3.x | 5672→5672 | - |
| Nacos | edu-hub-nacos | 2.3.x | 8848→8848 | - |

### 数据库连接配置

```yaml
spring:
  datasource:
    url: jdbc:mysql://localhost:3307/edu_hub?useUnicode=true&characterEncoding=UTF-8&useSSL=false&serverTimezone=Asia/Shanghai
    username: root
    password: root
```

### 执行 SQL 的正确方式

```bash
# 方式1：直接执行命令
docker exec -i edu-hub-mysql mysql -u root -proot edu_hub -e "SQL语句"

# 方式2：执行 SQL 文件
docker cp sql/xxx.sql edu-hub-mysql:/tmp/xxx.sql
docker exec -i edu-hub-mysql mysql -u root -proot edu_hub -e "source /tmp/xxx.sql"
```

**⚠️ 注意：不要使用 `$` 符号直接在命令行中拼接 BCrypt 密码，会导致格式错误。应使用 SQL 文件方式插入。**

---

## 参考资料

- 完整规格说明：[`SPEC.md`](SPEC.md)
- 文档任务清单：[`docs/DOCUMENTATION.md`](docs/DOCUMENTATION.md)



##前端设计

- 根据skills里面的skill（根据名称来分类选择）这个里面的skill完成前端的设计

---

## 测试账号

| 用户名 | 密码 | 角色 | 余额 | 用途 |
|--------|------|------|------|------|
| admin | admin123 | ADMIN | ¥10,000 | 管理员测试 |
| mzjjyy | (注册时设置) | USER | ¥5,000 | 普通用户测试 |

### ⚠️ 创建测试账号的正确方式

**必须通过注册接口创建用户**，因为密码需要 BCrypt 加密：

```bash
# 1. 通过注册接口创建
Invoke-RestMethod -Uri "http://localhost:8081/users/register" -Method Post -ContentType "application/json" -Body '{"username":"admin","password":"admin123","nickname":"管理员"}'

# 2. 通过 SQL 更新角色和余额
docker cp sql/update_admin.sql edu-hub-mysql:/tmp/update_admin.sql
docker exec -i edu-hub-mysql mysql -u root -proot edu_hub -e "source /tmp/update_admin.sql"
```

**不要直接用 SQL 插入用户**，会导致密码格式错误无法登录。

---

## 待实现需求（个人中心 + 学习系统）

### 1. 数据库新增表

**user_course 表** — 用户已购课程

```sql
CREATE TABLE user_course (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    user_id BIGINT NOT NULL,
    course_id BIGINT NOT NULL,
    progress INT DEFAULT 0 COMMENT '学习进度 0-100',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP,
    update_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    UNIQUE KEY uk_user_course (user_id, course_id),
    INDEX idx_user_id (user_id)
);
```

**learning_record 表** — 学习记录

```sql
CREATE TABLE learning_record (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    user_id BIGINT NOT NULL,
    course_id BIGINT NOT NULL,
    chapter_id BIGINT,
    duration INT DEFAULT 0 COMMENT '学习时长（秒）',
    learn_date DATE NOT NULL COMMENT '学习日期',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP,
    INDEX idx_user_id (user_id),
    INDEX idx_user_date (user_id, learn_date)
);
```

### 2. 后端接口需求（edu-user 服务）

| 接口 | 方法 | 说明 |
|------|------|------|
| `/users/{id}/courses` | GET | 获取用户已购课程列表（关联 course 表查课程信息） |
| `/users/{id}/learning/summary` | GET | 学习统计：总学习天数、总学习小时、已购课程数 |
| `/users/{id}/learning/chart` | GET | 学习图表数据：最近 7 天/30 天每日学习时长 |
| `/users/{id}/learning/records` | GET | 学习记录列表（分页） |

**关键要求**：
- 不要修改现有的 Service/Controller 代码
- 新建 `UserCourse`、`LearningRecord` 实体类
- 新建 `UserCourseMapper`、`LearningRecordMapper`
- 新建 `UserCourseService`、`LearningRecordService` 及其实现类
- 新建 `LearningController` 处理学习相关接口
- 在现有 `UserController` 中添加获取用户课程的接口（或新建 `UserCourseController`）

### 3. 前端页面需求

**3.1 导航栏更新**
- 在 AppHeader.vue 中添加"我的课程"导航项
- 图标使用书本图标

**3.2 个人中心更新**（UserCenter.vue）
- 统计卡片数据从后端接口获取，不要硬编码
- "购买课程"显示用户已购课程数量
- "学习天数"从 learning_record 表统计不同 learn_date 的数量
- "学习小时"从 learning_record 表统计 duration 总和并转换为小时
- 左侧菜单添加"我的课程"入口

**3.3 新增"我的课程"页面**
- 显示用户已购买的课程列表
- 每个课程卡片显示：课程封面、名称、分类、学习进度
- 点击课程跳转到课程详情页或开始学习
- 路径：`/my-courses`

**3.4 新增"学习仪表盘"页面**（可选，在"学习记录"菜单中）
- 柱状图展示最近 7 天每日学习时长
- 学习日历热力图（可选）
- 今日学习时长、本周学习时长、本月学习时长
- 最近学习记录列表

### 4. 设计规范

**色调**：延续暖色系
- 渐变背景：#ffecd2 → #fcb69f
- 文字颜色：#5d4037
- 辅助文字：#8d6e63

**交互**：
- 卡片悬停上浮 + 阴影
- 进度条使用渐变色
- 页面切换使用淡入动画

### 5. ⚠️ 开发纪律

- **不要修改现有的 Controller/Service/Mapper 代码**
- **新建文件来实现新功能**
- **数据库表通过 Docker 执行 SQL 创建**
- **前端组件新建，不要修改已有组件的核心逻辑**

---

## ⚠️ 已知问题与待办

### RAG 向量检索配置说明（已修复）

**问题**：Redis Stack 已安装，但需要手动创建向量索引（`initializeSchema=false`）。

**当前状态**：已手动创建索引，RAG 功能正常。

**创建索引命令**（如需重建）：
```bash
docker exec -i edu-hub-redis redis-cli "FT.CREATE" "course-embedding" "PREFIX" "1" "course:" "SCHEMA" "content" "TEXT" "embedding" "VECTOR" "HNSW" "6" "TYPE" "FLOAT32" "DIM" "1536" "DISTANCE_METRIC" "COSINE"
```

**相关文件**：
- `edu-ai/.../config/SpringAiConfig.java` — VectorStore 配置
- `edu-ai/.../runner/CourseEmbeddingRunner.java` — 向量写入