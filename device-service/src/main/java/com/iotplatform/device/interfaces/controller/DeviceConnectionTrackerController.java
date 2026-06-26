package com.iotplatform.device.interfaces.controller;

import com.iotplatform.device.application.service.DeviceRegistrationService;
import com.iotplatform.device.interfaces.dto.response.ConnectionStatusVO;
import com.iotplatform.framework.common.result.Result;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.*;

/**
 * 设备接入追踪控制器
 * 提供设备接入云平台的完整流程追踪功能
 *
 * @author IoT Platform
 * @date 2026-05-22
 */
@Slf4j
@RestController
@RequestMapping("/api/v1/devices")
@RequiredArgsConstructor
public class DeviceConnectionTrackerController {

    private final DeviceRegistrationService registrationService;

    /**
     * 获取设备接入流程状态
     * 返回完整的接入步骤状态和当前进度
     *
     * @param deviceId 设备ID
     * @return 连接状态
     */
    @GetMapping("/{deviceId}/connection-status")
    public Result<ConnectionStatusVO> getConnectionStatus(@PathVariable("deviceId") String deviceId) {
        log.info("获取设备接入状态, deviceId={}", deviceId);
        ConnectionStatusVO status = registrationService.getConnectionStatus(deviceId);
        return Result.success(status);
    }

    /**
     * 重置设备接入流程
     * 清除所有接入状态，允许重新开始接入流程
     *
     * @param deviceId 设备ID
     * @return 操作结果
     */
    @PostMapping("/{deviceId}/connection-reset")
    public Result<Void> resetConnection(@PathVariable("deviceId") String deviceId) {
        log.info("重置设备接入流程, deviceId={}", deviceId);
        registrationService.resetConnection(deviceId);
        return Result.success();
    }
}