package com.iotplatform.framework.common.message;

import lombok.Data;

import java.util.Map;

/**
 * 属性上报消息的 params 部分
 * method: property.post
 *
 * params 是一个 Map，key 为属性标识符(identifier)，value 为属性值
 * 例如: {"temperature": 25.6, "humidity": 60.2}
 */
@Data
public class PropertyPostParams {

    /** 属性键值对: identifier -> value */
    private Map<String, Object> properties;

    public PropertyPostParams() {
    }

    public PropertyPostParams(Map<String, Object> properties) {
        this.properties = properties;
    }

    /**
     * 便捷构造方法:直接传入 Map
     */
    public static PropertyPostParams of(Map<String, Object> properties) {
        return new PropertyPostParams(properties);
    }
}
