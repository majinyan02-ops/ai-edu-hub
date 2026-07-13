-- 更新 admin 账号为管理员并充值
UPDATE user
SET role = 'ADMIN',
    nickname = '管理员',
    phone = '13800138000',
    balance = 10000.00
WHERE username = 'admin';
