package com.iotplatform.virtualdevice.infrastructure.protocol;

import com.iotplatform.virtualdevice.interfaces.dto.ThingModelDTO;

import java.util.List;

/**
 * 设备协议适配器接口
 */
public interface DeviceProtocolAdapter {

    /**
     * 连接设备
     */
    void connect();

    /**
     * 断开连接
     */
    void disconnect();

    /**
     * 上报属性数据
     */
    void reportAttr(String identifier, Object value, String quality);

    /**
     * 批量上报属性数据
     */
    void reportAttrBatch(List<AttrReportData> attrList);

    /**
     * 接收命令
     */
    void onCommand(Command cmd, CommandCallback callback);

    /**
     * 更新影子
     */
    void updateShadow(ShadowState state);

    /**
     * 发送心跳
     */
    void heartbeat();

    /**
     * 是否已连接
     */
    boolean isConnected();

    /**
     * 属性上报数据
     */
    class AttrReportData {
        private String identifier;
        private Object value;
        private String quality = "GOOD";

        public AttrReportData() {}

        public AttrReportData(String identifier, Object value, String quality) {
            this.identifier = identifier;
            this.value = value;
            this.quality = quality;
        }

        public String getIdentifier() { return identifier; }
        public void setIdentifier(String identifier) { this.identifier = identifier; }
        public Object getValue() { return value; }
        public void setValue(Object value) { this.value = value; }
        public String getQuality() { return quality; }
        public void setQuality(String quality) { this.quality = quality; }
    }
}