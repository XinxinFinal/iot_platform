package com.iotplatform.device.interfaces.dto.request;

import lombok.Data;

/**
 * 产品查询请求
 */
@Data
public class ProductQuery {

    private Long tenantId;

    private String categoryId;

    private String keyword;
}