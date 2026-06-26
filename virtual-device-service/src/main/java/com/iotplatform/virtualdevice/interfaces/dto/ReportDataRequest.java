package com.iotplatform.virtualdevice.interfaces.dto;

import lombok.Data;

import java.util.Map;

/**
 * 手动上报数据请求（调试用）
 * 模拟设备按功能点（物模型属性）手动上报数据到云平台
 */
@Data
public class ReportDataRequest {

    /** 上报的属性键值对：identifier -> value */
    private Map<String, Object> properties;
}
