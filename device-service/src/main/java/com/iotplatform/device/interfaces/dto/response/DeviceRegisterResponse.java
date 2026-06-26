package com.iotplatform.device.interfaces.dto.response;

import lombok.AllArgsConstructor;
import lombok.Data;

/**
 * 一型一密动态注册响应（下发 DeviceSecret）
 */
@Data
@AllArgsConstructor
public class DeviceRegisterResponse {

    private String productKey;

    private String deviceName;

    /** 下发的设备密钥 */
    private String deviceSecret;
}
