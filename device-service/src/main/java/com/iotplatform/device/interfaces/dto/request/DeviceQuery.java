package com.iotplatform.device.interfaces.dto.request;

import lombok.Data;

/**
 * 设备查询参数
 */
@Data
public class DeviceQuery {

    /** 产品ID */
    private String productId;

    /** 租户ID */
    private Long tenantId;

    /** 设备状态 */
    private String status;

    /** 设备名称（模糊查询） */
    private String deviceName;

    /** 页码 */
    private Integer current = 1;

    /** 每页大小 */
    private Integer size = 10;
}
