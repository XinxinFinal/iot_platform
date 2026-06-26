-- 产品Topic配置表
CREATE TABLE `product_topic_config` (
    `id`          BIGINT NOT NULL AUTO_INCREMENT COMMENT '主键',
    `product_id`  VARCHAR(64) NOT NULL COMMENT '产品ID',
    `topic_type`  VARCHAR(32) NOT NULL COMMENT 'Topic类型枚举',
    `template`    VARCHAR(255) NOT NULL COMMENT 'Topic模板',
    `created_at`  DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `updated_at`  DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    PRIMARY KEY (`id`),
    UNIQUE KEY `uk_product_topic` (`product_id`, `topic_type`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='产品Topic配置';