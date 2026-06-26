-- ============================================================
-- AI 模型配置表
-- 统一走 OpenAI 兼容接口：base_url + api_key + model 三要素
-- api_key 加密存储（AES，密钥取环境变量 IOT_AI_AES_KEY）
-- 全局仅允许启用一个（enabled=1 唯一，由后端事务保证互斥）
-- ============================================================
CREATE TABLE IF NOT EXISTS `ai_model_config` (
    `id`               BIGINT       NOT NULL COMMENT '主键ID(雪花)',
    `name`             VARCHAR(100) NOT NULL COMMENT '配置名称，如 DeepSeek-Chat',
    `provider`         VARCHAR(50)  NOT NULL COMMENT '提供商标识(展示分组): deepseek/minimax/claude/openai/glm/custom',
    `base_url`         VARCHAR(255) NOT NULL COMMENT 'OpenAI兼容接口地址，如 https://api.deepseek.com',
    `api_key`          VARCHAR(512) NOT NULL COMMENT 'API密钥(AES加密存储)',
    `model`            VARCHAR(100) NOT NULL COMMENT '模型名，如 deepseek-chat / glm-4 / gpt-4o',
    `completions_path` VARCHAR(100) DEFAULT NULL COMMENT '可选: 自定义 completions 路径(默认 /v1/chat/completions)',
    `temperature`      DECIMAL(3,2) DEFAULT 0.20 COMMENT '采样温度',
    `enabled`          TINYINT(1)   NOT NULL DEFAULT 0 COMMENT '是否启用(全局唯一)',
    `remark`           VARCHAR(255) DEFAULT NULL COMMENT '备注',
    `tenant_id`        BIGINT       NOT NULL DEFAULT 1 COMMENT '租户ID',
    `created_time`     DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `updated_time`     DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    `deleted`          TINYINT(1)   NOT NULL DEFAULT 0 COMMENT '删除标记',
    PRIMARY KEY (`id`),
    KEY `idx_enabled` (`enabled`),
    KEY `idx_tenant` (`tenant_id`)
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4 COMMENT = 'AI模型配置表';
