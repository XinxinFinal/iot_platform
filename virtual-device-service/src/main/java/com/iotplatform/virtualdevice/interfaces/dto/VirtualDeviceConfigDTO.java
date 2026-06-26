package com.iotplatform.virtualdevice.interfaces.dto;

import lombok.Data;

import java.util.Map;

/**
 * 虚拟设备配置DTO（从 device-service 获取）
 */
@Data
public class VirtualDeviceConfigDTO {

    /** 设备ID */
    private String deviceId;

    /** 设备编码 */
    private String deviceCode;

    /** 产品ID */
    private String productId;

    /** 租户ID */
    private Long tenantId;

    /** 协议类型：MQTT/COAP/HTTP/MODBUS */
    private String protocol;

    /** 云平台网关地址 */
    private String host;

    /** 端口 */
    private Integer port;

    /** 数据上报间隔（毫秒） */
    private Long intervalMs;

    /** 模拟策略：FIXED/RANDOM/SINE/STAIR */
    private String strategy;

    /** 各DP点配置（JSON） */
    private String configJson;
}