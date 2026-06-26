package com.iotplatform.device.domain.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;

import java.io.Serial;
import java.io.Serializable;
import java.time.LocalDateTime;

/**
 * 物模型标准功能模板
 */
@Data
@TableName("thing_model_template")
public class ThingModelTemplate implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;

    /** 模板ID */
    @TableId(type = IdType.ASSIGN_ID)
    private String id;

    /** 分类：传感器/开关/通用/告警 */
    private String category;

    /** 模板名称 */
    private String name;

    /** 标识符 */
    private String identifier;

    /** 数据类型：int/float/string/bool */
    private String dataType;

    /** 物模型类型：PROPERTY/SERVICE/EVENT */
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

    /** 创建时间 */
    @TableField(fill = FieldFill.INSERT)
    private LocalDateTime createdTime;
}
