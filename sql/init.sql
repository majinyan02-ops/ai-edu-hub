-- ============================================
-- ai-edu-hub 初始化 SQL
-- ============================================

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
