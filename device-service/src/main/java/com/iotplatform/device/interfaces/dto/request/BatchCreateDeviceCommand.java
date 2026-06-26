package com.iotplatform.device.interfaces.dto.request;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import lombok.Data;

import java.util.List;

/**
 * 批量创建设备请求
 */
@Data
public class BatchCreateDeviceCommand {

    @NotBlank(message = "产品ID不能为空")
    private String productId;

    @NotEmpty(message = "设备列表不能为空")
    @Valid
    private List<DeviceItem> devices;

    /** 设备分组ID（可选） */
    private String groupId;

    /** 默认设备类型 */
    private String deviceType = "DIRECT";

    /** 默认连接协议 */
    private String protocol = "MQTT";

    /** 是否虚拟设备（默认 false） */
    private Boolean isVirtual = false;

    /**
     * 设备项
     */
    @Data
    public static class DeviceItem {

        @NotBlank(message = "设备名称不能为空")
        private String deviceName;

        @NotBlank(message = "设备编码不能为空")
        private String deviceCode;

        /** 设备类型：DIRECT=直连，GATEWAY=网关子设备 */
        private String deviceType;

        /** 连接协议：MQTT，HTTP，COAP */
        private String protocol;

        /** 设备描述 */
        private String description;

        /** 是否虚拟设备（可选，默认继承父级） */
        private Boolean isVirtual;
    }
}