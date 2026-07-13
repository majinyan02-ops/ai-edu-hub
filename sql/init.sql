-- ============================================
-- ai-edu-hub 初始化 SQL
-- ============================================

-- 创建数据库（如果不存在）
CREATE DATABASE IF NOT EXISTS `edu_hub` DEFAULT CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;

-- 切换到 edu_hub 数据库
USE `edu_hub`;

-- 用户表
CREATE TABLE IF NOT EXISTS `user` (
    `id` BIGINT AUTO_INCREMENT PRIMARY KEY COMMENT '用户ID',
    `username` VARCHAR(50) NOT NULL UNIQUE COMMENT '用户名，用于登录',
    `password` VARCHAR(255) NOT NULL COMMENT 'BCrypt加密密码',
    `nickname` VARCHAR(50) COMMENT '用户昵称，展示用',
    `phone` VARCHAR(20) COMMENT '手机号',
    `balance` DECIMAL(10,2) DEFAULT 0 COMMENT '账户余额，支持两位小数',
    `role` VARCHAR(20) DEFAULT 'USER' COMMENT '角色：USER-普通用户, ADMIN-管理员',
    `status` TINYINT DEFAULT 1 COMMENT '状态：1-正常, 0-禁用',
    `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `update_time` DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间'
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='用户表';

-- 课程表
CREATE TABLE IF NOT EXISTS `course` (
    `id` BIGINT AUTO_INCREMENT PRIMARY KEY COMMENT '课程ID',
    `name` VARCHAR(200) NOT NULL COMMENT '课程名称',
    `description` TEXT COMMENT '课程描述，用于RAG向量化检索',
    `price` DECIMAL(10,2) DEFAULT 0 COMMENT '课程价格',
    `cover_url` VARCHAR(500) COMMENT '封面图片URL',
    `teacher_name` VARCHAR(50) COMMENT '讲师名称',
    `category` VARCHAR(50) COMMENT '课程分类：Java/Python/前端/AI/架构',
    `stock` INT DEFAULT 100 COMMENT '库存数量',
    `status` VARCHAR(20) DEFAULT 'DRAFT' COMMENT '状态：DRAFT-草稿, PUBLISHED-已发布',
    `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `update_time` DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    INDEX `idx_category` (`category`),
    INDEX `idx_status` (`status`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='课程表';

-- 课程章节表
CREATE TABLE IF NOT EXISTS `course_chapter` (
    `id` BIGINT AUTO_INCREMENT PRIMARY KEY COMMENT '章节ID',
    `course_id` BIGINT NOT NULL COMMENT '关联课程ID',
    `title` VARCHAR(200) NOT NULL COMMENT '章节标题',
    `description` TEXT COMMENT '章节描述',
    `order_num` INT DEFAULT 0 COMMENT '排序号，数字越小越靠前',
    INDEX `idx_course_id` (`course_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='课程章节表';

-- 订单表
CREATE TABLE IF NOT EXISTS `order_info` (
    `id` BIGINT AUTO_INCREMENT PRIMARY KEY COMMENT '订单ID',
    `user_id` BIGINT NOT NULL COMMENT '下单用户ID',
    `course_id` BIGINT NOT NULL COMMENT '购买的课程ID',
    `amount` DECIMAL(10,2) NOT NULL COMMENT '订单金额',
    `status` VARCHAR(20) DEFAULT 'UNPAID' COMMENT '状态：UNPAID-待支付, PAID-已支付, CANCELLED-已取消',
    `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `pay_time` DATETIME COMMENT '支付时间',
    INDEX `idx_user_id` (`user_id`),
    INDEX `idx_status_time` (`status`, `create_time`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='订单表';

-- AI会话表
CREATE TABLE IF NOT EXISTS `chat_session` (
    `id` BIGINT AUTO_INCREMENT PRIMARY KEY COMMENT '会话ID',
    `user_id` BIGINT NOT NULL COMMENT '用户ID',
    `title` VARCHAR(200) COMMENT '会话标题',
    `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `update_time` DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    INDEX `idx_user_id` (`user_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='AI对话会话表';

-- Seata AT模式回滚日志表
CREATE TABLE IF NOT EXISTS `undo_log` (
    `id` BIGINT AUTO_INCREMENT PRIMARY KEY COMMENT '主键',
    `branch_id` BIGINT NOT NULL COMMENT '分支事务ID',
    `xid` VARCHAR(100) NOT NULL COMMENT '全局事务XID',
    `context` VARCHAR(128) NOT NULL COMMENT '上下文',
    `rollback_info` LONGBLOB NOT NULL COMMENT '回滚信息',
    `log_status` INT NOT NULL COMMENT '日志状态',
    `log_created` DATETIME NOT NULL COMMENT '创建时间',
    `log_modified` DATETIME NOT NULL COMMENT '修改时间',
    UNIQUE KEY `ux_undo_log` (`xid`, `branch_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='Seata AT模式回滚日志';

-- ============================================
-- 种子数据：8门课程（用于 RAG 向量检索）
-- ============================================

INSERT INTO `course` (`name`, `description`, `price`, `cover_url`, `teacher_name`, `category`, `stock`, `status`) VALUES
('Java 从入门到精通', '本课程面向零基础学员，系统讲解Java编程语言的核心知识。从基础语法、面向对象编程思想，到集合框架、IO流、多线程与并发编程，再到JDK新特性，全面覆盖Java开发所需技能。课程包含大量动手实践项目，包括学生管理系统、聊天室、Web爬虫等。适合编程初学者、转行人员、计算机专业在校生。前置知识：无需编程基础，会使用电脑即可。学完本课程后，你将能够独立开发Java桌面应用程序，具备进入企业级Java开发的基础能力。', 199.00, 'https://example.com/covers/java.jpg', '张三', 'Java', 100, 'PUBLISHED'),
('Spring Boot 微服务实战', '本课程深入讲解Spring Boot 3与Spring Cloud微服务架构全栈技术。涵盖Spring Boot自动配置原理、RESTful API开发、MyBatis-Plus数据访问、Redis缓存与分布式锁、RabbitMQ消息队列、Spring Cloud Gateway网关、Nacos服务注册与配置中心、OpenFeign远程调用、Seata分布式事务等核心内容。通过电商系统实战项目，让你掌握微服务架构设计与落地能力。适合有Java基础的开发者，想转型微服务架构的后端工程师。', 299.00, 'https://example.com/covers/springboot.jpg', '李四', 'Java', 100, 'PUBLISHED'),
('Python 数据分析', '本课程系统讲解Python数据分析全流程，从NumPy数组运算、Pandas数据处理、Matplotlib可视化，到实际的数据清洗、探索性分析、统计建模。课程使用真实数据集进行实战，涵盖金融数据、电商数据、社交媒体数据等场景。适合数据分析师、产品经理、运营人员、想转型数据方向的开发者。前置知识：了解Python基础语法。学完后你将能够独立完成数据分析项目，具备数据驱动决策的能力。', 249.00, 'https://example.com/covers/python.jpg', '王五', 'Python', 100, 'PUBLISHED'),
('Vue3 前端实战', '本课程从Vue3基础到项目实战，涵盖Composition API、响应式原理、组件化开发、Vue Router路由管理、Pinia状态管理、Vite构建工具、TypeScript集成、Element Plus UI组件库、Axios网络请求、WebSocket实时通信等核心技术。通过管理后台和商城项目实战，让你具备企业级前端开发能力。适合有HTML/CSS/JavaScript基础的前端学习者。', 199.00, 'https://example.com/covers/vue3.jpg', '赵六', '前端', 100, 'PUBLISHED'),
('AI 大模型应用开发', '本课程全面讲解大模型应用开发技术，包括LLM原理与API调用、Prompt Engineering提示词工程、RAG检索增强生成、Function Calling函数调用、Agent智能体开发、向量数据库（Redis/Milvus）、LangChain/Spring AI框架、Fine-tuning微调、模型部署与优化。通过AI客服、知识库问答、智能助手等项目实战，让你掌握AI应用开发全栈能力。适合有Python/Java基础，想进入AI应用开发领域的工程师。', 399.00, 'https://example.com/covers/ai.jpg', '钱七', 'AI', 100, 'PUBLISHED'),
('云原生架构设计', '本课程深入讲解云原生技术栈，包括Docker容器化、Kubernetes编排、Helm包管理、CI/CD流水线（Jenkins/GitHub Actions）、Prometheus监控、Grafana可视化、ELK日志收集、Istio服务网格、Serverless架构等。通过微服务上云实战，让你具备云原生架构设计与运维能力。适合有Java/Go基础，想转型云原生方向的后端工程师。', 349.00, 'https://example.com/covers/cloud.jpg', '孙八', '架构', 100, 'PUBLISHED'),
('MySQL 性能优化', '本课程系统讲解MySQL性能优化技术，包括索引原理与优化（B+Tree、覆盖索引、索引下推）、SQL调优（执行计划分析、慢查询优化）、锁机制（行锁、间隙锁、意向锁）、事务隔离级别、分库分表（ShardingSphere）、读写分离、主从复制、数据库连接池调优等。适合有MySQL基础，想深入掌握数据库优化技术的后端工程师。', 149.00, 'https://example.com/covers/mysql.jpg', '周九', '架构', 100, 'PUBLISHED'),
('Redis 深度解析', '本课程深入讲解Redis核心知识，包括五种基本数据结构与应用场景、持久化机制（RDB/AOF）、内存管理与淘汰策略、主从复制、Redis Sentinel哨兵、Redis Cluster集群、分布式锁（Redisson）、延迟队列、限流器、布隆过滤器、Redis Lua脚本等。通过缓存设计、秒杀系统、排行榜等实战场景，让你掌握Redis在高并发系统中的应用。', 129.00, 'https://example.com/covers/redis.jpg', '吴十', '架构', 100, 'PUBLISHED');

-- 课程章节数据
INSERT INTO `course_chapter` (`course_id`, `title`, `description`, `order_num`) VALUES
-- Java 从入门到精通
(1, 'Java 基础语法', '变量、数据类型、运算符、流程控制', 1),
(1, '面向对象编程', '类与对象、继承、多态、接口、抽象类', 2),
(1, '集合框架', 'List、Set、Map、Collections工具类', 3),
(1, 'IO 与文件操作', '字节流、字符流、NIO、文件操作', 4),
(1, '多线程与并发', '线程创建、同步、线程池、JUC并发工具', 5),
-- Spring Boot 微服务实战
(2, 'Spring Boot 核心', '自动配置、Starter原理、配置文件', 1),
(2, 'RESTful API 开发', 'Controller、参数校验、统一响应', 2),
(2, '数据访问层', 'MyBatis-Plus、分页查询、自动填充', 3),
(2, '缓存与消息队列', 'Redis缓存、RabbitMQ异步解耦', 4),
(2, '微服务架构', 'Gateway、Nacos、Feign、Seata', 5),
-- Python 数据分析
(3, 'NumPy 基础', '数组创建、索引切片、广播运算', 1),
(3, 'Pandas 数据处理', 'DataFrame、数据清洗、分组聚合', 2),
(3, 'Matplotlib 可视化', '折线图、柱状图、散点图、热力图', 3),
(3, '实战项目', '金融数据分析、电商用户行为分析', 4),
-- Vue3 前端实战
(4, 'Vue3 基础', '组合式API、响应式系统、生命周期', 1),
(4, '组件化开发', '组件通信、插槽、Provide/Inject', 2),
(4, '路由与状态管理', 'Vue Router、Pinia', 3),
(4, '项目实战', '管理后台、商城项目', 4),
-- AI 大模型应用开发
(5, 'LLM 基础', '大模型原理、API调用、Prompt工程', 1),
(5, 'RAG 检索增强', '向量数据库、文档切分、检索生成', 2),
(5, 'Agent 智能体', 'Function Calling、工具调用、多智能体', 3),
(5, '框架实战', 'Spring AI、LangChain集成', 4),
-- 云原生架构设计
(6, 'Docker 容器化', '镜像构建、容器管理、Docker Compose', 1),
(6, 'Kubernetes 编排', 'Pod、Service、Deployment、Ingress', 2),
(6, 'CI/CD 流水线', 'Jenkins、GitHub Actions、自动化部署', 3),
(6, '监控与可观测性', 'Prometheus、Grafana、ELK', 4),
-- MySQL 性能优化
(7, '索引优化', 'B+Tree原理、索引设计、覆盖索引', 1),
(7, 'SQL 调优', '执行计划、慢查询、SQL改写技巧', 2),
(7, '锁与事务', '行锁、间隙锁、事务隔离级别', 3),
(7, '分库分表', 'ShardingSphere、读写分离', 4),
-- Redis 深度解析
(8, '数据结构与应用', 'String/Hash/List/Set/ZSet场景', 1),
(8, '持久化与高可用', 'RDB、AOF、主从复制、哨兵', 2),
(8, '分布式特性', '分布式锁、延迟队列、限流器', 3),
(8, '集群与实战', 'Redis Cluster、缓存设计、秒杀', 4);
