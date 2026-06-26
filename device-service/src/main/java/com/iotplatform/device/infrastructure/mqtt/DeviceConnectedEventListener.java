package com.iotplatform.device.infrastructure.mqtt;

import com.iotplatform.device.application.service.ThingModelPushService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.context.event.EventListener;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Component;

/**
 * 设备上线事件监听器
 * 异步处理设备上线事件，触发物模型下发。
 * 独立于 {@link MqttEventListener}，避免与下发服务形成循环依赖，
 * 且 @Async 保证下发逻辑不在 Paho 回调线程内执行。
 */
@Slf4j
@Component
@RequiredArgsConstructor
public class DeviceConnectedEventListener {

    private final ThingModelPushService thingModelPushService;

    @Async
    @EventListener
    public void onDeviceConnected(DeviceConnectedEvent event) {
        try {
            thingModelPushService.pushThingModelToDevice(event.getDeviceId());
        } catch (Exception e) {
            log.error("设备上线下发物模型失败: deviceId={}, error={}",
                    event.getDeviceId(), e.getMessage(), e);
        }
    }
}
