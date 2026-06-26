package com.iotplatform.device.interfaces.dto.request;

import lombok.Data;

/**
 * 更新设备分组请求
 */
@Data
public class UpdateDeviceGroupCommand {

    private String id;

    /** 分组名称 */
    private String groupName;

    /** 父分组ID */
    private String parentId;

    /** 排序 */
    private Integer sortOrder;

    /** 分组描述 */
    private String description;
}