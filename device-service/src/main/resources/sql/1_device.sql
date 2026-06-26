-- 设备表
CREATE TABLE IF NOT EXISTS device (
    id              VARCHAR(64)      NOT NULL COMMENT '设备ID',
    device_name     VARCHAR(128)     NOT NULL COMMENT '设备名称',
    device_code     VARCHAR(64)      NOT NULL COMMENT '设备编码（唯一标识）',
    product_id      VARCHAR(64)      NOT NULL COMMENT '产品ID',
    tenant_id       BIGINT           DEFAULT 1 COMMENT '租户ID',
    status          VARCHAR(32)      DEFAULT 'INACTIVE' COMMENT '设备状态：ONLINE=在线，OFFLINE=离线，INACTIVE=未激活',
    device_type     VARCHAR(32)      DEFAULT 'DIRECT' COMMENT '设备类型：DIRECT=直连，GATEWAY=网关子设备',
    protocol        VARCHAR(32)      DEFAULT 'MQTT' COMMENT '连接协议：MQTT，HTTP，COAP',
    last_online_time DATETIME         COMMENT '最后在线时间',
    description     VARCHAR(255)      COMMENT '设备描述',
    created_time    DATETIME         DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    updated_time     DATETIME         DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    deleted         TINYINT          DEFAULT 0 COMMENT '删除标记',
    is_virtual      TINYINT          DEFAULT 0 COMMENT '是否虚拟设备',
    virtual_config  TEXT              COMMENT '虚拟设备配置JSON',
    PRIMARY KEY (id),
    UNIQUE KEY uk_device_code (device_code),
    INDEX idx_product_id (product_id),
    INDEX idx_tenant_id (tenant_id),
    INDEX idx_status (status)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='设备表';
