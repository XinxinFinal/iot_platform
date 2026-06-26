package com.iotplatform.device.interfaces.dto.response;

import lombok.Data;

import java.time.LocalDateTime;
import java.util.List;

/**
 * 设备连接状态VO
 *
 * @author IoT Platform
 * @date 2026-05-22
 */
@Data
public class ConnectionStatusVO {

    /**
     * 设备ID
     */
    private String deviceId;

    /**
     * 当前步骤 (1-4)
     */
    private Integer currentStep;

    /**
     * 连接状态: pending, in_progress, completed, error
     */
    private String connectionStatus;

    /**
     * MQTT连接信息
     */
    private MqttConnectionInfo mqttInfo;

    /**
     * 步骤详情列表
     */
    private List<StepInfo> steps;

    /**
     * 步骤信息
     */
    @Data
    public static class StepInfo {
        /**
         * 步骤ID (1-4)
         */
        private Integer id;

        /**
         * 步骤名称
         */
        private String name;

        /**
         * 步骤状态: pending, in_progress, completed, error
         */
        private String status;

        /**
         * 执行耗时(毫秒)
         */
        private Long duration;

        /**
         * 开始时间
         */
        private LocalDateTime startTime;

        /**
         * 结束时间
         */
        private LocalDateTime endTime;

        /**
         * 错误信息
         */
        private String errorMessage;
    }

    /**
     * MQTT连接信息
     */
    @Data
    public static class MqttConnectionInfo {
        /**
         * Broker地址
         */
        private String brokerHost;

        /**
         * Broker端口
         */
        private Integer brokerPort;

        /**
         * WebSocket端口
         */
        private Integer wsPort;

        /**
         * TLS端口
         */
        private Integer tlsPort;

        /**
         * 用户名
         */
        private String username;

        /**
         * 密码
         */
        private String password;

        /**
         * ClientID
         */
        private String clientId;

        /**
         * 订阅主题列表
         */
        private List<String> subscribeTopics;

        /**
         * 发布主题列表
         */
        private List<String> publishTopics;

        /**
         * 连接状态
         */
        private String status;
    }
}