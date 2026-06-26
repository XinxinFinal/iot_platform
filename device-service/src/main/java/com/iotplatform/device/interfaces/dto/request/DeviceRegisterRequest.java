package com.iotplatform.device.interfaces.dto.request;

import jakarta.validation.constraints.NotBlank;
import lombok.Data;

/**
 * 一型一密动态注册请求
 * 设备用 ProductSecret 签名 deviceName+productKey+random 申请 DeviceSecret
 */
@Data
public class DeviceRegisterRequest {

    @NotBlank(message = "ProductKey不能为空")
    private String productKey;

    @NotBlank(message = "DeviceName不能为空")
    private String deviceName;

    @NotBlank(message = "random不能为空")
    private String random;

    /** HMAC-SHA256(deviceName{}productKey{}random{}, ProductSecret) hex */
    @NotBlank(message = "签名不能为空")
    private String sign;
}
