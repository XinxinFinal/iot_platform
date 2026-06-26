package com.iotplatform.ruleengine.domain.entity;

import lombok.Data;

import java.util.Map;

/**
 * 场景执行动作（THEN）值对象
 *
 * @author IoT Platform
 */
@Data
public class SceneAction {

    /** 动作类型：DEVICE_CONTROL(控制设备) / NOTIFY(通知) / ALARM(告警) / DELAY(延时) / SCENE(触发场景) */
    private String type;

    /** 目标设备ID（DEVICE_CONTROL 用） */
    private String deviceId;

    /** 下发子类型：PROPERTY(属性设置) / SERVICE(服务调用)（DEVICE_CONTROL 用） */
    private String commandType;

    /** 物模型标识符（DEVICE_CONTROL 用） */
    private String identifier;

    /** 下发值（DEVICE_CONTROL + PROPERTY 用） */
    private Object value;

    /** 服务入参（DEVICE_CONTROL + SERVICE 用） */
    private Map<String, Object> params;

    /** 延时秒数（DELAY 用） */
    private Integer delaySeconds;

    /** 扩展配置（NOTIFY/ALARM/SCENE 用，JSON） */
    private Map<String, Object> config;

    /** 执行顺序（从 1 开始） */
    private Integer order;

    // ===== 以下为前端展示用字段（仅透传，不参与执行） =====
    /** 设备名称 */
    private String deviceName;
    /** 功能点名称 */
    private String identifierName;
    /** 单位 */
    private String unit;
}
