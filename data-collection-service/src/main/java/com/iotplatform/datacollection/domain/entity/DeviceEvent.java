package com.iotplatform.datacollection.domain.entity;

import lombok.Data;

import java.time.LocalDateTime;

/**
 * 设备事件实体（存储于时序数据库 device_event 表）
 *
 * @author IoT Platform
 */
@Data
public class DeviceEvent {

    /** 主键ID */
    private String id;

    /** 设备ID */
    private String deviceId;

    /** 事件标识符 */
    private String eventId;

    /** 事件名称 */
    private String eventName;

    /** 事件类型：INFO/WARNING/ERROR */
    private String eventType;

    /** 严重级别：LOW/MEDIUM/HIGH/CRITICAL */
    private String severity;

    /** 事件描述 */
    private String message;

    /** 事件参数（JSON 字符串） */
    private String params;

    /** 事件时间（设备端产生的时间） */
    private LocalDateTime eventTime;

    /** 创建时间（服务器接收时间） */
    private LocalDateTime createTime;
}
