package com.iotplatform.virtualdevice.interfaces.controller;

import com.iotplatform.virtualdevice.application.client.DeviceServiceClient;
import com.iotplatform.virtualdevice.application.service.VirtualDeviceManager;
import com.iotplatform.virtualdevice.domain.entity.VirtualDeviceInstance;
import com.iotplatform.virtualdevice.interfaces.dto.VirtualDeviceConfigDTO;
import com.iotplatform.framework.common.result.Result;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.client.RestTemplate;

import java.util.List;

/**
 * 虚拟设备控制器
 * 提供虚拟设备调试的前端接口
 */
@Slf4j
@RestController
@RequestMapping("/api/v1/virtual-devices")
@RequiredArgsConstructor
public class VirtualDeviceController {

    private final VirtualDeviceManager virtualDeviceManager;

    @Value("${device-service.url:http://localhost:8084}")
    private String deviceServiceUrl;

    /**
     * 获取设备AuthKey
     * 用于前端调试页面获取设备的身份密钥
     */
    @GetMapping("/{deviceId}/auth-key")
    public Result<String> getAuthKey(@PathVariable("deviceId") String deviceId) {
        log.info("获取设备AuthKey请求, deviceId={}", deviceId);
        RestTemplate restTemplate = new RestTemplate();
        DeviceServiceClient client = new DeviceServiceClient(restTemplate);
        String authKey = client.getAuthKey(deviceId, deviceServiceUrl);
        return Result.success(authKey);
    }

    /**
     * 获取虚拟设备配置
     * 用于前端调试页面显示设备配置信息
     */
    @GetMapping("/{deviceId}/config")
    public Result<VirtualDeviceConfigDTO> getConfig(@PathVariable("deviceId") String deviceId) {
        log.info("获取虚拟设备配置请求, deviceId={}", deviceId);
        RestTemplate restTemplate = new RestTemplate();
        DeviceServiceClient client = new DeviceServiceClient(restTemplate);
        VirtualDeviceConfigDTO config = client.getVirtualDeviceConfig(deviceId, deviceServiceUrl);
        return Result.success(config);
    }

    /**
     * 生成配网Token（调试模式）
     * 用于前端调试页面，无需用户登录
     */
    @PostMapping("/{deviceId}/provision-token")
    public Result<String> generateProvisionToken(@PathVariable("deviceId") String deviceId) {
        log.info("生成配网Token请求(调试模式), deviceId={}", deviceId);
        RestTemplate restTemplate = new RestTemplate();
        DeviceServiceClient client = new DeviceServiceClient(restTemplate);
        // 使用配置的调试用户ID
        Long debugUserId = 7582938402834351L;
        var tokenResponse = client.getProvisionToken(deviceId, debugUserId, deviceServiceUrl);
        return Result.success(tokenResponse.getToken());
    }

    /**
     * 启动虚拟设备模拟
     * 完整流程：获取AuthKey → 获取配网Token → 设备激活 → 获取MQTT凭证 → 连接
     */
    @PostMapping("/{deviceId}/start")
    public Result<Void> startVirtualDevice(@PathVariable("deviceId") String deviceId) {
        virtualDeviceManager.startSimulation(deviceId);
        return Result.success();
    }

    /**
     * 停止虚拟设备模拟
     */
    @PostMapping("/{deviceId}/stop")
    public Result<Void> stopVirtualDevice(@PathVariable("deviceId") String deviceId) {
        virtualDeviceManager.stopSimulation(deviceId);
        return Result.success();
    }

    /**
     * 删除虚拟设备
     */
    @DeleteMapping("/{deviceId}")
    public Result<Void> deleteVirtualDevice(@PathVariable("deviceId") String deviceId) {
        virtualDeviceManager.deleteSimulation(deviceId);
        return Result.success();
    }

    /**
     * 获取虚拟设备状态
     */
    @GetMapping("/{deviceId}/status")
    public Result<VirtualDeviceInstance> getVirtualDeviceStatus(@PathVariable("deviceId") String deviceId) {
        VirtualDeviceInstance instance = virtualDeviceManager.getInstance(deviceId);
        if (instance == null) {
            return Result.success(null);
        }
        return Result.success(instance);
    }

    /**
     * 查询虚拟设备列表
     */
    @GetMapping
    public Result<List<VirtualDeviceInstance>> listVirtualDevices() {
        List<VirtualDeviceInstance> instances = virtualDeviceManager.listInstances();
        return Result.success(instances);
    }
}