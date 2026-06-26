-- 通知表扩展：告警语义、阅读状态与来源信息
ALTER TABLE `notification`
    ADD COLUMN `category` VARCHAR(20) NOT NULL DEFAULT 'NOTICE' COMMENT '消息类别: NOTICE, ALARM, SYSTEM' AFTER `type`,
    ADD COLUMN `level` VARCHAR(20) NOT NULL DEFAULT 'INFO' COMMENT '消息级别: INFO, WARNING, ERROR, CRITICAL' AFTER `category`,
    ADD COLUMN `read_status` VARCHAR(20) NOT NULL DEFAULT 'UNREAD' COMMENT '阅读状态: UNREAD, READ' AFTER `status`,
    ADD COLUMN `source_type` VARCHAR(20) DEFAULT NULL COMMENT '来源类型: SCENE, DEVICE, SYSTEM' AFTER `read_status`,
    ADD COLUMN `source_id` VARCHAR(64) DEFAULT NULL COMMENT '来源ID' AFTER `source_type`,
    ADD COLUMN `alarm_status` VARCHAR(20) DEFAULT NULL COMMENT '告警状态: ACTIVE, ACKED, RECOVERED' AFTER `source_id`,
    ADD COLUMN `trigger_value` VARCHAR(255) DEFAULT NULL COMMENT '触发值' AFTER `alarm_status`,
    ADD KEY `idx_category` (`category`),
    ADD KEY `idx_level` (`level`),
    ADD KEY `idx_read_status` (`read_status`),
    ADD KEY `idx_source` (`source_type`, `source_id`);
