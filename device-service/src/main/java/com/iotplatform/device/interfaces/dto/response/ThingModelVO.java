package com.iotplatform.device.interfaces.dto.response;

import lombok.Data;

/**
 * 物模型响应VO
 */
@Data
public class ThingModelVO {

    private String id;

    private String productId;

    private String identifier;

    private String name;

    private String dataType;

    private String unit;

    private Double min;

    private Double max;

    private Double step;

    private String defaultValue;

    /** 类型：PROPERTY/SERVICE/EVENT */
    private String type;

    /** 是否故障事件 */
    private Boolean isFault;

    /** 描述 */
    private String description;

    /** 枚举值 */
    private String enumValues;

    /** 数据传输类型 */
    private String dataTransferType;

    /** 上报策略 */
    private String reportStrategy;

    /** 上报间隔（秒） */
    private Integer reportInterval;

    /** 备注 */
    private String remark;

    private String createdTime;
}
