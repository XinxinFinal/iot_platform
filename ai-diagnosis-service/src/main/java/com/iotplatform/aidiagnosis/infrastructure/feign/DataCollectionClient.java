package com.iotplatform.aidiagnosis.infrastructure.feign;

import com.iotplatform.aidiagnosis.infrastructure.feign.dto.DeviceDataResponse;
import com.iotplatform.aidiagnosis.infrastructure.feign.dto.DeviceEventDTO;
import com.iotplatform.aidiagnosis.infrastructure.feign.dto.PageResultDTO;
import com.iotplatform.framework.common.result.Result;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestParam;

import java.time.LocalDateTime;
import java.util.List;

/**
 * 调 data-collection-service 查询最近运行数据和事件。
 *
 * @author IoT Platform
 */
@FeignClient(name = "data-collection-service", path = "/api/v1/data")
public interface DataCollectionClient {

    @GetMapping("/{deviceId}")
    Result<PageResultDTO<DeviceDataResponse>> queryDeviceData(
            @PathVariable("deviceId") String deviceId,
            @RequestParam("start") @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime start,
            @RequestParam("end") @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime end);

    @GetMapping("/events/{deviceId}")
    Result<List<DeviceEventDTO>> queryDeviceEvents(
            @PathVariable("deviceId") String deviceId,
            @RequestParam("start") @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime start,
            @RequestParam("end") @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime end,
            @RequestParam(value = "severity", required = false) String severity);
}
