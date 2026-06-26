package com.iotplatform.ruleengine.interfaces.dto;

import lombok.Data;

import java.util.Map;

/**
 * 设备属性上报消息（与 data-collection 的 iot.device.attr.report 主题对齐）
 *
 * @author IoT Platform
 */
@Data
public class AttrReportMessage {

    /** 设备ID */
    private String deviceId;

    /** 设备端时间戳（epoch millis） */
    private Long timestamp;

    /** 上报标识（可选） */
    private String identifier;

    /** 属性数据：标识符 → 值 */
    private Map<String, Object> data;

    /** 数据质量（可选） */
    private String quality;
}
