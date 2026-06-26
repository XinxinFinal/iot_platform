-- 设备影子表
CREATE TABLE IF NOT EXISTS device_shadow (
    id              VARCHAR(64)      NOT NULL COMMENT '影子ID',
    device_id       VARCHAR(64)      NOT NULL COMMENT '设备ID',
    desired         TEXT             COMMENT '期望值（JSON）',
    reported        TEXT             COMMENT '报告值（JSON）',
    version         BIGINT           DEFAULT 1 COMMENT '版本号',
    created_time    DATETIME         DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    updated_time    DATETIME         DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    deleted         TINYINT          DEFAULT 0 COMMENT '删除标记',
    PRIMARY KEY (id),
    UNIQUE KEY uk_device_id (device_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='设备影子表';
