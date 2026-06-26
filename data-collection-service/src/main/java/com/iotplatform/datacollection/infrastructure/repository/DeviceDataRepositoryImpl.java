package com.iotplatform.datacollection.infrastructure.repository;

import com.iotplatform.datacollection.domain.entity.DeviceData;
import com.iotplatform.datacollection.domain.repository.DeviceDataRepository;
import com.iotplatform.datacollection.infrastructure.timeseries.TimeSeriesDatabaseFactory;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;

/**
 * 设备数据仓储实现
 *
 * @author IoT Platform
 * @date 2026-05-10
 */
@Slf4j
@Repository
@RequiredArgsConstructor
public class DeviceDataRepositoryImpl implements DeviceDataRepository {

    private final TimeSeriesDatabaseFactory timeSeriesDatabaseFactory;

    @Override
    public void save(DeviceData data) {
        log.debug("保存设备数据到时序数据库: deviceId={}, dataType={}", data.getDeviceId(), data.getDataType());
        timeSeriesDatabaseFactory.getDefaultAdapter().insert(data);
    }

    @Override
    public void batchSave(List<DeviceData> dataList) {
        if (dataList == null || dataList.isEmpty()) {
            return;
        }
        log.debug("批量保存设备数据到时序数据库: count={}", dataList.size());
        timeSeriesDatabaseFactory.getDefaultAdapter().batchInsert(dataList);
    }

    @Override
    public List<DeviceData> queryByDeviceId(String deviceId, LocalDateTime start, LocalDateTime end) {
        log.debug("查询设备数据: deviceId={}, start={}, end={}", deviceId, start, end);
        return timeSeriesDatabaseFactory.getDefaultAdapter().query(deviceId, start, end);
    }
}