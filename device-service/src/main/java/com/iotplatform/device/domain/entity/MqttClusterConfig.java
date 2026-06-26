package com.iotplatform.device.domain.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;

import java.time.LocalDateTime;

/**
 * MQTT集群配置实体
 *
 * @author IoT Platform
 * @date 2026-05-22
 */
@Data
@TableName("mqtt_cluster_config")
public class MqttClusterConfig {

    /** 配置ID */
    @TableId(type = IdType.ASSIGN_ID)
    private String id;

    /** 集群名称 */
    private String name;

    /** 区域 */
    private String region;

    /** 优先级（1-100，越小越高） */
    private Integer priority = 1;

    /** MQTT Broker地址 */
    private String brokerHost;

    /** MQTT端口 */
    private Integer brokerPort = 1883;

    /** WebSocket端口 */
    private Integer wsPort = 8083;

    /** TLS端口 */
    private Integer tlsPort = 8883;

    /** 认证用户名 */
    private String authUsername;

    /** 认证密码（加密存储） */
    private String authPassword;

    /** 最大连接数 */
    private Integer maxConnections = 100000;

    /** 最大主题深度 */
    private Integer maxTopicDepth = 10;

    /** 负载权重 */
    private Integer loadWeight = 1;

    /** 当前负载 */
    private Integer currentLoad = 0;

    /** 状态：0维护 1正常 2异常 */
    private Integer status = 1;

    /** 健康检查URL */
    private String healthCheckUrl;

    /** 租户ID（NULL表示公共） */
    private Long tenantId;

    /** 创建时间 */
    @TableField(fill = FieldFill.INSERT)
    private LocalDateTime createdAt;

    /** 更新时间 */
    @TableField(fill = FieldFill.INSERT_UPDATE)
    private LocalDateTime updatedAt;

    /** 删除标记 */
    @TableLogic
    private Integer deleted = 0;
}