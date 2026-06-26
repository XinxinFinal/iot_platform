-- 角色表
CREATE TABLE IF NOT EXISTS sys_role (
    id              VARCHAR(64)      NOT NULL COMMENT '角色ID',
    role_code       VARCHAR(50)       NOT NULL COMMENT '角色代码',
    role_name       VARCHAR(50)       NOT NULL COMMENT '角色名称',
    description     VARCHAR(255)      COMMENT '角色描述',
    status          VARCHAR(32)       DEFAULT 'NORMAL' COMMENT '状态: NORMAL=正常, DISABLED=禁用',
    tenant_id       BIGINT           DEFAULT 1 COMMENT '租户ID',
    created_time    DATETIME         DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    updated_time    DATETIME         DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    deleted         TINYINT          DEFAULT 0 COMMENT '删除标记',
    PRIMARY KEY (id),
    UNIQUE KEY uk_role_code (role_code),
    INDEX idx_tenant_id (tenant_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='角色表';
