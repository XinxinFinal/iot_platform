package com.iotplatform.aidiagnosis.infrastructure.feign;

import com.iotplatform.aidiagnosis.infrastructure.feign.dto.DeviceVO;
import com.iotplatform.aidiagnosis.infrastructure.feign.dto.ThingModelVO;
import com.iotplatform.framework.common.result.Result;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestParam;

import java.util.List;

/**
 * 调 device-service 查询设备和物模型。
 *
 * @author IoT Platform
 */
@FeignClient(name = "device-service", path = "/api/v1")
public interface DeviceMetaClient {

    @GetMapping("/devices/{id}")
    Result<DeviceVO> getDevice(@PathVariable("id") String id);

    @GetMapping("/devices/code/{deviceCode}")
    Result<DeviceVO> getDeviceByCode(@PathVariable("deviceCode") String deviceCode);

    @GetMapping("/products/{productId}/thing-models")
    Result<List<ThingModelVO>> listThingModels(@PathVariable("productId") String productId,
                                               @RequestParam("type") String type);
}
