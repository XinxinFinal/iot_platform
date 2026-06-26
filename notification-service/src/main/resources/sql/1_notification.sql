-- 通知表
CREATE TABLE IF NOT EXISTS `notification` (
    `id` VARCHAR(64) NOT NULL COMMENT '通知ID',
    `title` VARCHAR(255) NOT NULL COMMENT '通知标题',
    `content` TEXT NOT NULL COMMENT '通知内容',
    `type` VARCHAR(20) NOT NULL COMMENT '通知类型: SMS, EMAIL, PUSH, WEBSOCKET',
    `recipient` VARCHAR(255) NOT NULL COMMENT '接收人',
    `tenant_id` BIGINT NOT NULL COMMENT '租户ID',
    `device_id` VARCHAR(64) DEFAULT NULL COMMENT '关联设备ID',
    `rule_id` VARCHAR(64) DEFAULT NULL COMMENT '关联规则ID',
    `status` VARCHAR(20) NOT NULL DEFAULT 'PENDING' COMMENT '发送状态: PENDING, SENT, FAILED',
    `retry_count` INT DEFAULT 0 COMMENT '重试次数',
    `send_time` DATETIME DEFAULT NULL COMMENT '发送时间',
    `error_message` TEXT DEFAULT NULL COMMENT '错误消息',
    `created_time` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `updated_time` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    `deleted` TINYINT NOT NULL DEFAULT 0 COMMENT '删除标记',
    PRIMARY KEY (`id`),
    KEY `idx_tenant_id` (`tenant_id`),
    KEY `idx_device_id` (`device_id`),
    KEY `idx_rule_id` (`rule_id`),
    KEY `idx_status` (`status`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='通知表';