package com.iotplatform.device.interfaces.dto.request;

import com.iotplatform.device.domain.validator.EnumValues;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.Data;

/**
 * 创建物模型请求
 */
@Data
public class CreateThingModelCommand {

    @NotBlank(message = "标识符不能为空")
    @Size(max = 64, message = "标识符不能超过64个字符")
    private String identifier;

    @NotBlank(message = "名称不能为空")
    @Size(max = 128, message = "名称不能超过128个字符")
    private String name;

    @NotBlank(message = "数据类型不能为空")
    private String dataType;

    @NotBlank(message = "类型不能为空")
    private String type;

    /** 单位 */
    @Size(max = 20, message = "单位不能超过20个字符")
    private String unit;

    /** 最小值 */
    private Double min;

    /** 最大值 */
    private Double max;

    /** 步长 */
    private Double step;

    /** 默认值 */
    @Size(max = 128, message = "默认值不能超过128个字符")
    private String defaultValue;

    /** 描述 */
    @Size(max = 500, message = "描述不能超过500个字符")
    private String description;

    /** 是否故障事件（仅事件类型使用） */
    private Boolean isFault;

    /**
     * 枚举值（JSON格式）
     * 格式：[{"label":"开启","value":1},{"label":"关闭","value":0}]
     */
    @EnumValues(message = "枚举值格式错误，应为JSON数组格式，例如：[{\"label\":\"开启\",\"value\":1}]")
    private String enumValues;

    /** 数据传输类型：BOTH可下发可上报、UP_ONLY只可上报、DOWN_ONLY只下发 */
    @Size(max = 20, message = "数据传输类型不能超过20个字符")
    private String dataTransferType;

    /** 上报策略：ON_CHANGE变化上报、PERIOD定时上报、URGENT实时上报 */
    @Size(max = 20, message = "上报策略不能超过20个字符")
    private String reportStrategy;

    /** 上报间隔（秒） */
    @Min(value = 0, message = "上报间隔不能为负数")
    private Integer reportInterval;

    /** 备注 */
    @Size(max = 255, message = "备注不能超过255个字符")
    private String remark;
}
