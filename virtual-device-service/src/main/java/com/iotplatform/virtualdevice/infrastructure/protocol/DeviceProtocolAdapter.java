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
     *
     * @return 实际发送的完整消息(IoTMessage JSON)，未发送时返回 null
     */
    String reportAttrBatch(List<AttrReportData> attrList);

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
     * 订阅物模型数据
     */
    void onThingModel(ThingModelCallback callback);

    /**
     * 订阅物模型数据（指定Topic）
     */
    default void onThingModel(String topic, ThingModelCallback callback) {
        // 默认实现调用无参版本，子类可覆盖
        onThingModel(callback);
    }

    /**
     * 接收命令（指定Topic）
     */
    default void onCommand(String topic, Command cmd, CommandCallback callback) {
        // 默认实现调用无参版本，子类可覆盖
        onCommand(cmd, callback);
    }

    /**
     * 订阅任意下行Topic（通用），按Topic精确路由回调
     * 默认空实现，支持订阅的协议（如MQTT）覆盖此方法
     */
    default void subscribe(String topic, DownlinkCallback callback) {
        // 默认不支持，子类按需覆盖
    }

    /**
     * 发布下行消息到指定Topic（调试下发用）
     * 由平台侧模拟下发，将指令发布到设备订阅的下行Topic。
     * 默认不支持，支持发布的协议（如MQTT）覆盖此方法
     */
    default void publishDownlink(String topic, String payload) {
        // 默认不支持，子类按需覆盖
    }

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