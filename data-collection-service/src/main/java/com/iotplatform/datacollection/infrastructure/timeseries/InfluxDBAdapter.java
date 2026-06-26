package com.iotplatform.datacollection.infrastructure.timeseries;

import com.iotplatform.datacollection.domain.entity.DeviceData;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

/**
 * InfluxDB 时序数据库适配器（预留实现）
 *
 * @author IoT Platform
 * @date 2026-05-10
 */
@Slf4j
@Component("influxdbAdapter")
public class InfluxDBAdapter implements TimeSeriesAdapter {

    @Value("${timeseries.influxdb.url:http://localhost:8086}")
    private String url;

    @Value("${timeseries.influxdb.token:}")
    private String token;

    @Value("${timeseries.influxdb.org:}")
    private String organization;

    @Value("${timeseries.influxdb.bucket:}")
    private String bucket;

    @Override
    public void insert(DeviceData data) {
        // TODO: 实现InfluxDB插入逻辑
        log.warn("InfluxDB adapter insert not implemented yet");
        throw new UnsupportedOperationException("InfluxDB adapter is not implemented yet");
    }

    @Override
    public void batchInsert(List<DeviceData> dataList) {
        // TODO: 实现InfluxDB批量插入逻辑
        log.warn("InfluxDB adapter batchInsert not implemented yet");
        throw new UnsupportedOperationException("InfluxDB adapter is not implemented yet");
    }

    @Override
    public List<DeviceData> query(String deviceId, LocalDateTime start, LocalDateTime end) {
        // TODO: 实现InfluxDB查询逻辑
        log.warn("InfluxDB adapter query not implemented yet");
        throw new UnsupportedOperationException("InfluxDB adapter is not implemented yet");
    }

    @Override
    public void createTableIfNotExists() {
        // TODO: 实现InfluxDB建表逻辑
        log.warn("InfluxDB adapter createTableIfNotExists not implemented yet");
        throw new UnsupportedOperationException("InfluxDB adapter is not implemented yet");
    }

    @Override
    public String getType() {
        return "influxdb";
    }
}