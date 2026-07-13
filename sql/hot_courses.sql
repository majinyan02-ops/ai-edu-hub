-- 添加热点课程统计字段
ALTER TABLE course
ADD COLUMN view_count INT DEFAULT 0 COMMENT '浏览次数',
ADD COLUMN purchase_count INT DEFAULT 0 COMMENT '购买次数',
ADD COLUMN hot_score DECIMAL(10,2) DEFAULT 0 COMMENT '热度评分';

-- 添加索引
ALTER TABLE course
ADD INDEX idx_hot_score (hot_score DESC);

-- 更新现有课程的购买数量（从订单表统计）
UPDATE course c
SET purchase_count = (
    SELECT COUNT(*)
    FROM order_info o
    WHERE o.course_id = c.id
    AND o.status = 'PAID'
);

-- 更新热度评分
UPDATE course
SET hot_score = (view_count * 0.3) + (purchase_count * 0.7);

-- 为现有课程添加一些模拟浏览量（实际应由应用层统计）
UPDATE course SET view_count = FLOOR(RAND() * 1000) + 100;
UPDATE course SET hot_score = (view_count * 0.3) + (purchase_count * 0.7);
