package com.iotplatform.device.application.service;

import com.iotplatform.device.domain.entity.Device;
import com.iotplatform.device.domain.entity.VirtualDeviceTopic;
import com.iotplatform.device.domain.enums.TopicType;
import com.iotplatform.device.domain.repository.DeviceRepository;
import com.iotplatform.device.domain.repository.VirtualDeviceTopicRepository;
import com.iotplatform.device.infrastructure.mqtt.MqttEventListener;
import com.iotplatform.device.interfaces.dto.response.ThingModelVO;
import com.iotplatform.framework.common.message.IoTMessage;
import com.iotplatform.framework.common.message.IoTMessageMethod;
import com.iotplatform.framework.common.message.ThingModelPushParams;
import com.iotplatform.framework.common.util.JsonUtils;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;
import java.util.stream.Collectors;

/**
 * 物模型下发服务
 * <p>
 * 设备上线后（由 EMQX 事件触发），平台主动将该设备所属产品的物模型
 * 通过 MQTT 推送到设备的 THING_MODEL_PUSH 主题。
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class ThingModelPushService {

    private final DeviceRepository deviceRepository;
    private final ThingModelService thingModelService;
    private final VirtualDeviceTopicRepository virtualDeviceTopicRepository;
    private final MqttEventListener mqttEventListener;

    /** 去重缓存：deviceId → 最后下发时间，防止短时间内重复下发（clientId冲突重连风暴） */
    private final Map<String, LocalDateTime> lastPushTimeCache = new ConcurrentHashMap<>();

    /** 去重时间窗口（秒），同一设备在此窗口内只下发一次 */
    private static final int DEDUP_WINDOW_SECONDS = 5;

    /**
     * 向指定设备下发物模型
     *
     * @param deviceId 设备ID
     */
    public void pushThingModelToDevice(String deviceId) {
        log.info("准备下发物模型: deviceId={}", deviceId);

        // 0. 去重检查：防止短时间内重复下发（MQTT重连风暴/clientId冲突）
        LocalDateTime lastPushTime = lastPushTimeCache.get(deviceId);
        if (lastPushTime != null) {
            long secondsSinceLastPush = java.time.Duration.between(lastPushTime, LocalDateTime.now()).getSeconds();
            if (secondsSinceLastPush < DEDUP_WINDOW_SECONDS) {
                log.warn("下发物模型跳过（去重），距上次下发仅{}秒: deviceId={}", secondsSinceLastPush, deviceId);
                return;
            }
        }

        // 1. 查设备 → 取 productId
        Optional<Device> deviceOpt = deviceRepository.findById(deviceId);
        if (deviceOpt.isEmpty()) {
            log.warn("下发物模型跳过，设备不存在: deviceId={}", deviceId);
            return;
        }
        String productId = deviceOpt.get().getProductId();

        // 2. 查产品下全部物模型（PROPERTY/SERVICE/EVENT 全下发）
        List<ThingModelVO> thingModels = thingModelService.listByProductId(productId);
        if (thingModels.isEmpty()) {
            log.warn("下发物模型跳过，产品无物模型: deviceId={}, productId={}", deviceId, productId);
            return;
        }

        // 3. 查设备的物模型推送主题
        VirtualDeviceTopic topic = virtualDeviceTopicRepository
                .findByDeviceIdAndTopicType(deviceId, TopicType.THING_MODEL_PUSH);
        if (topic == null || topic.getTopicValue() == null || topic.getTopicValue().isEmpty()) {
            log.warn("下发物模型跳过，THING_MODEL_PUSH主题未配置: deviceId={}", deviceId);
            return;
        }

        // 4. 用统一消息体包装物模型，发布到推送主题
        ThingModelPushParams params = new ThingModelPushParams();
        params.setThingModels(thingModels.stream()
                .map(this::convertToItem)
                .collect(Collectors.toList()));
        IoTMessage<ThingModelPushParams> message = IoTMessage.request(IoTMessageMethod.THING_MODEL_PUSH, params);
        String payload = JsonUtils.toJson(message);
        mqttEventListener.publish(topic.getTopicValue(), payload);

        // 5. 更新去重缓存
        lastPushTimeCache.put(deviceId, LocalDateTime.now());

        log.info("物模型下发完成: deviceId={}, productId={}, topic={}, count={}",
                deviceId, productId, topic.getTopicValue(), thingModels.size());
    }

    /**
     * 将 ThingModelVO 转换为统一消息体的 ThingModelItem
     */
    private ThingModelPushParams.ThingModelItem convertToItem(ThingModelVO vo) {
        ThingModelPushParams.ThingModelItem item = new ThingModelPushParams.ThingModelItem();
        item.setId(vo.getId());
        item.setProductId(vo.getProductId());
        item.setIdentifier(vo.getIdentifier());
        item.setName(vo.getName());
        item.setDataType(vo.getDataType());
        item.setUnit(vo.getUnit());
        item.setMin(vo.getMin());
        item.setMax(vo.getMax());
        item.setStep(vo.getStep());
        item.setDefaultValue(vo.getDefaultValue());
        item.setType(vo.getType());
        item.setDescription(vo.getDescription());
        item.setDataTransferType(vo.getDataTransferType());
        item.setEnumValues(vo.getEnumValues());
        return item;
    }
}
