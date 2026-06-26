package com.iotplatform.datacollection.domain.repository;

import com.iotplatform.datacollection.domain.entity.DeviceEvent;

import java.time.LocalDateTime;
import java.util.List;

/**
 * 设备事件仓储接口
 *
 * @author IoT Platform
 */
public interface DeviceEventRepository {

    /**
     * 保存设备事件
     */
    void save(DeviceEvent event);

    /**
     * 查询设备事件（按时间区间 + 严重程度）
     */
    List<DeviceEvent> query(String deviceId, LocalDateTime start, LocalDateTime end, String severity);
}
