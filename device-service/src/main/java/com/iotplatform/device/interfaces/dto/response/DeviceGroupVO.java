package com.iotplatform.device.interfaces.dto.response;

import lombok.Data;

/**
 * 设备分组响应VO
 */
@Data
public class DeviceGroupVO {

    private String id;

    private String groupName;

    private String groupCode;

    private String parentId;

    private Long tenantId;

    private Integer sortOrder;

    private String description;

    private String createdTime;
}