-- 用户表
CREATE TABLE IF NOT EXISTS sys_user (
    id              VARCHAR(64)      NOT NULL COMMENT '用户ID',
    username        VARCHAR(50)       NOT NULL COMMENT '用户名',
    password        VARCHAR(100)      NOT NULL COMMENT '密码',
    nickname        VARCHAR(50)       COMMENT '昵称',
    phone           VARCHAR(20)       COMMENT '手机号',
    email           VARCHAR(100)      COMMENT '邮箱',
    avatar          VARCHAR(255)      COMMENT '头像URL',
    status          VARCHAR(32)       DEFAULT 'NORMAL' COMMENT '状态: NORMAL=正常, DISABLED=禁用',
    tenant_id       BIGINT           DEFAULT 1 COMMENT '租户ID',
    last_login_time DATETIME          COMMENT '最后登录时间',
    last_login_ip   VARCHAR(64)       COMMENT '最后登录IP',
    created_at      DATETIME         DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    updated_at      DATETIME         DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    deleted         TINYINT          DEFAULT 0 COMMENT '删除标记: 0=未删除, 1=已删除',
    PRIMARY KEY (id),
    UNIQUE KEY uk_username (username),
    INDEX idx_phone (phone),
    INDEX idx_tenant_id (tenant_id),
    INDEX idx_status (status)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='用户表';
