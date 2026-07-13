-- 插入管理员账号 admin/admin123
-- BCrypt 密码: admin123
INSERT INTO user (username, password, nickname, phone, balance, role, status)
VALUES ('admin', '$2a$10$N.zmdr9k7uOCQb376NoUnuTJ8iAt6Z5EHsM8lE9lBOsl7iKTVKIUi', '管理员', '13800138000', 10000.00, 'ADMIN', 1);
