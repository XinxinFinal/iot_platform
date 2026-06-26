package com.iotplatform.virtualdevice.interfaces.dto;

import lombok.Data;

/**
 * MQTT 鉴权参数预览 VO（模拟真实设备用三要素本地计算 MQTT 连接参数）。
 * 用于调试面板「计算鉴权参数」步骤，展示设备如何由三要素派生出 MQTT 三元组。
 */
@Data
public class ConnectParamsVO {

    /** 阿里三要素 - ProductKey */
    private String productKey;

    /** 阿里三要素 - DeviceName */
    private String deviceName;

    /** DeviceSecret（脱敏，仅展示后4位） */
    private String deviceSecretMasked;

    /** MQTT username = {deviceName}&{productKey} */
    private String username;

    /** MQTT clientId = {deviceId}|securemode=3,signmethod=hmacsha256,timestamp={ts}| */
    private String clientId;

    /** MQTT password = HMAC-SHA256(content, deviceSecret)（本次预览签名，timestamp 不同则不同） */
    private String password;

    /** 安全模式 */
    private String securemode;

    /** 签名算法 */
    private String signMethod;

    /** Broker 地址 */
    private String host;

    /** Broker 端口 */
    private Integer port;

    /** 属性上报 Topic */
    private String propertyUpTopic;

    /** 命令下行 Topic */
    private String commandDownTopic;
}
