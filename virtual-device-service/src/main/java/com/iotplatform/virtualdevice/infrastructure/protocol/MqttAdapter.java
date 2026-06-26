package com.iotplatform.virtualdevice.infrastructure.protocol;

import com.iotplatform.virtualdevice.domain.entity.VirtualDeviceInstance;
import lombok.extern.slf4j.Slf4j;
import org.eclipse.paho.mqttv5.client.*;
import org.eclipse.paho.mqttv5.client.persist.MemoryPersistence;
import org.eclipse.paho.mqttv5.common.*;
import org.eclipse.paho.mqttv5.common.packet.MqttProperties;

import java.nio.charset.StandardCharsets;
import java.util.List;
import java.util.UUID;
import java.util.concurrent.CopyOnWriteArrayList;

/**
 * MQTT 协议适配器 - 真实连接
 * 使用 Eclipse Paho MQTT v5 客户端连接 EMQX Broker
 */
@Slf4j
public class MqttAdapter implements DeviceProtocolAdapter {

    private String brokerHost;
    private int brokerPort;
    private String deviceId;
    private String clientId;
    private String username;
    private String password;

    private MqttClient mqttClient;
    private boolean connected = false;

    // 命令回调
    private final List<CommandCallback> commandCallbacks = new CopyOnWriteArrayList<>();

    public MqttAdapter() {
        this.brokerHost = "localhost";
        this.brokerPort = 1883;
        this.clientId = "virtual-device-" + UUID.randomUUID();
    }

    public MqttAdapter(String brokerHost, int brokerPort, String deviceId) {
        this.brokerHost = brokerHost;
        this.brokerPort = brokerPort;
        this.deviceId = deviceId;
        this.clientId = "virtual-device-" + deviceId + "-" + UUID.randomUUID();
    }

    public MqttAdapter(String brokerHost, int brokerPort, String deviceId, String username, String password, String clientId) {
        this.brokerHost = brokerHost;
        this.brokerPort = brokerPort;
        this.deviceId = deviceId;
        this.username = username;
        this.password = password;
        this.clientId = clientId;
    }

    public static MqttAdapter fromInstance(VirtualDeviceInstance instance) {
        return new MqttAdapter(
                instance.getHost(),
                instance.getPort(),
                instance.getDeviceId(),
                instance.getMqttUsername(),
                instance.getMqttPassword(),
                instance.getMqttClientId()
        );
    }

    @Override
    public void connect() {
        try {
            String serverUri = String.format("tcp://%s:%d", brokerHost, brokerPort);
            log.info("MQTT 连接中: broker={}, clientId={}", serverUri, clientId);

            mqttClient = new MqttClient(serverUri, clientId, new MemoryPersistence());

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

            // 设置回调
            mqttClient.setCallback(new MqttCallback() {
                @Override
                public void disconnected(MqttDisconnectResponse disconnectResponse) {
                    log.warn("MQTT 断开连接: clientId={}, reason={}", clientId, disconnectResponse);
                    connected = false;
                }

                @Override
                public void mqttErrorOccurred(MqttException exception) {
                    log.error("MQTT 错误: clientId={}, error={}", clientId, exception.getMessage());
                }

                @Override
                public void messageArrived(String topic, MqttMessage mqttMessage) throws Exception {
                    log.info("MQTT 消息到达: topic={}, payload={}", topic, new String(mqttMessage.getPayload()));
                    String payload = new String(mqttMessage.getPayload(), StandardCharsets.UTF_8);
                    for (CommandCallback cb : commandCallbacks) {
                        cb.onSuccess(payload);
                    }
                }

                @Override
                public void deliveryComplete(IMqttToken token) {
                    log.debug("MQTT 消息投递完成: clientId={}", clientId);
                }

                @Override
                public void connectComplete(boolean reconnect, String serverURI) {
                    log.info("MQTT 连接成功: clientId={}, reconnect={}, server={}", clientId, reconnect, serverURI);
                    connected = true;
                }

                @Override
                public void authPacketArrived(int reasonCode, MqttProperties properties) {
                    log.debug("MQTT 认证包到达: reasonCode={}", reasonCode);
                }
            });

            mqttClient.connect(options);
            connected = true;
            log.info("MQTT 连接成功: broker={}, clientId={}", serverUri, clientId);

        } catch (Exception e) {
            log.error("MQTT 连接失败: error={}", e.getMessage(), e);
            connected = false;
        }
    }

