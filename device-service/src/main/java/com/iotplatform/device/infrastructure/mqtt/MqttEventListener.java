package com.iotplatform.device.infrastructure.mqtt;

import com.iotplatform.framework.common.util.JsonUtils;
import jakarta.annotation.PostConstruct;
import jakarta.annotation.PreDestroy;
import lombok.extern.slf4j.Slf4j;
import org.eclipse.paho.mqttv5.client.IMqttToken;
import org.eclipse.paho.mqttv5.client.MqttCallback;
import org.eclipse.paho.mqttv5.client.MqttClient;
import org.eclipse.paho.mqttv5.client.MqttConnectionOptions;
import org.eclipse.paho.mqttv5.client.MqttDisconnectResponse;
import org.eclipse.paho.mqttv5.client.persist.MemoryPersistence;
import org.eclipse.paho.mqttv5.common.MqttException;
import org.eclipse.paho.mqttv5.common.MqttMessage;
import org.eclipse.paho.mqttv5.common.packet.MqttProperties;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.stereotype.Component;

import java.nio.charset.StandardCharsets;
import java.util.Map;

/**
 * EMQX 系统事件监听器
 * 作为平台侧的 MQTT 客户端，订阅 EMQX 的客户端上下线系统事件
 * <p>
 * 阶段一：仅连接 + 订阅 + 打印 payload，用于探明 EMQX 5.7.2 真实事件格式，
 * 后续阶段再据此解析 deviceId 并触发物模型下发。
 */
@Slf4j
@Component
@ConditionalOnProperty(prefix = "device.mqtt", name = "enabled", havingValue = "true")
public class MqttEventListener {

    /**
     * EMQX 5.8.1 系统主题：客户端上下线事件。
     * 格式: $SYS/brokers/{node}/clients/{clientid}/connected
     * 通配符订阅所有节点和客户端，从 topic 路径解析 clientid（即 deviceId）。
     */
    private static final String TOPIC_SYS_CLIENT_CONNECTED = "$SYS/brokers/+/clients/+/connected";
    private static final String TOPIC_SYS_CLIENT_DISCONNECTED = "$SYS/brokers/+/clients/+/disconnected";

    @Value("${device.mqtt.broker}")
    private String broker;

    @Value("${device.mqtt.username}")
    private String username;

    @Value("${device.mqtt.password}")
    private String password;

    @Value("${device.mqtt.client-id}")
    private String clientId;

    private final ApplicationEventPublisher eventPublisher;

    private MqttClient mqttClient;

    public MqttEventListener(ApplicationEventPublisher eventPublisher) {
        this.eventPublisher = eventPublisher;
    }

    @PostConstruct
    public void init() {
        try {
            mqttClient = new MqttClient(broker, clientId, new MemoryPersistence());

            MqttConnectionOptions options = new MqttConnectionOptions();
            if (username != null && !username.isEmpty()) {
                options.setUserName(username);
            }
            if (password != null && !password.isEmpty()) {
                options.setPassword(password.getBytes(StandardCharsets.UTF_8));
            }
            options.setKeepAliveInterval(60);
            options.setCleanStart(true);
            options.setConnectionTimeout(10);
            options.setAutomaticReconnect(true);

            mqttClient.setCallback(new MqttCallback() {
                @Override
                public void disconnected(MqttDisconnectResponse disconnectResponse) {
                    log.warn("MQTT事件监听器断开连接: {}", disconnectResponse);
                }

                @Override
                public void mqttErrorOccurred(MqttException exception) {
                    log.error("MQTT事件监听器错误: {}", exception.getMessage());
                }

                @Override
                public void messageArrived(String topic, MqttMessage message) {
                    String payload = new String(message.getPayload(), StandardCharsets.UTF_8);
                    log.info("【EMQX系统事件】topic={}, payload={}", topic, payload);
                    handleSystemTopicEvent(topic, payload);
                }

                @Override
                public void deliveryComplete(IMqttToken token) {
                    // no-op
                }

                @Override
                public void connectComplete(boolean reconnect, String serverURI) {
                    log.info("MQTT事件监听器连接成功: server={}, reconnect={}", serverURI, reconnect);
                    subscribeSystemEvents();
                }

                @Override
                public void authPacketArrived(int reasonCode, MqttProperties properties) {
                    // no-op
                }
            });

            mqttClient.connect(options);
            log.info("MQTT事件监听器启动: broker={}, clientId={}", broker, clientId);
        } catch (Exception e) {
            log.error("MQTT事件监听器初始化失败: broker={}, error={}", broker, e.getMessage(), e);
        }
    }

