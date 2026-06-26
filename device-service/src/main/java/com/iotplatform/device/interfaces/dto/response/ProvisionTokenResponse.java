package com.iotplatform.device.interfaces.dto.response;

import lombok.Data;

import java.time.LocalDateTime;

/**
 * 配网Token响应
 *
 * @author IoT Platform
 * @date 2026-05-22
 */
@Data
public class ProvisionTokenResponse {

    /** 配网Token */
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