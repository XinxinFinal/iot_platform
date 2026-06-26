package com.iotplatform.aidiagnosis.infrastructure.feign.dto;

import lombok.Data;

import java.time.LocalDateTime;

/**
 * 设备运行数据（来自 data-collection-service）
 *
 * @author IoT Platform
 */
@Data
public class DeviceDataResponse {

    private String id;
    private String deviceId;
    private String deviceCode;
    private String productId;
    private Long tenantId;
    private String dataType;
    private String dataValue;
    private String unit;
    private LocalDateTime eventTime;
    private LocalDateTime createTime;
}
