-- 角色权限关联表
CREATE TABLE IF NOT EXISTS sys_role_permission (
    role_id         VARCHAR(64)      NOT NULL COMMENT '角色ID',
    permission_id   VARCHAR(64)      NOT NULL COMMENT '权限ID',
    PRIMARY KEY (role_id, permission_id),
    INDEX idx_permission_id (permission_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='角色权限关联表';
