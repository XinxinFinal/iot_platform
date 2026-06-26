package com.iotplatform.virtualdevice.infrastructure.protocol;

import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import java.util.List;

/**
 * CoAP 协议适配器（模拟实现）
 */
@Slf4j
@Component
public class CoapAdapter implements DeviceProtocolAdapter {

    private String host;
    private int port;
    private String deviceId;
    private boolean connected = false;

    public CoapAdapter() {
    }

    public CoapAdapter(String host, int port, String deviceId) {
        this.host = host;
        this.port = port;
        this.deviceId = deviceId;
    }

    @Override
    public void connect() {
        connected = true;
        log.info("CoAP 连接成功(模拟): host={}, port={}, deviceId={}", host, port, deviceId);
    }

    @Override
    public void disconnect() {
        connected = false;
        log.info("CoAP 断开连接(模拟)");
    }

    @Override
    public void reportAttr(String identifier, Object value, String quality) {
        if (!connected) {
            log.warn("CoAP 未连接，无法上报属性");
            return;
        }
        String uri = String.format("coap://%s:%d/%s/device/attr/report", host, port, deviceId);
        log.debug("CoAP 上报属性(模拟): uri={}, identifier={}, value={}", uri, identifier, value);
    }

    @Override
    public String reportAttrBatch(List<AttrReportData> attrList) {
        if (!connected) {
            log.warn("CoAP 未连接，无法批量上报属性");
            return null;
        }
        log.info("CoAP 批量上报属性(模拟): count={}", attrList.size());
        return null;
    }

    @Override
    public void onCommand(Command cmd, CommandCallback callback) {
        log.info("CoAP 订阅命令(模拟): deviceId={}", deviceId);
        if (callback != null) {
            callback.onSuccess("命令接收成功");
        }
    }

    @Override
    public void updateShadow(ShadowState state) {
        if (!connected) {
            log.warn("CoAP 未连接，无法更新影子");
            return;
        }
        log.debug("CoAP 更新影子(模拟): deviceId={}", deviceId);
    }

    @Override
    public void heartbeat() {
        if (!connected) {
            return;
        }
        String uri = String.format("coap://%s:%d/%s/device/heartbeat", host, port, deviceId);
        log.debug("CoAP 发送心跳(模拟): uri={}", uri);
    }

    @Override
    public boolean isConnected() {
        return connected;
    }

    @Override
    public void onThingModel(ThingModelCallback callback) {
        log.info("CoAP 不支持物模型订阅(模拟): deviceId={}", deviceId);
    }
}