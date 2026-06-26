-- 用户角色关联表
CREATE TABLE IF NOT EXISTS sys_user_role (
    user_id       VARCHAR(64)      NOT NULL COMMENT '用户ID',
    role_id       VARCHAR(64)      NOT NULL COMMENT '角色ID',
    PRIMARY KEY (user_id, role_id),
    INDEX idx_role_id (role_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='用户角色关联表';
