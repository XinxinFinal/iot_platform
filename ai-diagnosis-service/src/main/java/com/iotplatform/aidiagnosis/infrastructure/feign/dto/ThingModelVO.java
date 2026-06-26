package com.iotplatform.aidiagnosis.infrastructure.feign.dto;

import lombok.Data;

/**
 * 物模型功能点（来自 device-service）
 *
 * @author IoT Platform
 */
@Data
public class ThingModelVO {

    private String identifier;
    private String name;
    private String dataType;
    private String unit;
    private String enumValues;
    private String dataTransferType;
}
