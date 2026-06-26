package com.iotplatform.device.interfaces.controller;

import com.iotplatform.device.application.service.DeviceShadowService;
import com.iotplatform.device.interfaces.dto.response.DeviceShadowVO;
import com.iotplatform.framework.common.result.Result;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

/**
 * 设备影子控制器
 */
@RestController
@RequestMapping("/device-shadows")
@RequiredArgsConstructor
public class DeviceShadowController {

    private final DeviceShadowService deviceShadowService;

    /**
     * 获取设备影子
     */
    @GetMapping("/{deviceId}")
    public Result<DeviceShadowVO> getShadow(@PathVariable("deviceId") String deviceId) {
        DeviceShadowVO vo = deviceShadowService.getByDeviceId(deviceId);
        return Result.success(vo);
    }

    /**
     * 创建设备影子
     */
    @PostMapping("/{deviceId}")
    public Result<DeviceShadowVO> createShadow(@PathVariable("deviceId") String deviceId) {
        DeviceShadowVO vo = deviceShadowService.createShadow(deviceId);
        return Result.success(vo);
    }

    /**
     * 更新设备影子（期望值）
     */
    @PutMapping("/{deviceId}/desired")
    public Result<DeviceShadowVO> updateDesired(@PathVariable("deviceId") String deviceId,
                                                 @RequestParam("desired") String desired) {
        DeviceShadowVO vo = deviceShadowService.updateDesired(deviceId, desired);
        return Result.success(vo);
    }

    /**
     * 更新设备影子（报告值）
     */
    @PutMapping("/{deviceId}/reported")
    public Result<DeviceShadowVO> updateReported(@PathVariable("deviceId") String deviceId,
                                                  @RequestParam("reported") String reported) {
        DeviceShadowVO vo = deviceShadowService.updateReported(deviceId, reported);
        return Result.success(vo);
    }

    /**
     * 删除设备影子
     */
    @DeleteMapping("/{deviceId}")
    public Result<Void> deleteShadow(@PathVariable("deviceId") String deviceId) {
        deviceShadowService.deleteByDeviceId(deviceId);
        return Result.success();
    }
}