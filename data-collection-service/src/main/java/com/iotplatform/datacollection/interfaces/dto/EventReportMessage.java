package com.iotplatform.datacollection.interfaces.dto;

import lombok.Data;

import java.util.Map;

/**
 * 设备事件上报消息（Kafka Topic: iot.device.event.report，Go 接入层生产）
 *
 * @author IoT Platform
 */
@Data
public class EventReportMessage {

    /** 设备ID */
    private String deviceId;

    /** 事件时间，毫秒时间戳 */
    private Long timestamp;

    /** 事件标识符 */
    private String eventId;

    /** 事件名称（Go 侧当前为空，由 Java 侧按物模型补全） */
    private String eventName;

    /** 事件类型：INFO/WARNING/ERROR（当前固定 INFO） */
    private String eventType;

    /** 严重级别：LOW/MEDIUM/HIGH/CRITICAL（当前为空） */
    private String severity;

    /** 事件描述 */
    private String message;

    /** 事件参数 */
    private Map<String, Object> params;
}
