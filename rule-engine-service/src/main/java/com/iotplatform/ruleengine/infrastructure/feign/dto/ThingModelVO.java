package com.iotplatform.ruleengine.infrastructure.feign.dto;

import lombok.Data;

/**
 * 物模型功能点（来自 device-service，AI 接地清单用）
 *
 * @author IoT Platform
 */
@Data
public class ThingModelVO {

    private String identifier;
    private String name;
    /** 数据类型: int/float/bool/enum/text 等 */
    private String dataType;
    private String unit;
    /** 枚举候选(JSON字符串)，dataType=enum 时有意义 */
    private String enumValues;
    /** 读写方向: BOTH/UP_ONLY/DOWN_ONLY */
    private String dataTransferType;
}
