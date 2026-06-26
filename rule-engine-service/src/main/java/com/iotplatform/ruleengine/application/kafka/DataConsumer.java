package com.iotplatform.ruleengine.application.kafka;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.iotplatform.ruleengine.application.service.SceneExecutor;
import com.iotplatform.ruleengine.interfaces.dto.AttrReportMessage;
import com.iotplatform.ruleengine.interfaces.dto.DeviceData;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Component;

import java.time.Instant;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.util.Map;

/**
 * Kafka 数据消费者
 * <p>
 * 订阅设备属性上报主题 iot.device.attr.report（与 data-collection 同主题、不同消费组），
 * 将 data Map 展开为「设备+功能点」粒度的 {@link DeviceData}，逐条驱动场景联动匹配。
 *
 * @author IoT Platform
 */
@Slf4j
@Component
@RequiredArgsConstructor
public class DataConsumer {

    private final SceneExecutor sceneExecutor;
    private final ObjectMapper objectMapper;

    /**
     * 消费设备属性上报
     */
    @KafkaListener(topics = "${kafka.topic.attr-report:iot.device.attr.report}",
            groupId = "${kafka.group.id:rule-engine-group}")
    public void consumeAttrReport(String message) {
        log.debug("收到属性上报: {}", message);
        try {
            AttrReportMessage msg = objectMapper.readValue(message, AttrReportMessage.class);
            if (msg.getDeviceId() == null || msg.getData() == null || msg.getData().isEmpty()) {
                log.warn("属性上报无有效数据, deviceId={}", msg.getDeviceId());
                return;
            }
            LocalDateTime eventTime = toLocalDateTime(msg.getTimestamp());

            for (Map.Entry<String, Object> entry : msg.getData().entrySet()) {
                DeviceData data = new DeviceData();
                data.setDeviceId(msg.getDeviceId());
                data.setDataType(entry.getKey());
                data.setDataValue(entry.getValue() == null ? "" : String.valueOf(entry.getValue()));
                data.setEventTime(eventTime);
                sceneExecutor.executeRules(data);
            }
        } catch (Exception e) {
            log.error("消费属性上报失败: message={}, error={}", message, e.getMessage(), e);
        }
    }

    private LocalDateTime toLocalDateTime(Long epochMillis) {
        if (epochMillis == null) {
            return LocalDateTime.now();
        }
        return Instant.ofEpochMilli(epochMillis).atZone(ZoneId.systemDefault()).toLocalDateTime();
    }
}
