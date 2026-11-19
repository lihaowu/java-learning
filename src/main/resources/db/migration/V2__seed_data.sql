-- 种子数据：admin / Admin@123（ROLE_ADMIN），user / User@123（ROLE_USER）
-- 哈希由 BCryptPasswordEncoder($2a, cost 10) 生成
INSERT INTO sys_role (code, name) VALUES
    ('ROLE_ADMIN', '管理员'),
    ('ROLE_USER', '普通用户');

INSERT INTO sys_user (username, password_hash, email, enabled) VALUES
    ('admin', '$2a$10$GKFAbkcYkfF1HGLZOsaVSeM2LPWrtRBOt.lsUqa.AhgZ1v0pVa7N2', 'admin@example.com', TRUE),
    ('user',  '$2a$10$6iC9wpE/JvY3aZ.dqO/q6.BRZ4XHNy8nKprolASPV2D3s1y9UwgWe', 'user@example.com',  TRUE);

INSERT INTO sys_user_role (user_id, role_id)
SELECT u.id, r.id
FROM sys_user u, sys_role r
WHERE u.username = 'admin' AND r.code = 'ROLE_ADMIN';

INSERT INTO sys_user_role (user_id, role_id)
SELECT u.id, r.id
FROM sys_user u, sys_role r
WHERE u.username = 'user' AND r.code = 'ROLE_USER';
