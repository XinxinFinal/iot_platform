-- ============================================================
-- AI 模型配置表：新增「调用协议」字段
-- 用于区分上游模型走 OpenAI 兼容协议还是 Anthropic 兼容协议
--   openai    -> /v1/chat/completions（DeepSeek/GLM/MiniMax-abab/GPT 等）
--   anthropic -> /v1/messages（Claude / MiniMax-M2 等 Anthropic 端点）
-- ============================================================
ALTER TABLE `ai_model_config`
    ADD COLUMN `protocol` VARCHAR(20) NOT NULL DEFAULT 'openai'
        COMMENT '调用协议: openai / anthropic' AFTER `provider`;

-- 历史数据兜底：claude 提供商按 anthropic 协议
UPDATE `ai_model_config` SET `protocol` = 'anthropic' WHERE `provider` = 'claude';
