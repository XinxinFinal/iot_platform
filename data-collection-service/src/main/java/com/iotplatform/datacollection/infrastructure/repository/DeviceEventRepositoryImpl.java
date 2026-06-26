package com.iotplatform.datacollection.infrastructure.repository;

import com.iotplatform.datacollection.domain.entity.DeviceEvent;
import com.iotplatform.datacollection.domain.repository.DeviceEventRepository;
import com.iotplatform.datacollection.infrastructure.timeseries.TimeSeriesDatabaseFactory;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;

/**
 * 设备事件仓储实现（落时序数据库）
 *
 * @author IoT Platform
 */
@Slf4j
@Repository
@RequiredArgsConstructor
public class DeviceEventRepositoryImpl implements DeviceEventRepository {

    private final TimeSeriesDatabaseFactory timeSeriesDatabaseFactory;

    @Override
    public void save(DeviceEvent event) {
        log.debug("保存设备事件到时序数据库: deviceId={}, eventId={}", event.getDeviceId(), event.getEventId());
        timeSeriesDatabaseFactory.getDefaultAdapter().insertEvent(event);
    }

    @Override
    public List<DeviceEvent> query(String deviceId, LocalDateTime start, LocalDateTime end, String severity) {
        return timeSeriesDatabaseFactory.getDefaultAdapter().queryEvent(deviceId, start, end, severity);
    }
}
