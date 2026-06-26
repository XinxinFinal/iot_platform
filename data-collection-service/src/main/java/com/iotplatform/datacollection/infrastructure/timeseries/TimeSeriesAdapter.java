package com.iotplatform.datacollection.infrastructure.timeseries;

import com.iotplatform.datacollection.domain.entity.DeviceData;
import com.iotplatform.datacollection.domain.entity.DeviceEvent;

import java.time.LocalDateTime;
import java.util.List;
import org.slf4j.LoggerFactory;

/**
 * 时序数据库适配器接口
 *
 * @author IoT Platform
 * @date 2026-05-10
 */
public interface TimeSeriesAdapter {

    /**
     * 插入单条数据
     */
    void insert(DeviceData data);

    /**
     * 批量插入数据
     */
    void batchInsert(List<DeviceData> dataList);

    /**
     * 查询设备数据
     */
    List<DeviceData> query(String deviceId, LocalDateTime start, LocalDateTime end);

    /**
     * 创建表（如果不存在）
     */
    void createTableIfNotExists();

    /**
     * 获取适配器类型
     */
    String getType();

    // ===== 设备事件（默认空实现，由支持的适配器覆写，当前仅 ClickHouse） =====

    /**
     * 插入单条事件
     */
    default void insertEvent(DeviceEvent event) {
        LoggerFactory.getLogger(getClass()).warn("insertEvent not implemented for adapter type={}", getType());
    }

    /**
     * 批量插入事件
     */
    default void batchInsertEvent(List<DeviceEvent> events) {
        LoggerFactory.getLogger(getClass()).warn("batchInsertEvent not implemented for adapter type={}", getType());
    }

    /**
     * 创建事件表（如果不存在）
     */
    default void createEventTableIfNotExists() {
        LoggerFactory.getLogger(getClass()).warn("createEventTableIfNotExists not implemented for adapter type={}", getType());
    }

    /**
     * 查询设备事件
     */
    default List<DeviceEvent> queryEvent(String deviceId, LocalDateTime start, LocalDateTime end, String severity) {
        LoggerFactory.getLogger(getClass()).warn("queryEvent not implemented for adapter type={}", getType());
        return java.util.Collections.emptyList();
    }
}