package com.iotplatform.virtualdevice.infrastructure.protocol.dto;

import lombok.Data;

/**
 * 属性上报消息（按 iot_core codec.go 格式）
 */
@Data
public class AttrReportMessage {

    /** 设备ID */
    private String deviceId;

    /** 时间戳 */
    private Long timestamp;

    /** 属性标识符 */
    private String identifier;

    /** 属性数据 */
    private Object data;

    /** 数据质量：GOOD/BAD/UNCERTAIN */
    private String quality;
}