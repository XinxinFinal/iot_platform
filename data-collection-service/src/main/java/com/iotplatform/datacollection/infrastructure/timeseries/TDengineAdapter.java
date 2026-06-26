package com.iotplatform.datacollection.infrastructure.timeseries;

import com.iotplatform.datacollection.domain.entity.DeviceData;
import com.iotplatform.framework.common.util.IdGenerator;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

/**
 * TDengine 时序数据库适配器（预留实现）
 *
 * @author IoT Platform
 * @date 2026-05-10
 */
@Slf4j
@Component("tdengineAdapter")
public class TDengineAdapter implements TimeSeriesAdapter {

    @Value("${timeseries.tdengine.url:jdbc:taos://localhost:6030}")
    private String url;

    @Value("${timeseries.tdengine.username:root}")
    private String username;

    @Value("${timeseries.tdengine.password:taosdata}")
    private String password;

    private static final String TABLE_NAME = "device_data";

    @Override
    public void insert(DeviceData data) {
        // TODO: 实现TDengine插入逻辑
        log.warn("TDengine adapter insert not implemented yet");
        throw new UnsupportedOperationException("TDengine adapter is not implemented yet");
    }

    @Override
    public void batchInsert(List<DeviceData> dataList) {
        // TODO: 实现TDengine批量插入逻辑
        log.warn("TDengine adapter batchInsert not implemented yet");
        throw new UnsupportedOperationException("TDengine adapter is not implemented yet");
    }

    @Override
    public List<DeviceData> query(String deviceId, LocalDateTime start, LocalDateTime end) {
        // TODO: 实现TDengine查询逻辑
        log.warn("TDengine adapter query not implemented yet");
        throw new UnsupportedOperationException("TDengine adapter is not implemented yet");
    }

    @Override
    public void createTableIfNotExists() {
        // TODO: 实现TDengine建表逻辑
        log.warn("TDengine adapter createTableIfNotExists not implemented yet");
        throw new UnsupportedOperationException("TDengine adapter is not implemented yet");
    }

    @Override
    public String getType() {
        return "tdengine";
    }
}