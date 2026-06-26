-- 物模型表（DP点）
CREATE TABLE IF NOT EXISTS `thing_model` (
    `id` VARCHAR(64) NOT NULL COMMENT '物模型ID',
    `product_id` VARCHAR(64) NOT NULL COMMENT '产品ID',
    `identifier` VARCHAR(64) NOT NULL COMMENT '标识符（如 temperature、humidity）',
    `name` VARCHAR(128) NOT NULL COMMENT '名称（如 温度、湿度）',
    `data_type` VARCHAR(20) NOT NULL COMMENT '数据类型（int、float、string、bool）',
    `unit` VARCHAR(20) DEFAULT NULL COMMENT '单位（如 ℃、%）',
    `min` DOUBLE DEFAULT NULL COMMENT '最小值',
    `max` DOUBLE DEFAULT NULL COMMENT '最大值',
    `step` DOUBLE DEFAULT NULL COMMENT '步长',
    `default_value` VARCHAR(128) DEFAULT NULL COMMENT '默认值',
    `created_time` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `updated_time` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    PRIMARY KEY (`id`),
    KEY `idx_product_id` (`product_id`),
    KEY `idx_product_identifier` (`product_id`, `identifier`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='物模型表';