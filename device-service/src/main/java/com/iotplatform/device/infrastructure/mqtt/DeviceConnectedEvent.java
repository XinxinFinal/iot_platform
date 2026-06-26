package com.iotplatform.device.infrastructure.mqtt;

import org.springframework.context.ApplicationEvent;

/**
 * 设备上线 Spring 事件
 * 用于将 MQTT 回调线程与物模型下发逻辑解耦：
 * 监听器收到上线事件后发布此事件，由异步监听器执行下发，避免在 Paho 回调线程内 publish 导致死锁。
 */
public class DeviceConnectedEvent extends ApplicationEvent {

    private final String deviceId;

    public DeviceConnectedEvent(Object source, String deviceId) {
        super(source);
        this.deviceId = deviceId;
    }

    public String getDeviceId() {
        return deviceId;
    }
}
