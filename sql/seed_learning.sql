-- ============================================
-- 种子数据：给 admin 添加已购课程和学习记录
-- ============================================

-- admin 已购课程（id=5 是 admin）
INSERT INTO `user_course` (`user_id`, `course_id`, `progress`) VALUES
(5, 1, 60),
(5, 2, 30),
(5, 5, 80);

-- admin 学习记录（最近7天）
INSERT INTO `learning_record` (`user_id`, `course_id`, `chapter_id`, `duration`, `learn_date`) VALUES
-- 今天
(5, 1, 1, 1800, CURDATE()),
(5, 1, 2, 1200, CURDATE()),
(5, 5, 1, 2400, CURDATE()),
-- 昨天
(5, 1, 1, 3600, DATE_SUB(CURDATE(), INTERVAL 1 DAY)),
(5, 2, 1, 1800, DATE_SUB(CURDATE(), INTERVAL 1 DAY)),
-- 2天前
(5, 5, 2, 2700, DATE_SUB(CURDATE(), INTERVAL 2 DAY)),
(5, 1, 3, 900, DATE_SUB(CURDATE(), INTERVAL 2 DAY)),
-- 3天前
(5, 2, 2, 1500, DATE_SUB(CURDATE(), INTERVAL 3 DAY)),
-- 5天前
(5, 5, 3, 3000, DATE_SUB(CURDATE(), INTERVAL 5 DAY)),
-- 7天前
(5, 1, 1, 2100, DATE_SUB(CURDATE(), INTERVAL 7 DAY));
