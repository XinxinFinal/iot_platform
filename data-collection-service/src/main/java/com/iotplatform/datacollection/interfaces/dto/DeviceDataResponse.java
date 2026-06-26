package com.iotplatform.datacollection.interfaces.dto;

import lombok.Builder;
import lombok.Data;

import java.time.LocalDateTime;

/**
 * 设备数据响应DTO
 *
 * @author IoT Platform
 * @date 2026-05-10
 */
@Data
@Builder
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