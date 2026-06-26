package com.iotplatform.framework.common.message;

/**
 * IoT 消息类型常量
 * 定义平台与设备之间的消息 method 字段取值
 */
public class IoTMessageMethod {

    // ========== 物模型相关 ==========
    /** 物模型下发(平台→设备) */
    public static final String THING_MODEL_PUSH = "thing.model.push";

    // ========== 属性相关 ==========
    /** 属性上报(设备→平台) */
    public static final String PROPERTY_POST = "property.post";

    /** 属性设置(平台→设备) */
    public static final String PROPERTY_SET = "property.set";

    /** 属性设置响应(设备→平台) */
    public static final String PROPERTY_SET_RESPONSE = "property.set.response";

    // ========== 命令相关 ==========
    /** 命令下发(平台→设备) */
    public static final String COMMAND_INVOKE = "command.invoke";

    /** 命令响应(设备→平台) */
    public static final String COMMAND_RESPONSE = "command.response";

    // ========== 事件相关 ==========
    /** 事件上报(设备→平台) */
    public static final String EVENT_POST = "event.post";

    // ========== 影子相关 ==========
    /** 影子更新(设备→平台) */
    public static final String SHADOW_UPDATE = "shadow.update";

    /** 影子下发(平台→设备) */
    public static final String SHADOW_GET = "shadow.get";

    private IoTMessageMethod() {
        // 工具类,禁止实例化
    }
}
