package com.iotplatform.datacollection.interfaces.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

import java.time.LocalDateTime;

/**
 * 设备数据上传请求DTO
 *
 * @author IoT Platform
 * @date 2026-05-10
 */
@Data
public class DeviceDataRequest {

    /**
     * 设备ID
     */
    @NotBlank(message = "设备ID不能为空")
    private String deviceId;

    /**
     * 设备编码
     */
    private String deviceCode;

    /**
     * 产品ID
     */
    private String productId;

    /**
     * 租户ID
     */
    private Long tenantId;

    /**
     * 数据类型（温度/湿度/电流等）
     */
    @NotBlank(message = "数据类型不能为空")
    private String dataType;

    /**
     * 数据值
     */
    @NotBlank(message = "数据值不能为空")
    private String dataValue;

    /**
     * 单位
     */
    private String unit;

    /**
     * 数据时间（设备端产生的时间）
     */
    private LocalDateTime eventTime;
}