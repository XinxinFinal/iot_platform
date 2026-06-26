package com.iotplatform.device.interfaces.controller;

import com.iotplatform.device.application.service.DeviceRegisterService;
import com.iotplatform.device.interfaces.dto.request.DeviceRegisterRequest;
import com.iotplatform.device.interfaces.dto.response.DeviceRegisterResponse;
import com.iotplatform.framework.common.result.Result;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * 一型一密动态注册控制器
 */
@Slf4j
@RestController
@RequestMapping("/coreapi")
@RequiredArgsConstructor
public class DeviceRegisterController {

    private final DeviceRegisterService deviceRegisterService;

    /**
     * 一型一密动态注册：下发 DeviceSecret
     */
    @PostMapping("/device/register")
    public Result<DeviceRegisterResponse> register(@Valid @RequestBody DeviceRegisterRequest request) {
        log.info("一型一密动态注册请求, productKey={}, deviceName={}", request.getProductKey(), request.getDeviceName());
        return Result.success(deviceRegisterService.register(request));
    }
}
