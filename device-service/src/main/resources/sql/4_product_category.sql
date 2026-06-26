-- 产品品类表
CREATE TABLE IF NOT EXISTS `product_category` (
    `id` VARCHAR(64) NOT NULL COMMENT '品类ID',
    `category_code` VARCHAR(64) NOT NULL COMMENT '品类编码（唯一）',
    `category_name` VARCHAR(128) NOT NULL COMMENT '品类名称',
    `parent_id` VARCHAR(64) DEFAULT NULL COMMENT '父品类ID',
    `level` INT NOT NULL DEFAULT 1 COMMENT '层级深度（1/2/3级）',
    `description` VARCHAR(500) DEFAULT NULL COMMENT '品类描述',
    `icon_url` VARCHAR(255) DEFAULT NULL COMMENT '图标URL',
    `created_time` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `updated_time` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    `deleted` TINYINT NOT NULL DEFAULT 0 COMMENT '删除标记',
    PRIMARY KEY (`id`),
    UNIQUE KEY `uk_category_code` (`category_code`),
    KEY `idx_parent_id` (`parent_id`),
    KEY `idx_level` (`level`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='产品品类表';