    @Override
    public void disconnect() {
        try {
            if (mqttClient != null && mqttClient.isConnected()) {
                mqttClient.disconnect();
                mqttClient.close();
            }
            connected = false;
            log.info("MQTT 断开连接: deviceId={}, clientId={}", deviceId, clientId);
        } catch (Exception e) {
            log.error("MQTT 断开连接失败: error={}", e.getMessage(), e);
        }
    }

    @Override
    public void reportAttr(String identifier, Object value, String quality) {
        if (!connected) {
            log.warn("MQTT 未连接，无法上报属性");
            return;
        }

        try {
            // 构建主题格式: {deviceId}/device/property/up
            String topic = String.format("%s/device/property/up", deviceId);
            String payload = String.format(
                    "{\"deviceId\":\"%s\",\"timestamp\":%d,\"identifier\":\"%s\",\"data\":{\"value\":%s},\"quality\":\"%s\"}",
                    deviceId, System.currentTimeMillis(), identifier, value, quality
            );

            publish(topic, payload);
            log.debug("MQTT 上报属性: topic={}, payload={}", topic, payload);
        } catch (Exception e) {
            log.error("MQTT 上报属性失败: error={}", e.getMessage(), e);
        }
    }

    @Override
    public void reportAttrBatch(List<AttrReportData> attrList) {
        if (!connected) {
            log.warn("MQTT 未连接，无法批量上报属性");
            return;
        }

        try {
            String topic = String.format("%s/device/property/up", deviceId);
            StringBuilder payload = new StringBuilder("[");
            for (int i = 0; i < attrList.size(); i++) {
                AttrReportData attr = attrList.get(i);
                if (i > 0) payload.append(",");
                payload.append(String.format(
                        "{\"deviceId\":\"%s\",\"timestamp\":%d,\"identifier\":\"%s\",\"data\":{\"value\":%s},\"quality\":\"%s\"}",
                        deviceId, System.currentTimeMillis(), attr.getIdentifier(), attr.getValue(), attr.getQuality()
                ));
            }
            payload.append("]");

            publish(topic, payload.toString());
            log.debug("MQTT 批量上报属性: topic={}, count={}", topic, attrList.size());
        } catch (Exception e) {
            log.error("MQTT 批量上报属性失败: error={}", e.getMessage(), e);
        }
    }

    @Override
    public void onCommand(Command cmd, CommandCallback callback) {
        try {
            String topic = String.format("%s/device/command/down", deviceId);
            if (callback != null) {
                commandCallbacks.add(callback);
            }
            mqttClient.subscribe(topic, 1);
            log.info("MQTT 订阅命令: topic={}", topic);
        } catch (Exception e) {
            log.error("MQTT 订阅命令失败: error={}", e.getMessage(), e);
            if (callback != null) {
                callback.onFailure(e.getMessage());
            }
        }
    }

    @Override
    public void updateShadow(ShadowState state) {
        if (!connected) {
            log.warn("MQTT 未连接，无法更新影子");
            return;
        }

        try {
            String topic = String.format("%s/device/shadow/update", deviceId);
            String payload = String.format("{\"reported\":%s}", state.getReported());
            publish(topic, payload);
            log.debug("MQTT 更新影子: topic={}, payload={}", topic, payload);
        } catch (Exception e) {
            log.error("MQTT 更新影子失败: error={}", e.getMessage(), e);
        }
    }

    @Override
    public void heartbeat() {
        if (!connected) {
            return;
        }

        try {
            String topic = String.format("%s/device/heartbeat", deviceId);
            String payload = String.format("{\"deviceId\":\"%s\",\"timestamp\":%d}", deviceId, System.currentTimeMillis());
            publish(topic, payload);
            log.debug("MQTT 心跳: topic={}", topic);
        } catch (Exception e) {
            log.error("MQTT 心跳失败: error={}", e.getMessage(), e);
        }
    }

    @Override
    public boolean isConnected() {
        return connected && mqttClient != null && mqttClient.isConnected();
    }

    private void publish(String topic, String payload) throws Exception {
        if (mqttClient == null || !mqttClient.isConnected()) {
            throw new RuntimeException("MQTT 未连接");
        }
        MqttMessage message = new MqttMessage(payload.getBytes(StandardCharsets.UTF_8));
        message.setQos(1);
        mqttClient.publish(topic, message);
    }
}