package com.iotplatform.device.interfaces.dto.request;

import lombok.Data;

import java.util.Map;

/**
 * 设备激活请求
 *
 * <p>支持两种格式：
 * <ul>
 *   <li>分离格式：{"authKey":"xxx","token":"token值","sign":"xxx","timestamp":xxx}</li>
 *   <li>嵌套格式：{"authKey":"xxx","token":{"token":"token值","sign":"sign值"},"sign":"xxx","timestamp":xxx}</li>
 * </ul>
 */
@Data
public class ActivateRequest {

    /** 出厂authKey */
    private String authKey;

    /** 配网Token（支持String或嵌套对象） */
    private Object token;

    /** HMAC签名 */
    private String sign;

    /** 13位时间戳 */
    private Long timestamp;

    /**
     * 获取Token值
     */
    public String getTokenValue() {
        if (token == null) {
            return null;
        }
        if (token instanceof String) {
            return (String) token;
        }
        if (token instanceof Map) {
            @SuppressWarnings("unchecked")
            Map<String, Object> map = (Map<String, Object>) token;
            Object t = map.get("token");
            return t != null ? t.toString() : null;
        }
        return token.toString();
    }

    /**
     * 获取嵌套对象中的Sign值（如果有）
     */
    public String getNestedSign() {
        if (token instanceof Map) {
            @SuppressWarnings("unchecked")
            Map<String, Object> map = (Map<String, Object>) token;
            Object s = map.get("sign");
            return s != null ? s.toString() : null;
        }
        return null;
    }
}