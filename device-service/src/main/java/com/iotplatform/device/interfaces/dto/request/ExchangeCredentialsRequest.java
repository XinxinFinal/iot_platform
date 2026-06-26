package com.iotplatform.device.interfaces.dto.request;

import lombok.Data;

/**
 * 换取凭证请求
 *
 * @author IoT Platform
 * @date 2026-05-22
 */
@Data
public class ExchangeCredentialsRequest {

    /** 配网Token */
    private String token;

    /** 签名 */
    private String sign;
}