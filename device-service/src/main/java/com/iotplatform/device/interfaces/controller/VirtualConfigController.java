package com.iotplatform.device.interfaces.controller;

import com.iotplatform.device.application.service.DeviceService;
import com.iotplatform.device.interfaces.dto.response.VirtualDeviceConfigVO;
import com.iotplatform.framework.common.result.Result;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

/**
 * 虚拟设备配置控制器
 */
@RestController
@RequestMapping("/api/v1/devices")
@RequiredArgsConstructor
public class VirtualConfigController {

    private final DeviceService deviceService;

    /**
     * 获取虚拟设备配置
     */
    @GetMapping("/{id}/virtual/config")
    public Result<VirtualDeviceConfigVO> getVirtualDeviceConfig(@PathVariable("id") String id) {
        VirtualDeviceConfigVO config = deviceService.getVirtualDeviceConfig(id);
        return Result.success(config);
    }
}