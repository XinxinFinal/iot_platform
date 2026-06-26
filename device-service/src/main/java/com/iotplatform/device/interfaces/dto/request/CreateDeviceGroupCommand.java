package com.iotplatform.device.interfaces.dto.request;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

/**
 * 创建设备分组请求
 */
@Data
public class CreateDeviceGroupCommand {

    @NotBlank(message = "分组名称不能为空")
    private String groupName;

    @NotBlank(message = "分组编码不能为空")
    private String groupCode;

    /** 父分组ID */
    private String parentId;

    @NotNull(message = "租户ID不能为空")
    private Long tenantId;

    /** 排序 */
    private Integer sortOrder;

    /** 分组描述 */
    private String description;
}