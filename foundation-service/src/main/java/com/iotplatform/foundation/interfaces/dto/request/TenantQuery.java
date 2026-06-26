package com.iotplatform.foundation.interfaces.dto.request;

import lombok.Data;

@Data
public class TenantQuery {

    private String tenantName;

    private String tenantCode;

    private Integer status;
}