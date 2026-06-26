package com.iotplatform.device.interfaces.dto.request;

import jakarta.validation.constraints.NotBlank;
import lombok.Data;

/**
 * 创建设备品类请求
 */
@Data
public class CreateProductCategoryCommand {

    @NotBlank(message = "品类编码不能为空")
    private String categoryCode;

    @NotBlank(message = "品类名称不能为空")
    private String categoryName;

    /** 父品类ID */
    private String parentId;

    /** 品类描述 */
    private String description;

    /** 图标URL */
    private String iconUrl;
}