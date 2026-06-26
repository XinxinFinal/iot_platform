-- 虚拟设备Topic配置表
CREATE TABLE `virtual_device_topic` (
    `id`          BIGINT NOT NULL AUTO_INCREMENT COMMENT '主键',
    `device_id`   VARCHAR(64) NOT NULL COMMENT '设备ID',
    `product_id`  VARCHAR(64) NOT NULL COMMENT '产品ID',
    `topic_type`  VARCHAR(32) NOT NULL COMMENT 'Topic类型枚举',
    `topic_value` VARCHAR(255) NOT NULL COMMENT '实际Topic值',
    `created_at`  DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `updated_at`   DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    PRIMARY KEY (`id`),
    UNIQUE KEY `uk_device_topic` (`device_id`, `topic_type`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='虚拟设备Topic配置';