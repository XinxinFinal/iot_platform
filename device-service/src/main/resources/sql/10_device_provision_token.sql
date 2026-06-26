-- 配网Token表
-- 存储设备配网Token，用于App配网时生成临时凭证

CREATE TABLE IF NOT EXISTS device_provision_token (
    token           VARCHAR(64) PRIMARY KEY COMMENT 'Token',
    device_id       VARCHAR(32) NOT NULL COMMENT '设备ID',
    product_id      VARCHAR(32) NOT NULL COMMENT '产品ID',
    tenant_id       BIGINT NOT NULL COMMENT '租户ID',

    -- 签名信息
    sign            VARCHAR(128) NOT NULL COMMENT '签名',

    -- 有效期
    expires_at      DATETIME NOT NULL COMMENT '过期时间',

    -- 状态
    status          TINYINT DEFAULT 1 COMMENT '0未使用 1已使用 2已过期 3已撤销',
    used_at         DATETIME COMMENT '使用时间',

    created_at      DATETIME DEFAULT CURRENT_TIMESTAMP,

    INDEX idx_device_id (device_id),
    INDEX idx_status (status),
    INDEX idx_expires_at (expires_at)
) COMMENT '配网Token表';