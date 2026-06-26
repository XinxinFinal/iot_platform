package com.iotplatform.device.interfaces.dto.response;

import lombok.Data;

/**
 * 设备响应VO
 */
@Data
public class DeviceVO {

    private String id;

    private String deviceName;

    private String deviceCode;

    /** 设备序列号（出厂烧录） */
    private String sn;

    private String productId;

    private Long tenantId;

    private String status;

    private String deviceType;

    private String protocol;

    private String lastOnlineTime;

    private String description;

    private String createdTime;

    /** 是否虚拟设备 */
    private Boolean isVirtual;

    /** 虚拟设备配置（JSON） */
    private String virtualConfig;

    /** authKey（出厂烧录的设备身份密钥） */
    private String authKey;
}
