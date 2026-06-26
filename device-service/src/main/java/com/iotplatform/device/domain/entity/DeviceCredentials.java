package com.iotplatform.device.domain.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;

import java.time.LocalDateTime;

/**
 * 设备凭证实体
 *
 * @author IoT Platform
 * @date 2026-05-22
 */
@Data
@TableName("device_credentials")
public class DeviceCredentials {

    /** 凭证ID */
    @TableId(type = IdType.ASSIGN_ID)
    private String id;

    /** 设备ID */
    private String deviceId;

    /** 产品ID */
    private String productId;

    /** 租户ID */
    private Long tenantId;

    /** MQTT用户名 */
    private String mqttUsername;

    /** MQTT密码（加密存储） */
    private String mqttPassword;

    /** MQTT ClientID */
    private String mqttClientId;

    /** 分配的集群ID */
    private String clusterId;

    /** 主题配置（JSON） */
    private String topicsConfig;

    /** 过期时间 */
    private LocalDateTime expiresAt;

    /** 状态：0未激活 1激活 2过期 3撤销 4风控 */
    private Integer status = 1;

    /** 签名密钥 */
    private String signKey;

    /** 加密密钥 */
    private String encryptKey;

    /** 首次使用时间 */
    private LocalDateTime firstUsedAt;

    /** 最后使用时间 */
    private LocalDateTime lastUsedAt;

    /** 使用次数 */
    private Integer useCount = 0;

    /** 创建时间 */
    @TableField(fill = FieldFill.INSERT)
    private LocalDateTime createdAt;

    /** 更新时间 */
    @TableField(fill = FieldFill.INSERT_UPDATE)
    private LocalDateTime updatedAt;

    /** 状态常量 */
    public static final int STATUS_INACTIVE = 0;
    public static final int STATUS_ACTIVE = 1;
    public static final int STATUS_EXPIRED = 2;
    public static final int STATUS_REVOKED = 3;
    public static final int STATUS_RISK = 4;
}