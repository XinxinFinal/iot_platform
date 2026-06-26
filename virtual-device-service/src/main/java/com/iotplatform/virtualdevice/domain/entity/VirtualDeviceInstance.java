package com.iotplatform.virtualdevice.domain.entity;

import com.iotplatform.virtualdevice.infrastructure.protocol.DeviceProtocolAdapter;
import com.iotplatform.virtualdevice.interfaces.dto.ThingModelDTO;
import lombok.Data;

import java.io.Serializable;
import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.atomic.AtomicLong;

/**
 * 虚拟设备运行上下文
 * 支持Redis缓存存储
 */
@Data
public class VirtualDeviceInstance implements Serializable {

    private static final long serialVersionUID = 1L;

    /** 设备ID（关联 device-service） */
    private String deviceId;

    /** 设备编码 */
    private String deviceCode;

    /** 产品ID */
    private String productId;

    /** 租户ID */
    private Long tenantId;

    /** 协议类型：MQTT/COAP/HTTP/MODBUS */
    private String protocol;

    /** 云平台网关地址 */
    private String host;

    /** 端口 */
    private Integer port;

    /** 状态：ONLINE/OFFLINE */
    private String status;

    /** 模拟是否运行中 */
    private Boolean isRunning = false;

    /** 数据上报间隔（毫秒） */
    private Long intervalMs;

    /** 上报模式：AUTO(自动定时上报) / MANUAL(仅手动触发上报)，默认 AUTO */
    private String reportMode = "AUTO";

    /** 自动上报间隔（秒），默认 5 */
    private Integer reportIntervalSeconds = 5;

    /** 模拟策略：FIXED/RANDOM/SINE/STAIR */
    private String strategy;

    /** 各DP点配置（JSON） */
    private String configJson;

    /** 产品物模型列表 */
    private List<ThingModelDTO> thingModels;

    /** 协议适配器（仅运行时使用，不持久化） */
    private transient DeviceProtocolAdapter adapter;

    /** 计数器（用于模拟数据生成） */
    private transient AtomicLong counter = new AtomicLong(0);

    /** 连接时间 */
    private LocalDateTime connectedAt;

    /** 最后上报时间 */
    private LocalDateTime lastReportAt;

    /** 创建时间 */
    private LocalDateTime createdTime;

    /** 凭证ID */
    private String credentialsId;

    /** MQTT用户名 */
    private String mqttUsername;

    /** MQTT密码 */
    private String mqttPassword;

    /** MQTT ClientID */
    private String mqttClientId;

    /** 阿里三要素 - ProductKey */
    private String productKey;

    /** 阿里三要素 - DeviceName(=deviceCode) */
    private String deviceName;

    /** 阿里三要素 - DeviceSecret */
    private String deviceSecret;

    /** Topic配置Map（type -> topicValue） */
    private Map<String, String> topicConfig;

    /**
     * 获取Topic值
     */
    public String getTopic(String topicType) {
        return getTopicConfig().get(topicType);
    }

    /**
     * 设置Topic值
     */
    public void setTopic(String topicType, String topicValue) {
        getTopicConfig().put(topicType, topicValue);
    }

    /**
     * 获取Topic配置Map（懒加载初始化）
     */
    public Map<String, String> getTopicConfig() {
        if (topicConfig == null) {
            topicConfig = new HashMap<>();
        }
        return topicConfig;
    }

    /**
     * 获取属性上报Topic
     */
    public String getPropertyUpTopic() {
        return getTopicConfig().get("PROPERTY_UP");
    }

    /**
     * 获取属性下发Topic
     */
    public String getPropertyDownTopic() {
        return getTopicConfig().get("PROPERTY_DOWN");
    }

    /**
     * 获取命令上行Topic
     */
    public String getCommandUpTopic() {
        return getTopicConfig().get("COMMAND_UP");
    }

    /**
     * 获取命令下行Topic
     */
    public String getCommandDownTopic() {
        return getTopicConfig().get("COMMAND_DOWN");
    }

    /**
     * 获取影子更新Topic
     */
    public String getShadowUpdateTopic() {
        return getTopicConfig().get("SHADOW_UPDATE");
    }

    /**
     * 获取物模型推送Topic
     */
    public String getThingModelPushTopic() {
        return getTopicConfig().get("THING_MODEL_PUSH");
    }

    /**
     * 设置属性上报Topic
     */
    public void setPropertyUpTopic(String topicValue) {
        getTopicConfig().put("PROPERTY_UP", topicValue);
    }

    /**
     * 设置属性下发Topic
     */
    public void setPropertyDownTopic(String topicValue) {
        getTopicConfig().put("PROPERTY_DOWN", topicValue);
    }
}