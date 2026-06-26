package com.iotplatform.datacollection.application.service;

import com.iotplatform.datacollection.domain.entity.DeviceEvent;
import com.iotplatform.datacollection.domain.repository.DeviceEventRepository;
import com.iotplatform.framework.common.util.IdGenerator;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;

/**
 * 设备事件服务
 *
 * @author IoT Platform
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class DeviceEventService {

    private final DeviceEventRepository deviceEventRepository;

    /**
     * 保存设备事件
     */
    public void save(DeviceEvent event) {
        if (event.getId() == null) {
            event.setId(IdGenerator.nextIdStr());
        }
        if (event.getCreateTime() == null) {
            event.setCreateTime(LocalDateTime.now());
        }
        log.info("接收设备事件: deviceId={}, eventId={}, eventType={}",
                event.getDeviceId(), event.getEventId(), event.getEventType());
        deviceEventRepository.save(event);
    }

    /**
     * 查询设备事件
     */
    public List<DeviceEvent> queryEvents(String deviceId, LocalDateTime start, LocalDateTime end, String severity) {
        return deviceEventRepository.query(deviceId, start, end, severity);
    }
}
