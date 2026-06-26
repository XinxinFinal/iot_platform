package com.iotplatform.virtualdevice.interfaces.dto;

import lombok.Data;

import java.time.LocalDateTime;

/**
 * 设备凭证响应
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

    @Data
    public static class MqttConfig {
        private String host;
        private Integer port;
        private Integer tlsPort;
        private String username;
        private String password;
        private String clientId;
        private String protocol;
    }

    @Data
    public static class TopicConfig {
        private String propertyUp;
        private String propertyDown;
        private String commandUp;
        private String commandDown;
        private String shadowUpdate;
    }
}