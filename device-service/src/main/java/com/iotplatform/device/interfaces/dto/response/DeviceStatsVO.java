package com.iotplatform.device.interfaces.dto.response;

import lombok.Data;

/**
 * 设备统计响应VO
 */
@Data
public class DeviceStatsVO {

    /** 设备总数 */
    private Long total;

    /** 在线设备数 */
    private Long online;

    /** 离线设备数 */
    private Long offline;

    /** 产品数量 */
    private Long productCount;

    /** 告警数量 */
    private Long alertCount;
}