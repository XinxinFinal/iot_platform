package com.iotplatform.virtualdevice.interfaces.dto;

import lombok.Data;

import java.time.LocalDateTime;

/**
 * 配网Token响应
 */
@Data
public class ProvisionTokenResponse {

    /** Token */
    private String token;

    /** 签名 */
    private String sign;

    /** 设备ID */
    private String deviceId;

    /** 产品ID */
    private String productId;

    /** 有效期（秒） */
    private Integer expiresIn;

    /** 过期时间 */
    private LocalDateTime expiresAt;
}