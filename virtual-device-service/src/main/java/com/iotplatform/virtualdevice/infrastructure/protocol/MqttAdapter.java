package com.iotplatform.virtualdevice.infrastructure.protocol;

import com.iotplatform.framework.common.message.IoTMessage;
import com.iotplatform.framework.common.message.IoTMessageMethod;
import com.iotplatform.framework.common.message.PropertyPostParams;
import com.iotplatform.framework.common.util.JsonUtils;
import com.iotplatform.virtualdevice.domain.entity.VirtualDeviceInstance;
import lombok.extern.slf4j.Slf4j;
import org.eclipse.paho.mqttv5.client.*;
import org.eclipse.paho.mqttv5.client.persist.MemoryPersistence;
import org.eclipse.paho.mqttv5.common.*;
import org.eclipse.paho.mqttv5.common.packet.MqttProperties;

import javax.crypto.Mac;
import javax.crypto.spec.SecretKeySpec;
import java.nio.charset.StandardCharsets;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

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

    /** 上行 Topic 配置（来自实例的 topicConfig，与平台配置一致） */
    private String propertyUpTopic;
    private String commandUpTopic;

    /** Topic → 回调 路由表，按实际到达的 topic 精确分发下行消息 */
    private final java.util.Map<String, DownlinkCallback> topicCallbacks = new java.util.concurrent.ConcurrentHashMap<>();

    private static final com.fasterxml.jackson.databind.ObjectMapper OBJECT_MAPPER =
            new com.fasterxml.jackson.databind.ObjectMapper();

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
        MqttAdapter adapter = new MqttAdapter(
                instance.getHost(),
                instance.getPort(),
                instance.getDeviceId(),
                instance.getMqttUsername(),
                instance.getMqttPassword(),
                instance.getMqttClientId()
        );
        // 上行 Topic 使用实例配置（与平台 product_topic_config 一致），避免硬编码不匹配
        adapter.propertyUpTopic = instance.getPropertyUpTopic();
        adapter.commandUpTopic = instance.getCommandUpTopic();
        return adapter;
    }

    /**
     * 阿里一机一密：用三要素本地 HMAC 算 sign，构建阿里格式连接参数
     *   username = {deviceName}&{productKey}
     *   clientId = {deviceId}|securemode=3,signmethod=hmacsha256,timestamp={ts}|
     *   password = HMAC-SHA256(content, deviceSecret) hex
     */
    public static MqttAdapter fromInstanceAlibaba(VirtualDeviceInstance instance) {
        AlibabaParams p = buildAlibabaParams(instance);

        MqttAdapter adapter = new MqttAdapter(
                instance.getHost(),
                instance.getPort(),
                p.clientId,       // 传为 deviceId 被 MqttAdapter 构造作为 clientId
                p.username,
                p.password,
                p.clientId);
        // 覆盖构造传参（构造器中设备ID、用户名、clientId 与实际不一致，重新设）
        adapter.deviceId = instance.getDeviceId();
        adapter.clientId = p.clientId;
        adapter.username = p.username;
        adapter.password = p.password;
        adapter.propertyUpTopic = instance.getPropertyUpTopic();
        adapter.commandUpTopic = instance.getCommandUpTopic();
        return adapter;
    }

    /**
     * 阿里一机一密：用三要素本地计算 MQTT 连接参数（username/clientId/password）。
     * 抽出供连接与「鉴权参数预览」复用，保证两处算法完全一致。
     */
    public static AlibabaParams buildAlibabaParams(VirtualDeviceInstance instance) {
        String deviceName = instance.getDeviceName();
        String productKey = instance.getProductKey();
        String deviceSecret = instance.getDeviceSecret();
        String innerClientId = instance.getDeviceId();
        long ts = System.currentTimeMillis();

        String content = "clientId" + innerClientId
                + "deviceName" + deviceName
                + "productKey" + productKey
                + "timestamp" + ts;

        String sign = hmacSha256(content, deviceSecret);

        AlibabaParams p = new AlibabaParams();
        p.clientId = innerClientId + "|securemode=3,signmethod=hmacsha256,timestamp=" + ts + "|";
        p.username = deviceName + "&" + productKey;
        p.password = sign;
        p.timestamp = ts;
        return p;
    }

    /**
     * 阿里一机一密 MQTT 连接参数载体
     */
    public static class AlibabaParams {
        public String username;
        public String clientId;
        public String password;
        public long timestamp;
    }

    private static String hmacSha256(String content, String secret) {
        try {
            Mac mac = Mac.getInstance("HmacSHA256");
            mac.init(new SecretKeySpec(secret.getBytes(StandardCharsets.UTF_8), "HmacSHA256"));
            byte[] raw = mac.doFinal(content.getBytes(StandardCharsets.UTF_8));
            StringBuilder sb = new StringBuilder(raw.length * 2);
            for (byte b : raw) { sb.append(String.format("%02x", b)); }
            return sb.toString();
        } catch (Exception e) {
            throw new RuntimeException("HMAC-SHA256 签名失败", e);
        }
    }

    /**
     * 解析上报属性使用的 Topic：优先用实例配置，缺省回退到默认格式
     */
    private String resolvePropertyUpTopic() {
        if (propertyUpTopic != null && !propertyUpTopic.isEmpty()) {
            return propertyUpTopic;
        }
        return String.format("/device/%s/property/up", deviceId);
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
                    String payload = new String(mqttMessage.getPayload(), StandardCharsets.UTF_8);
                    log.info("MQTT 消息到达: topic={}, payload={}", topic, payload);

                    // 按实际到达的 topic 精确路由到对应回调
                    DownlinkCallback callback = topicCallbacks.get(topic);
                    if (callback != null) {
                        try {
                            callback.onMessage(topic, payload);
                        } catch (Exception e) {
                            log.error("MQTT 下行消息处理失败: topic={}, error={}", topic, e.getMessage(), e);
                        }
                    } else {
                        log.warn("MQTT 收到未注册回调的消息: topic={}", topic);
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
            // 清理客户端，避免 automaticReconnect 在后台对鉴权失败无限重试
            if (mqttClient != null) {
                try {
                    mqttClient.disconnectForcibly(0, 0);
                } catch (Exception ignore) {
                    // 连接未建立时无需断开
                }
                try {
                    mqttClient.close();
                } catch (Exception ignore) {
                    // 关闭失败不影响异常上抛
                }
                mqttClient = null;
            }
            // 如实上抛，调用方据此判定连接真实结果（鉴权失败 / Broker 不可达）
            throw new RuntimeException("MQTT 连接失败: " + e.getMessage(), e);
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
            // 上报主题：使用实例配置(与平台一致)
            String topic = resolvePropertyUpTopic();

            // 用统一消息体包装单个属性
            Map<String, Object> properties = new LinkedHashMap<>();
            properties.put(identifier, value);
            PropertyPostParams params = PropertyPostParams.of(properties);
            IoTMessage<PropertyPostParams> message = IoTMessage.request(IoTMessageMethod.PROPERTY_POST, params);
            String payload = JsonUtils.toJson(message);

            publish(topic, payload);
            log.debug("MQTT 上报属性: topic={}, payload={}", topic, payload);
        } catch (Exception e) {
            log.error("MQTT 上报属性失败: error={}", e.getMessage(), e);
        }
    }

    @Override
    public String reportAttrBatch(List<AttrReportData> attrList) {
        if (!connected) {
            log.warn("MQTT 未连接，无法批量上报属性");
            return null;
        }

        try {
            String topic = resolvePropertyUpTopic();

            // 构建属性键值对: identifier -> value
            Map<String, Object> properties = new LinkedHashMap<>();
            for (AttrReportData attr : attrList) {
                properties.put(attr.getIdentifier(), attr.getValue());
            }

            // 用统一消息体包装
            PropertyPostParams params = PropertyPostParams.of(properties);
            IoTMessage<PropertyPostParams> message = IoTMessage.request(IoTMessageMethod.PROPERTY_POST, params);
            String payload = JsonUtils.toJson(message);

            publish(topic, payload);
            log.debug("MQTT 批量上报属性: topic={}, count={}", topic, attrList.size());
            return payload;
        } catch (Exception e) {
            log.error("MQTT 批量上报属性失败: error={}", e.getMessage(), e);
            return null;
        }
    }

    @Override
    public void onCommand(Command cmd, CommandCallback callback) {
        String topic = String.format("%s/device/command/down", deviceId);
        onCommand(topic, cmd, callback);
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

    @Override
    public void onThingModel(ThingModelCallback callback) {
        String topic = String.format("/device/%s/thing-model", deviceId);
        onThingModel(topic, callback);
    }

    @Override
    public void onThingModel(String topic, ThingModelCallback callback) {
        // 注册物模型回调：解析 payload 为 ThingModelDTO 列表
        subscribe(topic, (t, payload) -> {
            if (callback == null) {
                return;
            }
            try {
                // 统一消息体格式: {id,version,timestamp,method,params:{thingModels:[...]}}
                com.fasterxml.jackson.databind.JsonNode root = OBJECT_MAPPER.readTree(payload);
                com.fasterxml.jackson.databind.JsonNode thingModelsNode = root.path("params").path("thingModels");
                if (thingModelsNode.isMissingNode() || thingModelsNode.isNull()) {
                    log.warn("物模型消息缺少 params.thingModels: topic={}, payload={}", t, payload);
                    return;
                }
                com.fasterxml.jackson.core.type.TypeReference<java.util.List<com.iotplatform.virtualdevice.interfaces.dto.ThingModelDTO>> typeRef =
                        new com.fasterxml.jackson.core.type.TypeReference<>() {};
                java.util.List<com.iotplatform.virtualdevice.interfaces.dto.ThingModelDTO> thingModels =
                        OBJECT_MAPPER.convertValue(thingModelsNode, typeRef);
                callback.onThingModelReceived(thingModels, payload);
            } catch (Exception e) {
                log.error("物模型数据解析失败: topic={}, error={}", t, e.getMessage(), e);
            }
        });
    }

    @Override
    public void onCommand(String topic, Command cmd, CommandCallback callback) {
        // 注册命令回调：将到达的 payload 透传给 CommandCallback
        subscribe(topic, (t, payload) -> {
            if (callback != null) {
                callback.onSuccess(payload);
            }
        });
    }

    @Override
    public void subscribe(String topic, DownlinkCallback callback) {
        if (topic == null || topic.isEmpty() || callback == null) {
            log.warn("MQTT 订阅参数无效: topic={}", topic);
            return;
        }
        try {
            // 先登记回调再订阅，避免消息先于回调注册到达
            topicCallbacks.put(topic, callback);
            mqttClient.subscribe(topic, 1);
            log.info("MQTT 订阅Topic: topic={}", topic);
        } catch (Exception e) {
            topicCallbacks.remove(topic);
            log.error("MQTT 订阅失败: topic={}, error={}", topic, e.getMessage(), e);
        }
    }

    @Override
    public void publishDownlink(String topic, String payload) {
        try {
            publish(topic, payload);
            log.info("MQTT 下发消息: topic={}, payload={}", topic, payload);
        } catch (Exception e) {
            log.error("MQTT 下发失败: topic={}, error={}", topic, e.getMessage(), e);
            throw new RuntimeException("MQTT 下发失败: " + e.getMessage(), e);
        }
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