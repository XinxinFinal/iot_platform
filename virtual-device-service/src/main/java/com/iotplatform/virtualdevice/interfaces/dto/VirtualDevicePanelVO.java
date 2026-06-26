package com.iotplatform.virtualdevice.interfaces.dto;

import lombok.Data;

import java.util.List;
import java.util.Map;

/**
 * 虚拟设备面板数据VO
 * 用于前端物模型面板渲染
 */
@Data
public class VirtualDevicePanelVO {

    /** 设备ID */
    private String deviceId;

    /** 设备编码 */
    private String deviceCode;

    /** 设备名称 */
    private String deviceName;

    /** 产品ID */
    private String productId;

    /** 产品名称 */
    private String productName;

    /** 协议 */
    private String protocol;

    /** 运行状态：ONLINE/OFFLINE */
    private String status;

    /** 是否运行中 */
    private Boolean isRunning;

    /** 上报模式：AUTO/MANUAL */
    private String reportMode;

    /** 自动上报间隔（秒） */
    private Integer reportIntervalSeconds;

    /** 属性列表 */
    private List<PropertyVO> properties;

    /** 服务列表 */
    private List<ServiceVO> services;

    /** 事件列表 */
    private List<EventVO> events;

    /** 当前属性值 */
    private Map<String, Object> currentValues;

    /**
     * 属性VO
     */
    @Data
    public static class PropertyVO {
        private String id;
        private String identifier;
        private String name;
        private String dataType;
        private String unit;
        private Double min;
        private Double max;
        private Double step;
        private String defaultValue;
        private String dataTransferType;  // BOTH/UP_ONLY/DOWN_ONLY
        private String enumValues;        // 枚举值(JSON), 如 [{"label":"开启","value":1}]
        private String reportStrategy;
        private Integer reportInterval;
        private Object currentValue;
    }

    /**
     * 服务VO
     */
    @Data
    public static class ServiceVO {
        private String id;
        private String identifier;
        private String name;
        private String description;
        private List<ParamVO> inputParams;
        private List<ParamVO> outputParams;
    }

    /**
     * 参数VO
     */
    @Data
    public static class ParamVO {
        private String identifier;
        private String name;
        private String dataType;
        private String unit;
        private Double min;
        private Double max;
        private String defaultValue;
        private Boolean required;
    }

    /**
     * 事件VO
     */
    @Data
    public static class EventVO {
        private String id;
        private String identifier;
        private String name;
        private String type;        // info/warn/error/fault
        private String description;
    }
}
