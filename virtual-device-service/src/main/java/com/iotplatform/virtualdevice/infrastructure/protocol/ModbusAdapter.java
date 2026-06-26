package com.iotplatform.virtualdevice.infrastructure.protocol;

import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import java.util.List;

/**
 * Modbus 协议适配器（模拟实现）
 */
@Slf4j
@Component
public class ModbusAdapter implements DeviceProtocolAdapter {

    private String host;
    private int port;
    private int slaveId;
    private String deviceId;
    private boolean connected = false;

    public ModbusAdapter() {
    }

    public ModbusAdapter(String host, int port, int slaveId, String deviceId) {
        this.host = host;
        this.port = port;
        this.slaveId = slaveId;
        this.deviceId = deviceId;
    }

    @Override
    public void connect() {
        connected = true;
        log.info("Modbus 连接成功(模拟): host={}, port={}, slaveId={}, deviceId={}", host, port, slaveId, deviceId);
    }

    @Override
    public void disconnect() {
        connected = false;
        log.info("Modbus 断开连接(模拟)");
    }

    @Override
    public void reportAttr(String identifier, Object value, String quality) {
        if (!connected) {
            log.warn("Modbus 未连接，无法上报属性");
            return;
        }
        log.debug("Modbus 上报属性(模拟): identifier={}, value={}", identifier, value);
    }

    @Override
    public String reportAttrBatch(List<AttrReportData> attrList) {
        if (!connected) {
            log.warn("Modbus 未连接，无法批量上报属性");
            return null;
        }
        log.info("Modbus 批量上报属性(模拟): count={}", attrList.size());
        return null;
    }

    @Override
    public void onCommand(Command cmd, CommandCallback callback) {
        log.info("Modbus 适配器命令处理(模拟): deviceId={}", deviceId);
        if (callback != null) {
            callback.onSuccess("命令接收成功");
        }
    }

    @Override
    public void updateShadow(ShadowState state) {
        if (!connected) {
            log.warn("Modbus 未连接，无法更新影子");
            return;
        }
        log.debug("Modbus 更新影子(模拟): deviceId={}", deviceId);
    }

    @Override
    public void heartbeat() {
        log.debug("Modbus 保持连接(模拟)");
    }

    @Override
    public boolean isConnected() {
        return connected;
    }

    @Override
    public void onThingModel(ThingModelCallback callback) {
        log.info("Modbus 不支持物模型订阅(模拟): deviceId={}", deviceId);
    }
}