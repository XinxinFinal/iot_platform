package com.iotplatform.device.interfaces.controller;

import com.iotplatform.device.application.service.DeviceCommandService;
import com.iotplatform.device.interfaces.dto.request.DeviceCommandRequest;
import com.iotplatform.framework.common.result.Result;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.*;

/**
 * 设备指令下发控制器（平台 → 设备）
 *
 * @author IoT Platform
 */
@Slf4j
@RestController
@RequestMapping("/api/v1/devices")
@RequiredArgsConstructor
public class DeviceCommandController {

    private final DeviceCommandService deviceCommandService;

    /**
     * 下发控制指令到设备（属性设置 / 服务调用），真实设备与虚拟设备通用
     *
     * @return 实际下发的完整报文(IoTMessage JSON)
     */
    @PostMapping("/{deviceId}/command")
    public Result<String> sendCommand(@PathVariable("deviceId") String deviceId,
                                      @RequestBody DeviceCommandRequest request) {
        log.info("下发设备指令请求, deviceId={}, type={}, identifier={}",
                deviceId, request.getType(), request.getIdentifier());
        String payload = deviceCommandService.sendCommand(
                deviceId, request.getType(), request.getIdentifier(), request.getValue(), request.getParams());
        return Result.success(payload);
    }
}
