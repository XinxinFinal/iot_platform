package com.iotplatform.virtualdevice.interfaces.dto;

import lombok.Data;

/**
 * Topic配置DTO（从 device-service 获取）
 */
@Data
public class TopicConfigDTO {

    /** Topic类型 */
    private String type;

    /** Topic值 */
    private String value;

    /** 是否已同步到本地 */
    private Boolean synced;
}