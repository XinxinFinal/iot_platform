package com.iotplatform.virtualdevice.interfaces.dto;

import lombok.Data;

/**
 * 物模型DTO（从 device-service 获取）
 */
@Data
public class ThingModelDTO {

    /** 物模型ID */
    private String id;

    /** 产品ID */
    private String productId;

    /** 标识符（如 temperature、humidity） */
    private String identifier;

    /** 名称（如 温度、湿度） */
    private String name;

    /** 数据类型（int、float、string、bool） */
    private String dataType;

    /** 单位（如 ℃、%） */
    private String unit;

    /** 最小值 */
    private Double min;

    /** 最大值 */
    private Double max;

    /** 步长 */
    private Double step;

    /** 默认值 */
    private String defaultValue;

    /** 类型：PROPERTY/SERVICE/EVENT */
    private String type;

    /** 描述 */
    private String description;

    /** 数据传输类型：BOTH/UP_ONLY/DOWN_ONLY */
    private String dataTransferType;

    /** 枚举值（JSON格式，如：[{"label":"开启","value":1}]） */
    private String enumValues;
}