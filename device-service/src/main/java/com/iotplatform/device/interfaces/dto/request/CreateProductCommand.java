package com.iotplatform.device.interfaces.dto.request;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.Data;

/**
 * 创建产品请求
 */
@Data
public class CreateProductCommand {

    /** 产品编码（自动生成，无需输入） */
    private String productCode;

    @NotBlank(message = "产品名称不能为空")
    @Size(max = 128, message = "产品名称不能超过128个字符")
    private String productName;

    @NotBlank(message = "产品品类不能为空")
    private String categoryId;

    /** 型号 */
    @Size(max = 128, message = "型号不能超过128个字符")
    private String model;

    /** 通讯协议 */
    @Size(max = 32, message = "通讯协议不能超过32个字符")
    private String protocol;

    /** 配网方式 */
    @Size(max = 32, message = "配网方式不能超过32个字符")
    private String networkMode;

    /** 产品图片URL */
    @Size(max = 500, message = "产品图片URL不能超过500个字符")
    private String imageUrl;

    /** 产品描述 */
    @Size(max = 500, message = "产品描述不能超过500个字符")
    private String description;
}