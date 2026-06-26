package com.iotplatform.framework.common.constant;

/**
 * Redis Key 常量定义
 *
 * @author IoT Platform
 * @date 2026-04-29
 */
public interface RedisKeyConstant {

    // ─────────────────────────────────────────────────────────────
    // 用户认证相关 Key
    // ─────────────────────────────────────────────────────────────

    /** 用户Token Key */
    String USER_TOKEN = "auth:token:";

    /** 用户信息缓存 Key */
    String USER_INFO = "auth:user:";

    /** 用户菜单权限 Key */
    String USER_MENUS = "auth:user:menus:";

    /** 用户角色权限 Key */
    String USER_PERMISSIONS = "auth:user:permissions:";

    /** 用户登录失败次数 Key */
    String LOGIN_FAIL_COUNT = "auth:login:fail:";

    // ─────────────────────────────────────────────────────────────
    // 设备相关 Key
    // ─────────────────────────────────────────────────────────────

    /** 设备影子 Key */
    String DEVICE_SHADOW = "device:shadow:";

    /** 设备在线状态 Key */
    String DEVICE_ONLINE = "device:online:";

    /** 设备心跳 Key */
    String DEVICE_HEARTBEAT = "device:heartbeat:";

    // ─────────────────────────────────────────────────────────────
    // 租户相关 Key
    // ─────────────────────────────────────────────────────────────

    /** 租户配置 Key */
    String TENANT_CONFIG = "tenant:config:";

    /** 租户配额 Key */
    String TENANT_QUOTA = "tenant:quota:";

    // ─────────────────────────────────────────────────────────────
    // 通用缓存 Key
    // ─────────────────────────────────────────────────────────────

    /** 数据字典 Key */
    String DICT = "system:dict:";

    /** 系统配置 Key */
    String SYS_CONFIG = "system:config:";

    /** 解析脚本缓存 Key */
    String PARSE_SCRIPT = "parser:script:";

    /**
     * 拼接完整Key
     */
    static String getKey(String prefix, String key) {
        return prefix + key;
    }

    /**
     * Token Key
     */
    static String getTokenKey(String token) {
        return USER_TOKEN + token;
    }

    /**
     * 用户信息 Key
     */
    static String getUserInfoKey(String userId) {
        return USER_INFO + userId;
    }

    /**
     * 设备影子 Key
     */
    static String getDeviceShadowKey(String deviceId) {
        return DEVICE_SHADOW + deviceId;
    }
}