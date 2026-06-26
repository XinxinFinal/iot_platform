package com.iotplatform.device.interfaces.dto.response;

import lombok.Data;

/**
 * 产品品类响应VO
 */
@Data
public class ProductCategoryVO {

    private String id;

    private String categoryCode;

    private String categoryName;

    private String parentId;

    private Integer level;

    private String description;

    private String iconUrl;

    private String createdTime;
}