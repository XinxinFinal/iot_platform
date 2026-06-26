package com.iotplatform.device.interfaces.dto.response;

import lombok.Data;

/**
 * 物模型标准功能模板响应VO
 */
@Data
public class ThingModelTemplateVO {

    private String id;

    /** 分类：传感器/开关/通用/告警 */
    private String category;

    /** 模板名称 */
    private String name;

    /** 标识符 */
    private String identifier;

    /** 数据类型 */
    private String dataType;

    /** 物模型类型 */
    private String type;

    /** 单位 */
    private String unit;

    /** 最小值 */
    private Double minValue;

    /** 最大值 */
    private Double maxValue;

    /** 步长 */
    private Double step;

    /** 默认值 */
    private String defaultValue;

    /** 描述 */
    private String description;

    /** 是否故障事件 */
    private Boolean isFault;

    /** 排序 */
    private Integer sortOrder;
}
