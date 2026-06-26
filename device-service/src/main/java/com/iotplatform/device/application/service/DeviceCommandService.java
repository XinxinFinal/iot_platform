package com.iotplatform.device.application.service;

import com.iotplatform.device.domain.entity.VirtualDeviceTopic;
import com.iotplatform.device.domain.enums.TopicType;
import com.iotplatform.device.domain.repository.VirtualDeviceTopicRepository;
import com.iotplatform.device.infrastructure.mqtt.MqttEventListener;
import com.iotplatform.framework.common.exception.BusinessException;
import com.iotplatform.framework.common.message.IoTMessage;
import com.iotplatform.framework.common.message.IoTMessageMethod;
import com.iotplatform.framework.common.message.PropertyPostParams;
import com.iotplatform.framework.common.util.JsonUtils;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.LinkedHashMap;
import java.util.Map;

/**
 * 设备指令下发服务（平台 → 设备）
 * <p>
 * 复用现有 MQTT 发布能力（{@link MqttEventListener#publish}），将属性设置 / 服务调用指令
 * 发布到设备订阅的下行 Topic。真实设备与虚拟设备通用（同一 broker、同一 Topic 约定）。
 *
 * @author IoT Platform
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class DeviceCommandService {

    private final VirtualDeviceTopicRepository virtualDeviceTopicRepository;
    private final MqttEventListener mqttEventListener;

    /** 下发类型：属性设置 */
    public static final String TYPE_PROPERTY = "PROPERTY";
    /** 下发类型：服务调用 */
    public static final String TYPE_SERVICE = "SERVICE";

    /**
     * 下发控制指令到设备
     *
     * @param deviceId   设备ID
     * @param type       PROPERTY=属性设置 / SERVICE=服务调用
     * @param identifier 物模型标识符
     * @param value      属性值（PROPERTY 用）
     * @param params     服务入参（SERVICE 用）
     * @return 实际下发的完整报文(IoTMessage JSON)
     */
    public String sendCommand(String deviceId, String type, String identifier, Object value, Map<String, Object> params) {
        if (identifier == null || identifier.isEmpty()) {
            throw new BusinessException("物模型标识符不能为空");
        }

        String topic;
        String payload;
        if (TYPE_PROPERTY.equalsIgnoreCase(type)) {
            topic = resolveTopic(deviceId, TopicType.PROPERTY_DOWN, "/device/" + deviceId + "/property/down");
            Map<String, Object> properties = new LinkedHashMap<>();
            properties.put(identifier, value);
            IoTMessage<PropertyPostParams> message =
                    IoTMessage.request(IoTMessageMethod.PROPERTY_SET, PropertyPostParams.of(properties));
            payload = JsonUtils.toJson(message);
        } else if (TYPE_SERVICE.equalsIgnoreCase(type)) {
            topic = resolveTopic(deviceId, TopicType.COMMAND_DOWN, "/device/" + deviceId + "/command/down");
            Map<String, Object> commandParams = new LinkedHashMap<>();
            commandParams.put("identifier", identifier);
            commandParams.put("params", params);
            IoTMessage<Map<String, Object>> message =
                    IoTMessage.request(IoTMessageMethod.COMMAND_INVOKE, commandParams);
            payload = JsonUtils.toJson(message);
        } else {
            throw new BusinessException("不支持的下发类型: " + type);
        }

        mqttEventListener.publish(topic, payload);
        log.info("设备指令下发成功: deviceId={}, type={}, identifier={}, topic={}", deviceId, type, identifier, topic);
        return payload;
    }

    /**
     * 解析设备下行 Topic：优先取已配置的 Topic，缺失时回退到约定 Topic。
     */
    private String resolveTopic(String deviceId, TopicType topicType, String fallback) {
        VirtualDeviceTopic topic = virtualDeviceTopicRepository.findByDeviceIdAndTopicType(deviceId, topicType);
        if (topic != null && topic.getTopicValue() != null && !topic.getTopicValue().isEmpty()) {
            return topic.getTopicValue();
        }
        log.debug("设备 {} 的 {} Topic 未配置，使用约定 Topic: {}", deviceId, topicType, fallback);
        return fallback;
    }
}
