-- ============================================================
-- AI 模型配置表：新增模型类型与向量维度
-- 用于区分对话模型(CHAT)与向量模型(EMBEDDING)。
-- 历史配置统一归为 CHAT；后端启用逻辑调整为同类型互斥。
-- ============================================================
ALTER TABLE `ai_model_config`
    ADD COLUMN `model_type` VARCHAR(20) NOT NULL DEFAULT 'CHAT'
        COMMENT '模型类型: CHAT / EMBEDDING' AFTER `protocol`,
    ADD COLUMN `dimension` INT DEFAULT NULL
        COMMENT '向量维度，仅 EMBEDDING 类型需要' AFTER `model_type`;

UPDATE `ai_model_config`
SET `model_type` = 'CHAT'
WHERE `model_type` IS NULL OR `model_type` = '';

CREATE INDEX `idx_ai_model_type_enabled`
    ON `ai_model_config` (`model_type`, `enabled`);
