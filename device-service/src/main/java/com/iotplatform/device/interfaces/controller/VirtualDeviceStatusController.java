package com.iotplatform.device.interfaces.controller;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.iotplatform.device.application.service.DeviceShadowService;
import com.iotplatform.device.application.service.DeviceService;
import com.iotplatform.device.domain.entity.Device;
import com.iotplatform.device.interfaces.dto.request.VirtualDeviceStatusCommand;
import com.iotplatform.device.interfaces.dto.response.VirtualDeviceStatusVO;
import com.iotplatform.framework.common.result.Result;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.*;
import java.util.Map;

/**
 * 虚拟设备状态控制器
 */
@Slf4j
@RestController
@RequestMapping("/api/v1/virtual-devices")
@RequiredArgsConstructor
public class VirtualDeviceStatusController {

    private final DeviceService deviceService;
    private final DeviceShadowService deviceShadowService;
    private final ObjectMapper objectMapper;

    /**
     * 上报虚拟设备运行状态
     */
    @PostMapping("/{deviceId}/status")
    public Result<Void> reportStatus(
            @PathVariable String deviceId,
            @RequestBody VirtualDeviceStatusCommand command) {
        log.info("上报虚拟设备状态, deviceId={}, status={}, isRunning={}",
                deviceId, command.getStatus(), command.getIsRunning());
        // 更新设备状态
        if (command.getStatus() != null) {
            deviceService.updateDeviceStatus(deviceId, command.getStatus());
        }

        // 更新设备最后在线时间
        if ("ONLINE".equals(command.getStatus())) {
            deviceService.updateLastOnlineTime(deviceId);
        }

        // 合并属性值到设备影子（保留既有属性，避免覆盖未上报的历史属性）
        if (command.getProperties() != null && !command.getProperties().isEmpty()) {
            deviceShadowService.mergeReportedProperties(deviceId, command.getProperties());
        }

        return Result.success();
    }

    /**
     * 获取虚拟设备运行状态
     */
    @GetMapping("/{deviceId}/status")
    public Result<VirtualDeviceStatusVO> getStatus(@PathVariable String deviceId) {
        log.debug("获取虚拟设备状态, deviceId={}", deviceId);

        Device device = deviceService.getDeviceEntity(deviceId);
        VirtualDeviceStatusVO vo = new VirtualDeviceStatusVO();
        vo.setDeviceId(device.getId());
        vo.setDeviceCode(device.getDeviceCode());
        vo.setStatus(device.getStatus());
        vo.setIsVirtual(device.getIsVirtual());
        vo.setProductId(device.getProductId());

        // 获取影子中的属性值
        try {
            var shadow = deviceShadowService.getByDeviceId(deviceId);
            if (shadow.getReported() != null) {
                @SuppressWarnings("unchecked")
                Map<String, Object> properties = objectMapper.readValue(
                        shadow.getReported(), Map.class);
                vo.setProperties(properties);
            }
        } catch (Exception e) {
            log.debug("获取设备影子失败, deviceId={}", deviceId);
        }

        return Result.success(vo);
    }
}
