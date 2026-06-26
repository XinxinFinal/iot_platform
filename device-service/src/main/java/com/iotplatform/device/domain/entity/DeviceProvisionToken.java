package com.iotplatform.device.domain.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;

import java.time.LocalDateTime;

/**
 * 配网Token实体
 *
 * @author IoT Platform
 * @date 2026-05-22
 */
@Data
@TableName("device_provision_token")
public class DeviceProvisionToken {

    /** Token */
    @TableId(type = IdType.ASSIGN_ID)
    private String token;

    /** 设备ID */
    private String deviceId;

    /** 产品ID */
    private String productId;

    /** 租户ID */
    private Long tenantId;

    /** 授权用户ID */
    private Long userId;

    /** 签名（HMAC-SHA256） */
    private String sign;

    /** 过期时间 */
    private LocalDateTime expiresAt;

    /** 状态：0未使用 1已使用 2已过期 3已撤销 */
    private Integer status = STATUS_UNUSED;

    /** 使用时间 */
    private LocalDateTime usedAt;

    /** 创建时间 */
    @TableField(fill = FieldFill.INSERT)
    private LocalDateTime createdAt;

    /** 状态常量 */
    public static final int STATUS_UNUSED = 0;
    public static final int STATUS_USED = 1;
    public static final int STATUS_EXPIRED = 2;
    public static final int STATUS_REVOKED = 3;
}