package com.iotplatform.datacollection.interfaces.controller;

import com.iotplatform.datacollection.application.service.DataCollectionService;
import com.iotplatform.datacollection.application.service.DeviceEventService;
import com.iotplatform.datacollection.domain.entity.DeviceData;
import com.iotplatform.datacollection.domain.entity.DeviceEvent;
import com.iotplatform.datacollection.interfaces.dto.DeviceDataBatchRequest;
import com.iotplatform.datacollection.interfaces.dto.DeviceDataRequest;
import com.iotplatform.datacollection.interfaces.dto.DeviceDataResponse;
import com.iotplatform.framework.common.result.PageResult;
import com.iotplatform.framework.common.result.Result;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;
import java.time.ZoneId;
import java.time.ZonedDateTime;
import java.util.List;
import java.util.stream.Collectors;

/**
 * 数据采集控制器
 *
 * @author IoT Platform
 * @date 2026-05-10
 */
@Slf4j
@RestController
@RequestMapping("/api/v1/data")
@RequiredArgsConstructor
public class DataCollectionController {

    private final DataCollectionService dataCollectionService;
    private final DeviceEventService deviceEventService;

    /**
     * 上报单条设备数据
     */
    @PostMapping("/upload")
    public Result<Void> uploadData(@Valid @RequestBody DeviceDataRequest request) {
        DeviceData data = convertToEntity(request);
        dataCollectionService.uploadData(data);
        return Result.success();
    }

    /**
     * 批量上报设备数据
     */
    @PostMapping("/batch-upload")
    public Result<Void> batchUploadData(@Valid @RequestBody DeviceDataBatchRequest request) {
        List<DeviceData> dataList = request.getDataList().stream()
                .map(this::convertToEntity)
                .collect(Collectors.toList());
        dataCollectionService.batchUploadData(dataList);
        return Result.success();
    }

    /**
     * 查询设备历史数据
     */
    @GetMapping("/{deviceId}")
    public Result<PageResult<DeviceDataResponse>> queryDeviceData(
            @PathVariable("deviceId") String deviceId,
            @RequestParam(required = false) LocalDateTime start,
            @RequestParam(required = false) LocalDateTime end) {

        if (start == null) {
            start = ZonedDateTime.now(ZoneId.of("Asia/Shanghai")).toLocalDateTime().minusDays(1);
        }
        if (end == null) {
            end = ZonedDateTime.now(ZoneId.of("Asia/Shanghai")).toLocalDateTime();
        }

        List<DeviceData> dataList = dataCollectionService.queryDeviceData(deviceId, start, end);
        List<DeviceDataResponse> responseList = dataList.stream()
                .map(this::convertToResponse)
                .collect(Collectors.toList());

        return Result.success(PageResult.of(responseList, dataList.size(), 1, Math.max(1, responseList.size())));
    }

    /**
     * 初始化时序数据库表
     */
    @PostMapping("/init-table")
    public Result<Void> initTable() {
        dataCollectionService.initTimeSeriesTable();
        return Result.success();
    }

    /**
     * 查询设备事件
     */
    @GetMapping("/events/{deviceId}")
    public Result<List<DeviceEvent>> queryDeviceEvents(
            @PathVariable("deviceId") String deviceId,
            @RequestParam(required = false) LocalDateTime start,
            @RequestParam(required = false) LocalDateTime end,
            @RequestParam(required = false) String severity) {
        if (start == null) start = ZonedDateTime.now(ZoneId.of("Asia/Shanghai")).toLocalDateTime().minusDays(1);
        if (end == null) end = ZonedDateTime.now(ZoneId.of("Asia/Shanghai")).toLocalDateTime();
        List<DeviceEvent> events = deviceEventService.queryEvents(deviceId, start, end, severity);
        return Result.success(events);
    }

    private DeviceData convertToEntity(DeviceDataRequest request) {
        DeviceData data = new DeviceData();
        data.setDeviceId(request.getDeviceId());
        data.setDeviceCode(request.getDeviceCode());
        data.setProductId(request.getProductId());
        data.setTenantId(request.getTenantId());
        data.setDataType(request.getDataType());
        data.setDataValue(request.getDataValue());
        data.setUnit(request.getUnit());
        data.setEventTime(request.getEventTime() != null ? request.getEventTime() : ZonedDateTime.now(ZoneId.of("Asia/Shanghai")).toLocalDateTime());
        return data;
    }

    private DeviceDataResponse convertToResponse(DeviceData data) {
        return DeviceDataResponse.builder()
                .id(data.getId())
                .deviceId(data.getDeviceId())
                .deviceCode(data.getDeviceCode())
                .productId(data.getProductId())
                .tenantId(data.getTenantId())
                .dataType(data.getDataType())
                .dataValue(data.getDataValue())
                .unit(data.getUnit())
                .eventTime(data.getEventTime())
                .createTime(data.getCreateTime())
                .build();
    }
}