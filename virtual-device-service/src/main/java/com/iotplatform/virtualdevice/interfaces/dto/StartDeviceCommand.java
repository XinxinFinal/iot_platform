package com.iotplatform.virtualdevice.interfaces.dto;

import lombok.Data;

/**
 * 启动虚拟设备请求
 * 支持两种格式：
 * 1. 分离格式：{"token": "xxx", "sign": "yyy"}
 * 2. 嵌套格式：{"token": {"token": "xxx", "sign": "yyy"}}
 */
@Data
public class StartDeviceCommand {

    /** 配网Token（可能是嵌套对象） */
    private Object token;

    /** 签名（分离格式时使用） */
    private String sign;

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
        // 嵌套对象格式：{"token": {...}}
        if (token instanceof ProvisionTokenVO) {
            return ((ProvisionTokenVO) token).getToken();
        }
        if (token instanceof java.util.Map) {
            @SuppressWarnings("unchecked")
            java.util.Map<String, Object> map = (java.util.Map<String, Object>) token;
            Object t = map.get("token");
            return t != null ? t.toString() : null;
        }
        return token.toString();
    }

    /**
     * 获取Sign值
     */
    public String getSignValue() {
        if (sign != null) {
            return sign;
        }
        // 嵌套对象格式：{"token": {...}}
        if (token instanceof ProvisionTokenVO) {
            return ((ProvisionTokenVO) token).getSign();
        }
        if (token instanceof java.util.Map) {
            @SuppressWarnings("unchecked")
            java.util.Map<String, Object> map = (java.util.Map<String, Object>) token;
            Object s = map.get("sign");
            return s != null ? s.toString() : null;
        }
        return null;
    }
}