package com.iotplatform.device.domain.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;

import java.io.Serial;
import java.io.Serializable;
import java.time.LocalDateTime;

/**
 * 物模型实体（DP点）
 */
@Data
@TableName("thing_model")
public class ThingModel implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;

    /** 物模型ID */
    @TableId(type = IdType.ASSIGN_ID)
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

    /** 是否故障事件 */
    private Boolean isFault;

    /** 描述 */
    private String description;

    /** 枚举值（JSON格式，如：[{"label":"开启","value":1},{"label":"关闭","value":0}]） */
    private String enumValues;

    /** 数据传输类型：BOTH可下发可上报、UP_ONLY只可上报、DOWN_ONLY只下发 */
    private String dataTransferType;

    /** 上报策略：ON_CHANGE变化上报、PERIOD定时上报、URGENT实时上报 */
    private String reportStrategy;

    /** 上报间隔（秒），定时上报时使用 */
    private Integer reportInterval;

    /** 备注 */
    private String remark;

    /** 创建时间 */
    @TableField(fill = FieldFill.INSERT)
    private LocalDateTime createdTime;

    /** 更新时间 */
    @TableField(fill = FieldFill.INSERT_UPDATE)
    private LocalDateTime updatedTime;
}