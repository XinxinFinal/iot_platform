package com.iotplatform.virtualdevice.interfaces.dto;

import lombok.Data;

/**
 * 设备消息记录
 * 记录虚拟设备收发的消息，用于前端调试页面展示
 */
@Data
public class DeviceMessageRecord {

    /** 设备ID */
    private String deviceId;

    /** 消息方向：UP=上行(设备→平台), DOWN=下行(平台→设备) */
    private String direction;

    /** 主题 */
    private String topic;

    /** 消息类型(IoTMessage.method)，如 thing.model.push / property.post */
    private String method;

    /** 消息内容(原始 payload) */
    private String payload;

    /** 时间戳(毫秒) */
    private Long timestamp;

    public DeviceMessageRecord() {
    }

    public DeviceMessageRecord(String deviceId, String direction, String topic, String method, String payload, Long timestamp) {
        this.deviceId = deviceId;
        this.direction = direction;
        this.topic = topic;
        this.method = method;
        this.payload = payload;
        this.timestamp = timestamp;
    }
}
