package com.iotplatform.device.interfaces.dto.request;

import lombok.Data;

/**
 * 设备分组查询请求
 */
@Data
public class DeviceGroupQuery {

    private Long tenantId;

    private String parentId;
}