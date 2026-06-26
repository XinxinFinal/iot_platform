package com.iotplatform.device.interfaces.controller;

import com.iotplatform.device.application.service.DeviceService;
import com.iotplatform.device.interfaces.dto.request.CreateDeviceCommand;
import com.iotplatform.device.interfaces.dto.request.DeviceQuery;
import com.iotplatform.device.interfaces.dto.request.UpdateDeviceCommand;
import com.iotplatform.device.interfaces.dto.response.DeviceSecretVO;
import com.iotplatform.device.interfaces.dto.response.DeviceStatsVO;
import com.iotplatform.device.interfaces.dto.response.DeviceVO;
import com.iotplatform.framework.common.result.PageResult;
import com.iotplatform.framework.common.result.Result;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

/**
 * 设备控制器
 *
 * @author IoT Platform
 * @date 2026-05-01
 */
@RestController
@RequestMapping("/api/v1/devices")
@RequiredArgsConstructor
public class DeviceController {

    private final DeviceService deviceService;

    /**
     * 创建设备
     */
    @PostMapping
    public Result<DeviceVO> createDevice(@Valid @RequestBody CreateDeviceCommand command) {
        DeviceVO vo = deviceService.createDevice(command);
        return Result.success(vo);
    }

    /**
     * 更新设备
     */
    @PutMapping("/{id}")
    public Result<DeviceVO> updateDevice(@PathVariable("id") String id, @Valid @RequestBody UpdateDeviceCommand command) {
        command.setId(id);
        DeviceVO vo = deviceService.updateDevice(command);
        return Result.success(vo);
    }

    /**
     * 获取设备详情
     */
    @GetMapping("/{id}")
    public Result<DeviceVO> getDevice(@PathVariable("id") String id) {
        DeviceVO vo = deviceService.getDevice(id);
        return Result.success(vo);
    }

    /**
     * 删除设备
     */
    @DeleteMapping("/{id}")
    public Result<Void> deleteDevice(@PathVariable("id") String id) {
        deviceService.deleteDevice(id);
        return Result.success();
    }

    /**
     * 获取设备密钥（阿里三要素 + Broker 信息，供虚拟设备调试使用）
     */
    @GetMapping("/{id}/secret")
    public Result<DeviceSecretVO> getDeviceSecret(@PathVariable("id") String id) {
        return Result.success(deviceService.getDeviceSecret(id));
    }

    /**
     * 查询设备列表（分页）
     */
    @GetMapping
    public Result<PageResult<DeviceVO>> queryDevices(DeviceQuery query) {
        PageResult<DeviceVO> pageResult = deviceService.queryDevices(query);
        return Result.success(pageResult);
    }

    /**
     * 根据设备编码获取设备
     */
    @GetMapping("/code/{deviceCode}")
    public Result<DeviceVO> getDeviceByCode(@PathVariable("deviceCode") String deviceCode) {
        DeviceVO vo = deviceService.getDeviceByCode(deviceCode);
        return Result.success(vo);
    }

    /**
     * 更新设备状态
     */
    @PutMapping("/{id}/status")
    public Result<Void> updateDeviceStatus(@PathVariable("id") String id, @RequestParam("status") String status) {
        deviceService.updateDeviceStatus(id, status);
        return Result.success();
    }

    /**
     * 获取设备统计信息
     */
    @GetMapping("/stats")
    public Result<DeviceStatsVO> getDeviceStats(@RequestParam(value = "tenantId", required = false) Long tenantId) {
        DeviceStatsVO stats = deviceService.getDeviceStats(tenantId);
        return Result.success(stats);
    }
}
