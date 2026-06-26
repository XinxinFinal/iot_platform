package com.iotplatform.device.interfaces.controller;

import com.iotplatform.device.application.service.DeviceActivationService;
import com.iotplatform.device.application.service.DeviceRegistrationService;
import com.iotplatform.device.domain.entity.Device;
import com.iotplatform.device.domain.repository.DeviceRepository;
import com.iotplatform.device.interfaces.dto.request.ActivateRequest;
import com.iotplatform.device.interfaces.dto.response.CredentialsResponse;
import com.iotplatform.framework.common.exception.BusinessException;
import com.iotplatform.framework.common.result.Result;
import com.iotplatform.framework.common.result.ResultCode;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.*;

/**
 * 设备激活控制器
 */
@Slf4j
@RestController
@RequestMapping("/api/v1/devices")
@RequiredArgsConstructor
public class DeviceActivationController {

    private final DeviceActivationService activationService;
    private final DeviceRegistrationService registrationService;
    private final DeviceRepository deviceRepository;

    /**
     * 获取设备AuthKey
     * 用于虚拟设备调试页面获取设备的身份密钥
     *
     * @param deviceId 设备ID
     * @return 设备AuthKey
     */
    @GetMapping("/{deviceId}/auth-key")
    public Result<String> getAuthKey(@PathVariable("deviceId") String deviceId) {
        log.info("获取设备AuthKey请求, deviceId={}", deviceId);

        Device device = deviceRepository.findById(deviceId)
                .orElseThrow(() -> new BusinessException(ResultCode.NOT_FOUND, "设备不存在"));

        String authKey = device.getAuthKey();
        if (authKey == null || authKey.isEmpty()) {
            return Result.success(null);
        }
        return Result.success(authKey);
    }

    /**
     * 设备激活
     * 设备联网后发送authKey + token进行激活
     *
     * @param deviceId 设备ID
     * @param request 激活请求（包含authKey, token, sign, timestamp）
     * @return 设备凭证
     */
    @PostMapping("/{deviceId}/activate")
    public Result<CredentialsResponse> activate(
            @PathVariable("deviceId") String deviceId,
            @RequestBody ActivateRequest request) {
        log.info("设备激活请求, deviceId={}", deviceId);
        CredentialsResponse response = activationService.activate(deviceId, request);
        return Result.success(response);
    }
}