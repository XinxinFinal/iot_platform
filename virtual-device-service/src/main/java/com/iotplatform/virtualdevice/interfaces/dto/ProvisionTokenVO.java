package com.iotplatform.virtualdevice.interfaces.dto;

import lombok.Data;

/**
 * 配网Token响应VO（调试模式）
 */
@Data
public class ProvisionTokenVO {

    /** Token */
    private String token;

    /** 签名 */
    private String sign;
}