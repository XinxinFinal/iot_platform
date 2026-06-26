package com.iotplatform.virtualdevice.infrastructure.protocol;

import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import java.util.List;

/**
 * HTTP 协议适配器（模拟实现）
 */
@Slf4j
@Component
public class HttpAdapter implements DeviceProtocolAdapter {

    private String apiUrl;
    private String deviceId;
    private boolean connected = false;

    public HttpAdapter() {
    }

    public HttpAdapter(String apiUrl, String deviceId) {
        this.apiUrl = apiUrl;
        this.deviceId = deviceId;
    }

    @Override
    public void connect() {
        connected = true;
        log.info("HTTP 适配器初始化(模拟): apiUrl={}, deviceId={}", apiUrl, deviceId);
    }

    @Override
    public void disconnect() {
        connected = false;
        log.info("HTTP 适配器断开(模拟)");
    }

    @Override
    public void reportAttr(String identifier, Object value, String quality) {
        if (!connected) {
            log.warn("HTTP 未连接，无法上报属性");
            return;
        }
        String url = String.format("%s/%s/device/attr/report", apiUrl, deviceId);
        log.debug("HTTP 上报属性(模拟): url={}, identifier={}, value={}", url, identifier, value);
    }

    @Override
    public String reportAttrBatch(List<AttrReportData> attrList) {
        if (!connected) {
            log.warn("HTTP 未连接，无法批量上报属性");
            return null;
        }
        log.info("HTTP 批量上报属性(模拟): count={}", attrList.size());
        return null;
    }

    @Override
    public void onCommand(Command cmd, CommandCallback callback) {
        log.info("HTTP 适配器命令处理(模拟): deviceId={}", deviceId);
        if (callback != null) {
            callback.onSuccess("命令接收成功");
        }
    }

    @Override
    public void updateShadow(ShadowState state) {
        if (!connected) {
            log.warn("HTTP 未连接，无法更新影子");
            return;
        }
        log.debug("HTTP 更新影子(模拟): deviceId={}", deviceId);
    }

    @Override
    public void heartbeat() {
        if (!connected) {
            return;
        }
        String url = String.format("%s/%s/device/heartbeat", apiUrl, deviceId);
        log.debug("HTTP 发送心跳(模拟): url={}", url);
    }

    @Override
    public boolean isConnected() {
        return connected;
    }

    @Override
    public void onThingModel(ThingModelCallback callback) {
        log.info("HTTP 不支持物模型订阅(模拟): deviceId={}", deviceId);
    }
}