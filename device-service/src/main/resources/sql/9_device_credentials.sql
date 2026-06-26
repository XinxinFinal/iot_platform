-- 设备凭证表
-- 存储设备的MQTT连接凭证，用于设备接入认证

CREATE TABLE IF NOT EXISTS device_credentials (
    id              VARCHAR(32) PRIMARY KEY COMMENT '凭证ID',
    device_id       VARCHAR(32) NOT NULL COMMENT '设备ID',
    product_id      VARCHAR(32) NOT NULL COMMENT '产品ID',
    tenant_id       BIGINT NOT NULL COMMENT '租户ID',

    -- MQTT 连接凭证
    mqtt_username   VARCHAR(64) NOT NULL COMMENT 'MQTT用户名',
    mqtt_password   VARCHAR(256) NOT NULL COMMENT 'MQTT密码(加密)',
    mqtt_client_id  VARCHAR(64) NOT NULL COMMENT 'ClientID',

    -- 分配的集群
    cluster_id      VARCHAR(32) NOT NULL COMMENT 'MQTT集群ID',

    -- 主题配置(JSON)
    topics_config   JSON COMMENT '主题配置',

    -- 有效期
    expires_at      DATETIME NOT NULL COMMENT '过期时间',

    -- 状态
    status          TINYINT DEFAULT 1 COMMENT '0未激活 1激活 2过期 3撤销 4风控',

    -- 安全
    sign_key        VARCHAR(64) COMMENT '签名密钥',
    encrypt_key    VARCHAR(64) COMMENT '加密密钥',

    -- 元数据
    first_used_at   DATETIME COMMENT '首次使用时间',
    last_used_at    DATETIME COMMENT '最后使用时间',
    use_count       INT DEFAULT 0 COMMENT '使用次数',

    created_at      DATETIME DEFAULT CURRENT_TIMESTAMP,
    updated_at      DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,

    INDEX idx_device_id (device_id),
    INDEX idx_status_expires (status, expires_at),
    INDEX idx_tenant_id (tenant_id),
    INDEX idx_product_id (product_id)
) COMMENT '设备凭证表';