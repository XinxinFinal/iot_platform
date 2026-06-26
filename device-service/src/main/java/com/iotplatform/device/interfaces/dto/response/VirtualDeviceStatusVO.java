package com.iotplatform.device.interfaces.dto.response;

import lombok.Data;

import java.time.LocalDateTime;
import java.util.Map;

/**
 * 虚拟设备运行状态VO
 */
@Data
public class VirtualDeviceStatusVO {

    /** 设备ID */
    private String deviceId;

    /** 设备编码 */
    private String deviceCode;

    /** 设备状态：ONLINE/OFFLINE/INACTIVE */
    private String status;

    /** 是否虚拟设备 */
    private Boolean isVirtual;

    /** 是否运行中 */
    private Boolean isRunning;

    /** 当前属性值 */
    private Map<String, Object> properties;

    /** 最后上报时间 */
    private LocalDateTime lastReportAt;

    /** 产品ID */
    private String productId;

    /** 产品名称 */
    private String productName;
}
