package com.iotplatform.datacollection.domain.repository;

import com.iotplatform.datacollection.domain.entity.DeviceData;

import java.time.LocalDateTime;
import java.util.List;

/**
 * 设备数据仓储接口
 *
 * @author IoT Platform
 * @date 2026-05-10
 */
public interface DeviceDataRepository {

    /**
     * 保存设备数据到时序数据库
     */
    void save(DeviceData data);

    /**
     * 批量保存设备数据
     */
    void batchSave(List<DeviceData> dataList);

    /**
     * 查询设备数据
     */
    List<DeviceData> queryByDeviceId(String deviceId, LocalDateTime start, LocalDateTime end);
}