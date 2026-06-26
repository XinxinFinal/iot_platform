package com.iotplatform.datacollection.interfaces.dto;

import lombok.Data;

import java.util.Map;

/**
 * 设备属性上报消息（Kafka Topic: iot.device.attr.report，Go 接入层生产）
 *
 * @author IoT Platform
 */
@Data
public class AttrReportMessage {

    /** 设备ID */
    private String deviceId;

    /** 设备上报时间，毫秒时间戳 */
    private Long timestamp;

    /** 属性标识符（批量上报时为空） */
    private String identifier;

    /** 属性键值对：key=物模型 identifier，value=属性值 */
    private Map<String, Object> data;

    /** 数据质量：GOOD/BAD/UNCERTAIN */
    private String quality;
}
