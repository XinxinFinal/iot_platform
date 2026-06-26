package com.iotplatform.device.domain.enums;

/**
 * Topic类型枚举
 */
public enum TopicType {

    PROPERTY_UP("属性上报"),
    PROPERTY_DOWN("属性下发"),
    COMMAND_UP("命令上行"),
    COMMAND_DOWN("命令下行"),
    SHADOW_UPDATE("影子更新"),
    THING_MODEL_PUSH("物模型推送");

    private final String name;

    TopicType(String name) {
        this.name = name;
    }

    public String getName() {
        return name;
    }
}