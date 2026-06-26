package com.iotplatform.framework.common.message;

import com.fasterxml.jackson.annotation.JsonInclude;
import lombok.Data;

import java.util.UUID;

/**
 * IoT 平台统一消息体
 * 用于平台与设备之间的所有 MQTT 消息通信(上行/下行)
 *
 * @param <T> params 的具体类型,根据 method 不同而不同
 */
@Data
@JsonInclude(JsonInclude.Include.NON_NULL)
public class IoTMessage<T> {

    /** 消息ID(UUID),用于消息追踪和关联 */
    private String id;

    /** 协议版本 */
    private String version = "1.0";

    /** 消息时间戳(毫秒) */
    private Long timestamp;

    /** 消息类型/方法名 */
    private String method;

    /** 响应码(仅响应消息使用,200=成功) */
    private Integer code;

    /** 响应消息(仅响应消息使用) */
    private String message;

    /** 业务数据,根据 method 不同而不同 */
    private T params;

    /**
     * 创建请求消息(平台下发 / 设备上报)
     */
    public static <T> IoTMessage<T> request(String method, T params) {
        IoTMessage<T> msg = new IoTMessage<>();
        msg.setId(UUID.randomUUID().toString());
        msg.setTimestamp(System.currentTimeMillis());
        msg.setMethod(method);
        msg.setParams(params);
        return msg;
    }

    /**
     * 创建响应消息(设备响应平台命令)
     */
    public static <T> IoTMessage<T> response(String id, Integer code, String message, T params) {
        IoTMessage<T> msg = new IoTMessage<>();
        msg.setId(id); // 使用请求的 id
        msg.setTimestamp(System.currentTimeMillis());
        msg.setCode(code);
        msg.setMessage(message);
        msg.setParams(params);
        return msg;
    }

    /**
     * 创建成功响应
     */
    public static <T> IoTMessage<T> success(String id, T params) {
        return response(id, 200, "success", params);
    }

    /**
     * 创建失败响应
     */
    public static <T> IoTMessage<T> error(String id, Integer code, String message) {
        return response(id, code, message, null);
    }
}
