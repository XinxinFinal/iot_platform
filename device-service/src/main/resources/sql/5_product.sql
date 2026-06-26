-- 产品表
CREATE TABLE IF NOT EXISTS `product` (
    `id` VARCHAR(64) NOT NULL COMMENT '产品ID',
    `product_code` VARCHAR(64) NOT NULL COMMENT '产品编码（唯一）',
    `product_name` VARCHAR(128) NOT NULL COMMENT '产品名称',
    `tenant_id` BIGINT NOT NULL COMMENT '租户ID',
    `category_id` VARCHAR(64) DEFAULT NULL COMMENT '品类ID',
    `description` VARCHAR(500) DEFAULT NULL COMMENT '产品描述',
    `status` VARCHAR(20) NOT NULL DEFAULT 'ENABLED' COMMENT '状态：ENABLED/DISABLED',
    `created_time` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `updated_time` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    `deleted` TINYINT NOT NULL DEFAULT 0 COMMENT '删除标记',
    PRIMARY KEY (`id`),
    UNIQUE KEY `uk_product_code` (`product_code`),
    KEY `idx_tenant_id` (`tenant_id`),
    KEY `idx_category_id` (`category_id`),
    KEY `idx_status` (`status`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='产品表';