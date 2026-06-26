package com.iotplatform.device.interfaces.dto.response;

import lombok.Data;

/**
 * 设备影子响应VO
 */
@Data
public class DeviceShadowVO {

    private String id;

    private String deviceId;

    private String desired;

    private String reported;

    private Long version;

    private String createdTime;

    private String updatedTime;
}
