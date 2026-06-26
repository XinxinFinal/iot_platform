package com.iotplatform.device.interfaces.dto.response;

import lombok.Data;

/**
 * 产品响应VO
 */
@Data
public class ProductVO {

    private String id;

    private String productCode;

    private String productName;

    private Long tenantId;

    private String categoryId;

    /** 品类名称（非数据库字段） */
    private String categoryName;

    /** 型号 */
    private String model;

    /** 通讯协议 */
    private String protocol;

    /** 配网方式 */
    private String networkMode;

    /** 产品图片URL */
    private String imageUrl;

    private String description;

    private String status;

    private String createdTime;
}