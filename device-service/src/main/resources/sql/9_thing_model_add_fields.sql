-- 物模型表添加字段（类型、故障标识、描述）
-- 执行时间：2026-05-20

-- 添加描述字段
ALTER TABLE `thing_model` ADD COLUMN `description` VARCHAR(500) DEFAULT NULL COMMENT '描述' AFTER `default_value`;

-- 添加类型字段（PROPERTY/SERVICE/EVENT）
ALTER TABLE `thing_model` ADD COLUMN `type` VARCHAR(20) NOT NULL DEFAULT 'PROPERTY' COMMENT '类型：PROPERTY/SERVICE/EVENT' AFTER `description`;

-- 添加故障标识字段
ALTER TABLE `thing_model` ADD COLUMN `is_fault` TINYINT(1) NOT NULL DEFAULT 0 COMMENT '是否故障事件：0-否，1-是' AFTER `type`;

-- 创建索引
ALTER TABLE `thing_model` ADD INDEX `idx_type` (`type`);
