package com.iotplatform.device.interfaces.dto.request;

import lombok.Data;

import java.time.LocalDateTime;
import java.util.Map;

/**
 * 虚拟设备状态上报请求
 */
@Data
public class VirtualDeviceStatusCommand {

    /** 设备状态：ONLINE/OFFLINE */
    private String status;

    /** 是否运行中 */
    private Boolean isRunning;

    /** 当前属性值 */
    private Map<String, Object> properties;

    /** 最后上报时间 */
    private LocalDateTime lastReportAt;
}
