package com.iotplatform.device.interfaces.dto.request;

import lombok.Data;

import java.util.Map;

/**
 * 设备下发指令请求
 * <p>
 * 平台 → 设备的控制指令，真实设备与虚拟设备通用（同一 MQTT broker / 下发 Topic）。
 *
 * @author IoT Platform
 */
@Data
public class DeviceCommandRequest {

    /** 下发类型：PROPERTY=属性设置(property.set)，SERVICE=服务调用(command.invoke) */
    private String type;

    /** 物模型标识符（属性 identifier 或服务 identifier） */
    private String identifier;

    /** 属性值（type=PROPERTY 时使用） */
    private Object value;

    /** 服务入参（type=SERVICE 时使用） */
    private Map<String, Object> params;
}
