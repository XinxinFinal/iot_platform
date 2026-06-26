package com.iotplatform.ruleengine.domain.entity;

import lombok.Data;

/**
 * 场景生效条件（WHILE / 生效时间段）值对象
 *
 * @author IoT Platform
 */
@Data
public class SceneCondition {

    /** 条件类型：DEVICE_STATUS(设备状态) / TIME_RANGE(生效时间段) */
    private String type;

    /** 设备ID（DEVICE_STATUS 用） */
    private String deviceId;

    /** 物模型标识符（DEVICE_STATUS 用） */
    private String identifier;

    /** 操作符：== != > >= < <=（DEVICE_STATUS 用） */
    private String operator;

    /** 比较值（DEVICE_STATUS 用） */
    private Object value;

    /** 生效开始时间 HH:mm（TIME_RANGE 用，Phase 3） */
    private String timeStart;

    /** 生效结束时间 HH:mm（TIME_RANGE 用，Phase 3） */
    private String timeEnd;

    /** 重复星期 1-7，逗号分隔（TIME_RANGE 用，Phase 3） */
    private String weekDays;

    // ===== 以下为前端展示用字段（仅透传，不参与执行） =====
    /** 设备名称 */
    private String deviceName;
    /** 功能点名称 */
    private String identifierName;
    /** 单位 */
    private String unit;
}