    /**
     * 订阅系统事件主题（连接成功/重连后调用，保证订阅不丢失）
     */
    private void subscribeSystemEvents() {
        subscribeQuietly(TOPIC_SYS_CLIENT_CONNECTED);
        subscribeQuietly(TOPIC_SYS_CLIENT_DISCONNECTED);
    }

    private void subscribeQuietly(String topic) {
        try {
            mqttClient.subscribe(topic, 1);
            log.info("MQTT事件监听器订阅: topic={}", topic);
        } catch (Exception e) {
            log.warn("MQTT事件监听器订阅失败: topic={}, error={}", topic, e.getMessage());
        }
    }

    /**
     * 解析 EMQX 5.8.1 系统主题事件：从 topic 路径提取 clientid（即 deviceId），
     * 从 payload JSON 提取连接信息（IP、协议版本等）。
     * Topic 格式: $SYS/brokers/{node}/clients/{clientid}/connected
     * Payload 格式: {"clientid":"...","ipaddress":"...","connected_at":...,"proto_ver":5,...}
     * 上线则发布 Spring 事件，触发异步下发物模型。
     *
     * @param topic   系统主题，clientid 在第 5 段（从 0 开始）
     * @param payload 连接信息 JSON
     */
    private void handleSystemTopicEvent(String topic, String payload) {
        try {
            // 1. 解析 topic: $SYS/brokers/{node}/clients/{clientid}/connected
            String[] parts = topic.split("/");
            if (parts.length < 6) {
                log.warn("系统主题格式异常: topic={}", topic);
                return;
            }
            String clientid = parts[4]; // 第 5 段是 clientid
            String event = parts[5];    // 第 6 段是 connected/disconnected

            // 忽略平台自身监听器的连接事件，避免自触发
            if (clientId.equals(clientid)) {
                return;
            }

            // 2. 解析 payload JSON（提取连接信息）
            String ipAddress = null;
            Integer protoVer = null;
            Long connectedAt = null;
            String reason = null;
            try {
                @SuppressWarnings("unchecked")
                Map<String, Object> eventData = JsonUtils.fromJson(payload, Map.class);
                if (eventData != null) {
                    ipAddress = (String) eventData.get("ipaddress");
                    protoVer = (Integer) eventData.get("proto_ver");
                    connectedAt = eventData.get("connected_at") != null
                        ? ((Number) eventData.get("connected_at")).longValue() : null;
                    reason = (String) eventData.get("reason"); // disconnected 时有
                }
            } catch (Exception e) {
                log.warn("解析系统事件 payload 失败: {}", e.getMessage());
            }

            // 3. 根据事件类型处理
            if ("connected".equals(event)) {
                log.info("设备上线: deviceId={}, ip={}, protoVer={}, connectedAt={}",
                        clientid, ipAddress, protoVer, connectedAt);
                eventPublisher.publishEvent(new DeviceConnectedEvent(this, clientid));
            } else if ("disconnected".equals(event)) {
                log.info("设备下线: deviceId={}, ip={}, reason={}", clientid, ipAddress, reason);
                // 下线处理（更新离线状态等）后续阶段实现
            }
        } catch (Exception e) {
            log.error("系统主题事件处理失败: topic={}, error={}", topic, e.getMessage(), e);
        }
    }

    /**
     * 向指定主题发布消息（平台下发，QoS=1）
     *
     * @param topic   目标主题
     * @param payload 消息内容
     */
    public void publish(String topic, String payload) {
        if (mqttClient == null || !mqttClient.isConnected()) {
            log.warn("MQTT未连接，发布失败: topic={}", topic);
            return;
        }
        try {
            MqttMessage message = new MqttMessage(payload.getBytes(StandardCharsets.UTF_8));
            message.setQos(1);
            mqttClient.publish(topic, message);
            log.info("MQTT下发消息: topic={}, payloadSize={}", topic, payload.length());
        } catch (Exception e) {
            log.error("MQTT下发消息失败: topic={}, error={}", topic, e.getMessage(), e);
        }
    }

    @PreDestroy
    public void destroy() {
        try {
            if (mqttClient != null && mqttClient.isConnected()) {
                mqttClient.disconnect();
                mqttClient.close();
                log.info("MQTT事件监听器已关闭");
            }
        } catch (Exception e) {
            log.warn("MQTT事件监听器关闭失败: {}", e.getMessage());
        }
    }
}
