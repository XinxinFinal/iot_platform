package com.iotplatform.ruleengine.infrastructure.feign;

import com.iotplatform.framework.common.result.Result;
import com.iotplatform.ruleengine.infrastructure.feign.dto.DeviceVO;
import com.iotplatform.ruleengine.infrastructure.feign.dto.ThingModelVO;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestParam;

import java.util.List;

/**
 * 调 device-service：查设备与物模型（AI 接地用）。
 *
 * @author IoT Platform
 */
@FeignClient(name = "device-service", path = "/api/v1")
public interface DeviceMetaClient {

    @GetMapping("/devices/{id}")
    Result<DeviceVO> getDevice(@PathVariable("id") String id);

    @GetMapping("/products/{productId}/thing-models")
    Result<List<ThingModelVO>> listThingModels(@PathVariable("productId") String productId,
                                               @RequestParam("type") String type);
}
