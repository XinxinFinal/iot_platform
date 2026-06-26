package com.iotplatform.aidiagnosis.infrastructure.feign.dto;

import lombok.Data;

import java.time.LocalDateTime;

/**
 * 设备事件（来自 data-collection-service）
 *
 * @author IoT Platform
 */
@Data
public class DeviceEventDTO {

    private String id;
    private String deviceId;
    private String deviceCode;
    private String productId;
    private String eventType;
    private String eventCode;
    private String eventName;
    private String severity;
    private String eventData;
    private LocalDateTime eventTime;
    private LocalDateTime createTime;
}
