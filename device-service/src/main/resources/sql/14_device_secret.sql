-- 设备密钥表（阿里云 IoT 三要素 · 一机一密）
-- 设备创建时生成 deviceSecret 并落库；MQTT 连接认证由 Golang 用 deviceSecret 做 HMAC 验签

CREATE TABLE IF NOT EXISTS device_secret (
    id              VARCHAR(32) PRIMARY KEY COMMENT '主键ID',
    device_id       VARCHAR(32) NOT NULL COMMENT '设备ID',
    product_id      VARCHAR(32) NOT NULL COMMENT '产品ID',

    -- 三要素
    product_key     VARCHAR(64) NOT NULL COMMENT 'ProductKey(产品级)',
    device_name     VARCHAR(64) NOT NULL COMMENT 'DeviceName(产品内唯一,=deviceCode)',
    device_secret   VARCHAR(128) NOT NULL COMMENT 'DeviceSecret(设备级对称密钥,签名核心凭证)',

    created_at      DATETIME DEFAULT CURRENT_TIMESTAMP,
    updated_at      DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,

    UNIQUE KEY uk_device_id (device_id),
    UNIQUE KEY uk_pk_dn (product_key, device_name),
    INDEX idx_product_id (product_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='设备密钥表(三要素)';

-- device 表增加 sn 列（出厂序列号，便于追溯，区别于业务编码 device_code）
ALTER TABLE device ADD COLUMN sn VARCHAR(64) DEFAULT NULL COMMENT '设备序列号(烧录)' AFTER device_code;
ALTER TABLE device ADD UNIQUE KEY uk_device_sn (sn);

-- product 表增加 ProductKey / ProductSecret（产品级标识 + 一型一密动态注册密钥）
ALTER TABLE product ADD COLUMN product_key VARCHAR(64) DEFAULT NULL COMMENT 'ProductKey(产品级标识)' AFTER product_code;
ALTER TABLE product ADD COLUMN product_secret VARCHAR(128) DEFAULT NULL COMMENT 'ProductSecret(一型一密注册验签)' AFTER product_key;
ALTER TABLE product ADD UNIQUE KEY uk_product_key (product_key);
