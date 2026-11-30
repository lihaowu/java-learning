-- 功能权限表（RBAC：用户-角色-权限）
CREATE TABLE sys_permission (
    id          BIGSERIAL PRIMARY KEY,
    code        VARCHAR(128) NOT NULL UNIQUE,
    name        VARCHAR(64)  NOT NULL,
    type        VARCHAR(16)  NOT NULL, -- MENU / BUTTON / API
    parent_id   BIGINT REFERENCES sys_permission (id),
    path        VARCHAR(255),
    method      VARCHAR(16),
    sort        INTEGER      NOT NULL DEFAULT 0,
    status      SMALLINT     NOT NULL DEFAULT 1,
    create_time TIMESTAMP    NOT NULL DEFAULT now(),
    update_time TIMESTAMP    NOT NULL DEFAULT now()
);

CREATE TABLE sys_role_permission (
    role_id       BIGINT NOT NULL REFERENCES sys_role (id),
    permission_id BIGINT NOT NULL REFERENCES sys_permission (id),
    PRIMARY KEY (role_id, permission_id)
);

INSERT INTO sys_permission (code, name, type, path, method) VALUES
    ('user:info', '当前用户信息', 'API', '/user/info', 'GET'),
    ('user:list', '用户列表', 'API', '/user/list', 'GET'),
    ('user:query', '按用户名查询', 'API', '/user/byUsername', 'GET'),
    ('user:vip', '管理员专属接口', 'API', '/user/vip', 'GET');

-- 管理员：全部权限
INSERT INTO sys_role_permission (role_id, permission_id)
SELECT r.id, p.id
FROM sys_role r
         JOIN sys_permission p ON p.code IN ('user:info', 'user:list', 'user:query', 'user:vip')
WHERE r.code = 'ROLE_ADMIN';

-- 普通用户：查看自己信息、按用户名查询（能否查他人由方法表达式控制）
INSERT INTO sys_role_permission (role_id, permission_id)
SELECT r.id, p.id
FROM sys_role r
         JOIN sys_permission p ON p.code IN ('user:info', 'user:query')
WHERE r.code = 'ROLE_USER';
