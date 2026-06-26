package com.iotplatform.device.interfaces.dto.response;

import lombok.Data;

import java.time.LocalDateTime;

/**
 * 设备凭证响应
 *
 * @author IoT Platform
 * @date 2026-05-22
 */
@Data
public class CredentialsResponse {

    /** 凭证ID */
    private String credentialsId;

    /** 设备ID */
    private String deviceId;

    /** MQTT配置 */
    private MqttConfig mqtt;

    /** 主题配置 */
    private TopicConfig topics;

    /** 过期时间 */
    private LocalDateTime expiresAt;

    /** 最大重连次数 */
    private Integer maxReconnectAttempts = 10;

    /** 重连间隔（毫秒） */
    private Long reconnectIntervalMs = 1000L;

    /**
     * MQTT配置
     */
    @Data
    public static class MqttConfig {
        /** MQTT地址 */
        private String host;
        /** MQTT端口 */
        private Integer port;
        /** TLS端口 */
        private Integer tlsPort;
        /** 用户名 */
        private String username;
        /** 密码 */
        private String password;
        /** ClientID */
        private String clientId;
        /** 协议 */
        private String protocol;
    }

    /**
     * 主题配置
     */
    @Data
    public static class TopicConfig {
        /** 属性上报主题 */
        private String propertyUp;
        /** 属性下发主题 */
        private String propertyDown;
        /** 命令响应主题 */
        private String commandUp;
        /** 命令下发主题 */
        private String commandDown;
        /** 影子更新主题 */
        private String shadowUpdate;
    }
}