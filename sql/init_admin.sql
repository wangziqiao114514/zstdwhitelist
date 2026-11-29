-- 初始化管理员账号（密码为明文比对，与原实现一致；上线后请尽快更换）
INSERT INTO operators (permission_level, role_name, username, password, nickname)
SELECT 1, 'ADMIN', 'admin', 'ChangeMe123', '管理员'
WHERE NOT EXISTS (SELECT 1 FROM operators WHERE username = 'admin');
