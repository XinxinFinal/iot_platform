package com.iotplatform.datacollection.application.service;

import com.iotplatform.datacollection.domain.entity.DeviceData;
import com.iotplatform.datacollection.domain.repository.DeviceDataRepository;
import com.iotplatform.datacollection.infrastructure.timeseries.TimeSeriesDatabaseFactory;
import com.iotplatform.framework.common.util.IdGenerator;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;

/**
 * 数据采集服务
 *
 * @author IoT Platform
 * @date 2026-05-10
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class DataCollectionService {

    private final DeviceDataRepository deviceDataRepository;
    private final TimeSeriesDatabaseFactory timeSeriesDatabaseFactory;

    /**
     * 初始化时序数据库表
     */
    public void initTimeSeriesTable() {
        log.info("初始化时序数据库表, type={}", timeSeriesDatabaseFactory.getCurrentType());
        timeSeriesDatabaseFactory.getDefaultAdapter().createTableIfNotExists();
        timeSeriesDatabaseFactory.getDefaultAdapter().createEventTableIfNotExists();
    }

    /**
     * 上报单条设备数据
     */
    public void uploadData(DeviceData data) {
        if (data.getId() == null) {
            data.setId(IdGenerator.nextIdStr());
        }
        if (data.getCreateTime() == null) {
            data.setCreateTime(LocalDateTime.now());
        }
        log.info("接收设备数据: deviceId={}, dataType={}, dataValue={}",
                data.getDeviceId(), data.getDataType(), data.getDataValue());
        deviceDataRepository.save(data);
    }

    /**
     * 批量上报设备数据
     */
    public void batchUploadData(List<DeviceData> dataList) {
        if (dataList == null || dataList.isEmpty()) {
            return;
        }
        for (DeviceData data : dataList) {
            if (data.getId() == null) {
                data.setId(IdGenerator.nextIdStr());
            }
            if (data.getCreateTime() == null) {
                data.setCreateTime(LocalDateTime.now());
            }
        }
        log.info("批量接收设备数据: count={}", dataList.size());
        deviceDataRepository.batchSave(dataList);
    }

    /**
     * 查询设备历史数据
     */
    public List<DeviceData> queryDeviceData(String deviceId, LocalDateTime start, LocalDateTime end) {
        log.debug("查询设备历史数据: deviceId={}, start={}, end={}", deviceId, start, end);
        return deviceDataRepository.queryByDeviceId(deviceId, start, end);
    }
}