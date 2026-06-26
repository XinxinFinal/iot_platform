package com.iotplatform.ruleengine.infrastructure.feign.dto;

import lombok.Data;

/**
 * 设备信息（来自 device-service，仅取接地所需字段）
 *
 * @author IoT Platform
 */
@Data
public class DeviceVO {

    private String id;
    private String deviceName;
    private String productId;
    private String productName;
}
