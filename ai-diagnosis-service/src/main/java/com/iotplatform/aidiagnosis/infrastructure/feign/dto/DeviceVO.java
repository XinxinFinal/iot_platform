package com.iotplatform.aidiagnosis.infrastructure.feign.dto;

import lombok.Data;

/**
 * 设备信息（来自 device-service）
 *
 * @author IoT Platform
 */
@Data
public class DeviceVO {

    private String id;
    private String deviceName;
    private String deviceCode;
    private String sn;
    private String productId;
    private Long tenantId;
    private String status;
    private String deviceType;
    private String protocol;
    private String lastOnlineTime;
    private String description;
    private Boolean isVirtual;
}
