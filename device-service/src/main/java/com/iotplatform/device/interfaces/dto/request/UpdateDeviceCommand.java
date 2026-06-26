package com.iotplatform.device.interfaces.dto.request;

import jakarta.validation.constraints.NotBlank;
import lombok.Data;

/**
 * 更新设备请求
 */
@Data
public class UpdateDeviceCommand {

    /** 设备ID（从路径参数获取，不需要校验） */
    private String id;

    private String deviceName;

    private String deviceType;

    private String description;
}
