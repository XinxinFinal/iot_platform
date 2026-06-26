package com.iotplatform.datacollection.application.client;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * 设备基础信息（用于上报数据落库时回填）
 *
 * @author IoT Platform
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class DeviceMeta {

    /** 设备编码 */
    private String deviceCode;

    /** 产品ID */
    private String productId;

    /** 租户ID */
    private Long tenantId;
}
