-- MQTT集群配置表
-- 用于管理多个MQTT Broker集群，支持负载均衡和高可用

CREATE TABLE IF NOT EXISTS mqtt_cluster_config (
    id              VARCHAR(32) PRIMARY KEY COMMENT '集群ID',
    name            VARCHAR(64) NOT NULL COMMENT '集群名称',
    region          VARCHAR(32) COMMENT '区域',
    priority        INT DEFAULT 1 COMMENT '优先级(1-100,越小越高)',

    -- 连接信息
    broker_host     VARCHAR(128) NOT NULL COMMENT 'MQTT Broker地址',
    broker_port     INT NOT NULL DEFAULT 1883 COMMENT 'MQTT端口',
    ws_port         INT DEFAULT 8083 COMMENT 'WebSocket端口',
    tls_port        INT DEFAULT 8883 COMMENT 'TLS端口',

    -- 认证信息
    auth_username   VARCHAR(64) COMMENT '认证用户名',
    auth_password   VARCHAR(128) COMMENT '认证密码(加密)',

    -- 限制
    max_connections INT DEFAULT 100000 COMMENT '最大连接数',
    max_topic_depth INT DEFAULT 10 COMMENT '最大主题深度',

    -- 负载均衡
    load_weight     INT DEFAULT 1 COMMENT '负载权重',
    current_load     INT DEFAULT 0 COMMENT '当前负载',

    -- 状态
    status          TINYINT DEFAULT 1 COMMENT '0维护 1正常 2异常',
    health_check_url VARCHAR(256) COMMENT '健康检查URL',

    tenant_id       BIGINT COMMENT '租户ID(NULL表示公共)',

    created_at      DATETIME DEFAULT CURRENT_TIMESTAMP,
    updated_at      DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    deleted         TINYINT DEFAULT 0,

    INDEX idx_tenant_status (tenant_id, status),
    INDEX idx_priority (priority, status)
) COMMENT 'MQTT集群配置表';

-- 初始化默认MQTT集群配置
INSERT INTO mqtt_cluster_config (id, name, broker_host, broker_port, ws_port, tls_port, status, tenant_id)
VALUES ('mqtt_default', '默认MQTT集群', '119.91.126.196', 1883, 8083, 8883, 1, NULL);