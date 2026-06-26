-- ============================================================
-- 场景联动表
-- ============================================================
CREATE TABLE IF NOT EXISTS `scene` (
    `id`            VARCHAR(64)  NOT NULL COMMENT '主键ID',
    `scene_name`    VARCHAR(100) NOT NULL COMMENT '场景名称',
    `scene_desc`    VARCHAR(500) DEFAULT NULL COMMENT '场景描述',
    `scene_type`    VARCHAR(20)  NOT NULL DEFAULT 'AUTO' COMMENT '场景类型: AUTO(自动)/MANUAL(一键执行)',
    `match_type`    VARCHAR(10)  NOT NULL DEFAULT 'ALL' COMMENT '触发满足关系: ALL(全部)/ANY(任一)',
    `triggers`      JSON         DEFAULT NULL COMMENT '触发条件(JSON数组)',
    `conditions`    JSON         DEFAULT NULL COMMENT '生效条件(JSON数组)',
    `actions`       JSON         DEFAULT NULL COMMENT '执行动作(JSON数组)',
    `enabled`       TINYINT(1)   NOT NULL DEFAULT 1 COMMENT '是否启用',
    `tenant_id`     BIGINT       NOT NULL DEFAULT 1 COMMENT '租户ID',
    `created_time`  DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `updated_time`  DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    `deleted`       TINYINT(1)   NOT NULL DEFAULT 0 COMMENT '是否删除',
    PRIMARY KEY (`id`),
    KEY `idx_enabled` (`enabled`),
    KEY `idx_tenant` (`tenant_id`)
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4 COMMENT = '场景联动表';

-- ============================================================
-- 场景执行日志表
-- ============================================================
CREATE TABLE IF NOT EXISTS `scene_log` (
    `id`            VARCHAR(64)  NOT NULL COMMENT '主键ID',
    `scene_id`      VARCHAR(64)  NOT NULL COMMENT '场景ID',
    `scene_name`    VARCHAR(100) DEFAULT NULL COMMENT '场景名称(冗余)',
    `trigger_source` VARCHAR(50) DEFAULT NULL COMMENT '触发来源: DEVICE/MANUAL/SCHEDULE',
    `device_id`     VARCHAR(64)  DEFAULT NULL COMMENT '触发设备ID',
    `data_json`     TEXT         DEFAULT NULL COMMENT '触发数据(JSON)',
    `result`        VARCHAR(20)  DEFAULT NULL COMMENT '执行结果: success/failed/skipped',
    `message`       VARCHAR(1000) DEFAULT NULL COMMENT '执行消息',
    `execute_time`  DATETIME     DEFAULT NULL COMMENT '执行时间',
    `created_time`  DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '记录时间',
    PRIMARY KEY (`id`),
    KEY `idx_scene_id` (`scene_id`),
    KEY `idx_execute_time` (`execute_time`)
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4 COMMENT = '场景执行日志表';
