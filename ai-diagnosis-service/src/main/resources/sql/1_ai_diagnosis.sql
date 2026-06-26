-- ============================================================
-- AI 售后智能诊断 MVP
-- 存储职责：
--   MySQL: 文档元数据、切片、会话、消息、工具调用日志
--   Redis: 切片 payload/embedding 缓存；RediSearch 可用时承载向量索引
-- ============================================================

CREATE TABLE IF NOT EXISTS `ai_knowledge_document` (
    `id`            BIGINT       NOT NULL COMMENT '主键ID(雪花)',
    `name`          VARCHAR(200) NOT NULL COMMENT '文档名称',
    `doc_type`      VARCHAR(40)  NOT NULL DEFAULT 'SOP' COMMENT '文档类型: MANUAL/ERROR_CODE/SOP/CASE/OTHER',
    `source`        VARCHAR(255) DEFAULT NULL COMMENT '来源',
    `content_hash`  VARCHAR(64)  NOT NULL COMMENT '内容SHA-256',
    `chunk_count`   INT          NOT NULL DEFAULT 0 COMMENT '切片数量',
    `status`        VARCHAR(20)  NOT NULL DEFAULT 'READY' COMMENT '状态: READY/FAILED',
    `remark`        VARCHAR(255) DEFAULT NULL COMMENT '备注',
    `tenant_id`     BIGINT       NOT NULL DEFAULT 1 COMMENT '租户ID',
    `created_time`  DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `updated_time`  DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    `deleted`       TINYINT(1)   NOT NULL DEFAULT 0 COMMENT '删除标记',
    PRIMARY KEY (`id`),
    KEY `idx_doc_tenant_type` (`tenant_id`, `doc_type`),
    KEY `idx_doc_hash` (`content_hash`)
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4 COMMENT = 'AI诊断知识文档';

CREATE TABLE IF NOT EXISTS `ai_knowledge_chunk` (
    `id`            BIGINT       NOT NULL COMMENT '主键ID(雪花)',
    `document_id`   BIGINT       NOT NULL COMMENT '文档ID',
    `chunk_no`      INT          NOT NULL COMMENT '文档内切片序号',
    `title`         VARCHAR(200) DEFAULT NULL COMMENT '切片标题',
    `content`       TEXT         NOT NULL COMMENT '切片内容',
    `embedding`     MEDIUMTEXT   DEFAULT NULL COMMENT '向量JSON，测试MVP保底存储',
    `dimension`     INT          DEFAULT NULL COMMENT '向量维度',
    `tenant_id`     BIGINT       NOT NULL DEFAULT 1 COMMENT '租户ID',
    `created_time`  DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `updated_time`  DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    `deleted`       TINYINT(1)   NOT NULL DEFAULT 0 COMMENT '删除标记',
    PRIMARY KEY (`id`),
    KEY `idx_chunk_document` (`document_id`),
    KEY `idx_chunk_tenant` (`tenant_id`)
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4 COMMENT = 'AI诊断知识切片';

CREATE TABLE IF NOT EXISTS `ai_diagnosis_session` (
    `id`            BIGINT       NOT NULL COMMENT '主键ID(雪花)',
    `title`         VARCHAR(200) NOT NULL COMMENT '会话标题',
    `device_key`    VARCHAR(100) DEFAULT NULL COMMENT '设备标识(ID/编码/SN)',
    `device_id`     VARCHAR(64)  DEFAULT NULL COMMENT '解析后的设备ID',
    `tenant_id`     BIGINT       NOT NULL DEFAULT 1 COMMENT '租户ID',
    `created_time`  DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `updated_time`  DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    `deleted`       TINYINT(1)   NOT NULL DEFAULT 0 COMMENT '删除标记',
    PRIMARY KEY (`id`),
    KEY `idx_session_device` (`device_id`),
    KEY `idx_session_tenant` (`tenant_id`)
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4 COMMENT = 'AI诊断会话';

CREATE TABLE IF NOT EXISTS `ai_diagnosis_message` (
    `id`            BIGINT      NOT NULL COMMENT '主键ID(雪花)',
    `session_id`    BIGINT      NOT NULL COMMENT '会话ID',
    `role`          VARCHAR(20) NOT NULL COMMENT '角色: USER/ASSISTANT/SYSTEM',
    `content`       TEXT        NOT NULL COMMENT '消息内容',
    `citations`     TEXT        DEFAULT NULL COMMENT '引用证据JSON',
    `tool_summary`  TEXT        DEFAULT NULL COMMENT '工具调用摘要JSON',
    `tenant_id`     BIGINT      NOT NULL DEFAULT 1 COMMENT '租户ID',
    `created_time`  DATETIME    NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `updated_time`  DATETIME    NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    `deleted`       TINYINT(1)  NOT NULL DEFAULT 0 COMMENT '删除标记',
    PRIMARY KEY (`id`),
    KEY `idx_message_session` (`session_id`, `created_time`)
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4 COMMENT = 'AI诊断会话消息';

CREATE TABLE IF NOT EXISTS `ai_diagnosis_tool_log` (
    `id`            BIGINT       NOT NULL COMMENT '主键ID(雪花)',
    `session_id`    BIGINT       DEFAULT NULL COMMENT '会话ID',
    `tool_name`     VARCHAR(80)  NOT NULL COMMENT '工具名称',
    `request_body`  TEXT         DEFAULT NULL COMMENT '请求参数JSON',
    `response_body` TEXT         DEFAULT NULL COMMENT '响应结果JSON',
    `status`        VARCHAR(20)  NOT NULL DEFAULT 'SUCCESS' COMMENT '状态: SUCCESS/FAILED',
    `error_message` VARCHAR(500) DEFAULT NULL COMMENT '错误信息',
    `tenant_id`     BIGINT       NOT NULL DEFAULT 1 COMMENT '租户ID',
    `created_time`  DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `updated_time`  DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    `deleted`       TINYINT(1)   NOT NULL DEFAULT 0 COMMENT '删除标记',
    PRIMARY KEY (`id`),
    KEY `idx_tool_session` (`session_id`),
    KEY `idx_tool_name` (`tool_name`)
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4 COMMENT = 'AI诊断工具调用日志';
