package com.iotplatform.virtualdevice.domain.entity;

import com.iotplatform.virtualdevice.infrastructure.protocol.DeviceProtocolAdapter;
import com.iotplatform.virtualdevice.interfaces.dto.ThingModelDTO;
import lombok.Data;

import java.time.LocalDateTime;
import java.util.List;
import java.util.concurrent.atomic.AtomicLong;

/**
 * 虚拟设备运行上下文（内存管理）
 */
@Data
public class VirtualDeviceInstance {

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

    /** 模拟策略：FIXED/RANDOM/SINE/STAIR */
    private String strategy;

    /** 各DP点配置（JSON） */
    private String configJson;

    /** 产品物模型列表 */
    private List<ThingModelDTO> thingModels;

    /** 协议适配器 */
    private DeviceProtocolAdapter adapter;

    /** 计数器（用于模拟数据生成） */
    private AtomicLong counter = new AtomicLong(0);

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

    /** 属性上报主题 */
    private String propertyUpTopic;

    /** 属性下发主题 */
    private String propertyDownTopic;
}