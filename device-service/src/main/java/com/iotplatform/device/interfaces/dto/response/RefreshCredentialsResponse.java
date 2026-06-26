package com.iotplatform.device.interfaces.dto.response;

import lombok.Data;

/**
 * 凭证刷新响应
 *
 * @author IoT Platform
 * @date 2026-05-22
 */
@Data
public class RefreshCredentialsResponse {

    /** 新凭证ID */
    private String credentialsId;

    /** 新过期时间 */
    private String expiresAt;
}