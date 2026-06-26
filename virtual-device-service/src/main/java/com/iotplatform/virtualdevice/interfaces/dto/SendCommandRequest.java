package com.iotplatform.virtualdevice.interfaces.dto;

import lombok.Data;

/**
 * 手动下发指令请求（调试用）
 * 平台侧按物模型向虚拟设备下发属性或服务调用
 */
@Data
public class SendCommandRequest {

    /** 下发类型：PROPERTY 属性下发 / SERVICE 服务调用 */
    private String type;

    /** 物模型标识符 */
    private String identifier;

    /** 属性下发的值（type=PROPERTY 时使用） */
    private Object value;

    /** 服务调用参数（type=SERVICE 时使用，自由JSON对象） */
    private Object params;
}
