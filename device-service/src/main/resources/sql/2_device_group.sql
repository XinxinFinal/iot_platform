-- 设备分组表
CREATE TABLE IF NOT EXISTS device_group (
    id              VARCHAR(64)      NOT NULL COMMENT '分组ID',
    group_name      VARCHAR(128)     NOT NULL COMMENT '分组名称',
    group_code      VARCHAR(64)      NOT NULL COMMENT '分组编码',
    parent_id       VARCHAR(64)       COMMENT '父分组ID',
    tenant_id       BIGINT           DEFAULT 1 COMMENT '租户ID',
    sort_order      INT              DEFAULT 0 COMMENT '排序',
    description     VARCHAR(255)      COMMENT '分组描述',
    created_time    DATETIME         DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    updated_time    DATETIME         DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    deleted         TINYINT          DEFAULT 0 COMMENT '删除标记',
    PRIMARY KEY (id),
    UNIQUE KEY uk_group_code (group_code),
    INDEX idx_parent_id (parent_id),
    INDEX idx_tenant_id (tenant_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='设备分组表';
