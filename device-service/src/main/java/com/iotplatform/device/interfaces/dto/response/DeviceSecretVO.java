package com.iotplatform.device.interfaces.dto.response;

import lombok.AllArgsConstructor;
import lombok.Data;

/**
 * 设备密钥VO（三要素 + broker信息，供虚拟设备模拟器使用）
 */
@Data
@AllArgsConstructor
public class DeviceSecretVO {

    private String productKey;
    private String deviceName;
    private String deviceSecret;

    /** MQTT Broker 地址 */
    private String brokerHost;
    /** MQTT Broker 端口 */
    private int brokerPort;
}
