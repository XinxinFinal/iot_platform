package com.iotplatform.device.interfaces.dto.request;

import jakarta.validation.constraints.NotBlank;
import lombok.Data;

/**
 * 创建设备请求
 */
@Data
public class CreateDeviceCommand {

    @NotBlank(message = "设备名称不能为空")
    private String deviceName;

    @NotBlank(message = "设备编码不能为空")
    private String deviceCode;

    @NotBlank(message = "产品ID不能为空")
    private String productId;

    /** 租户ID */
    private Long tenantId;

    /** 设备类型：DIRECT=直连，GATEWAY=网关子设备 */
    private String deviceType = "DIRECT";

    /** 连接协议：MQTT，HTTP，COAP */
    private String protocol = "MQTT";

    /** 设备描述 */
    private String description;
}
