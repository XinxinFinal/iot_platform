package com.iotplatform.ruleengine.domain.entity;

import lombok.Data;

/**
 * 场景触发条件（IF）值对象
 *
 * @author IoT Platform
 */
@Data
public class SceneTrigger {

    /** 触发类型：DEVICE_PROPERTY(设备属性) / DEVICE_EVENT(设备事件) / SCHEDULE(定时) / MANUAL(手动) */
    private String type;

    /** 设备ID */
    private String deviceId;

    /** 产品ID */
    private String productId;

    /** 物模型标识符（属性/事件 identifier） */
    private String identifier;

    /** 操作符：> >= < <= == != */
    private String operator;

    /** 比较值 */
    private Object value;

    // ===== 以下为前端展示用字段（仅透传，不参与执行） =====
    /** 设备名称 */
    private String deviceName;
    /** 功能点名称 */
    private String identifierName;
    /** 单位 */
    private String unit;
}
