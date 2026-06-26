package com.iotplatform.datacollection.application.kafka;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.iotplatform.datacollection.application.client.DeviceMeta;
import com.iotplatform.datacollection.application.client.DeviceMetaCache;
import com.iotplatform.datacollection.application.service.DataCollectionService;
import com.iotplatform.datacollection.application.service.DeviceEventService;
import com.iotplatform.datacollection.domain.entity.DeviceData;
import com.iotplatform.datacollection.domain.entity.DeviceEvent;
import com.iotplatform.datacollection.interfaces.dto.AttrReportMessage;
import com.iotplatform.datacollection.interfaces.dto.EventReportMessage;
import com.iotplatform.framework.common.util.JsonUtils;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Component;

import java.time.Instant;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

/**
 * 设备上行消息消费者（对接 Go 接入层 iot_core）
 * - iot.device.attr.report：属性上报 → 时序库 device_data
 * - iot.device.event.report：事件上报 → 时序库 device_event
 *
 * @author IoT Platform
 */
@Slf4j
@Component
@RequiredArgsConstructor
public class DeviceUplinkConsumer {

    private final DataCollectionService dataCollectionService;
    private final DeviceEventService deviceEventService;
    private final ObjectMapper objectMapper;
    private final DeviceMetaCache deviceMetaCache;

    /**
     * 消费设备属性上报
     */
    @KafkaListener(topics = "${kafka.topic.attr-report:iot.device.attr.report}",
            groupId = "${kafka.group.id:data-collection-group}")
    public void consumeAttrReport(String message) {
        log.debug("收到属性上报: {}", message);
        try {
            AttrReportMessage msg = objectMapper.readValue(message, AttrReportMessage.class);
            if (msg.getData() == null || msg.getData().isEmpty()) {
                log.warn("属性上报无数据, deviceId={}", msg.getDeviceId());
                return;
            }
            LocalDateTime eventTime = toLocalDateTime(msg.getTimestamp());

            // 回填设备信息与物模型单位（带缓存，device-service 不可达时降级为空值，不阻断落库）
            DeviceMeta deviceMeta = deviceMetaCache.getDeviceMeta(msg.getDeviceId());
            String deviceCode = deviceMeta != null ? nz(deviceMeta.getDeviceCode()) : "";
            String productId = deviceMeta != null ? nz(deviceMeta.getProductId()) : "";
            Long tenantId = deviceMeta != null ? deviceMeta.getTenantId() : null;
            Map<String, String> unitMap = productId.isEmpty()
                    ? Map.of()
                    : deviceMetaCache.getUnitMap(productId);

            List<DeviceData> dataList = new ArrayList<>(msg.getData().size());
            for (Map.Entry<String, Object> entry : msg.getData().entrySet()) {
                DeviceData data = new DeviceData();
                data.setDeviceId(msg.getDeviceId());
                data.setDeviceCode(deviceCode);
                data.setProductId(productId);
                data.setTenantId(tenantId);
                data.setUnit(nz(unitMap.get(entry.getKey())));
                data.setDataType(entry.getKey());
                data.setDataValue(entry.getValue() == null ? "" : String.valueOf(entry.getValue()));
                data.setEventTime(eventTime);
                dataList.add(data);
            }
            dataCollectionService.batchUploadData(dataList);
            log.info("属性上报落库成功: deviceId={}, count={}", msg.getDeviceId(), dataList.size());
        } catch (Exception e) {
            log.error("消费属性上报失败: message={}, error={}", message, e.getMessage(), e);
        }
    }

    /**
     * 消费设备事件上报
     */
    @KafkaListener(topics = "${kafka.topic.event-report:iot.device.event.report}",
            groupId = "${kafka.group.id:data-collection-group}")
    public void consumeEventReport(String message) {
        log.debug("收到事件上报: {}", message);
        try {
            EventReportMessage msg = objectMapper.readValue(message, EventReportMessage.class);
            DeviceEvent event = new DeviceEvent();
            event.setDeviceId(msg.getDeviceId());
            event.setEventId(msg.getEventId());
            event.setEventName(msg.getEventName());
            event.setEventType(msg.getEventType());
            event.setSeverity(msg.getSeverity());
            event.setMessage(msg.getMessage());
            event.setParams(msg.getParams() == null ? "" : JsonUtils.toJson(msg.getParams()));
            event.setEventTime(toLocalDateTime(msg.getTimestamp()));
            deviceEventService.save(event);
            log.info("事件上报落库成功: deviceId={}, eventId={}", msg.getDeviceId(), msg.getEventId());
        } catch (Exception e) {
            log.error("消费事件上报失败: message={}, error={}", message, e.getMessage(), e);
        }
    }

    /**
     * 毫秒时间戳 → LocalDateTime（为空时取当前时间）
     */
    private LocalDateTime toLocalDateTime(Long timestamp) {
        long ts = timestamp != null ? timestamp : System.currentTimeMillis();
        // 统一用 Asia/Shanghai(UTC+8)，与 ClickHouseAdapter 的 now() 对齐
        return LocalDateTime.ofInstant(Instant.ofEpochMilli(ts), java.time.ZoneId.of("Asia/Shanghai"));
    }

    /** null 转空串 */
    private String nz(String s) {
        return s != null ? s : "";
    }
}
