package com.iotplatform.virtualdevice.interfaces.dto;

import lombok.Data;

/**
 * 设备激活请求
 */
@Data
public class ActivateCommand {

    /** 配网Token */
    private String token;

    /** 签名 */
    private String sign;
}