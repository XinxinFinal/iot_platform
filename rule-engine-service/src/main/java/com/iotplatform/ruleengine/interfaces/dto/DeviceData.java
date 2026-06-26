package com.iotplatform.ruleengine.interfaces.dto;

import lombok.Data;

import java.time.LocalDateTime;

/**
 * 设备数据DTO（用于接收Kafka消息）
 *
 * @author IoT Platform
 * @date 2026-05-10
 */
@Data
public class DeviceData {

    /**
     * 主键ID
     */
    private String id;

    /**
     * 设备ID
     */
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
    private String dataType;

    /**
     * 数据值
     */
    private String dataValue;

    /**
     * 单位
     */
    private String unit;

    /**
     * 数据时间（设备端产生的时间）
     */
    private LocalDateTime eventTime;

    /**
     * 创建时间（服务器接收时间）
     */
    private LocalDateTime createTime;
}