package com.iotplatform.device.interfaces.controller;

import com.iotplatform.device.application.service.DeviceRegistrationService;
import com.iotplatform.device.interfaces.dto.request.ExchangeCredentialsRequest;
import com.iotplatform.device.interfaces.dto.response.CredentialsResponse;
import com.iotplatform.device.interfaces.dto.response.ProvisionTokenResponse;
import com.iotplatform.device.interfaces.dto.response.RefreshCredentialsResponse;
import com.iotplatform.framework.common.result.Result;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.*;

/**
 * 设备注册控制器
 *
 * @author IoT Platform
 * @date 2026-05-22
 */
@Slf4j
@RestController
@RequestMapping("/api/v1/devices")
@RequiredArgsConstructor
public class DeviceRegistrationController {

    private final DeviceRegistrationService registrationService;

    /**
     * 生成配网Token
     * App扫码后调用此接口获取Token，然后通过蓝牙发送给设备
     *
     * @param deviceId 设备ID
     * @return 配网Token响应
     */
    @PostMapping("/{deviceId}/provision-token")
    public Result<ProvisionTokenResponse> generateProvisionToken(@PathVariable("deviceId") String deviceId) {
        log.info("生成配网Token请求, deviceId={}", deviceId);
        ProvisionTokenResponse response = registrationService.generateProvisionToken(deviceId);
        return Result.success(response);
    }

    /**
     * 生成配网Token（指定用户ID）
     * 用于调试用户场景
     *
     * @param deviceId 设备ID
     * @param userId 用户ID
     * @return 配网Token响应
     */
    @PostMapping("/{deviceId}/provision-token/user/{userId}")
    public Result<ProvisionTokenResponse> generateProvisionTokenForUser(
            @PathVariable("deviceId") String deviceId,
            @PathVariable("userId") Long userId) {
        log.info("生成配网Token请求(指定用户), deviceId={}, userId={}", deviceId, userId);
        ProvisionTokenResponse response = registrationService.generateProvisionToken(deviceId, userId);
        return Result.success(response);
    }

    /**
     * 换取设备凭证
     * 设备用配网Token换取MQTT连接凭证
     *
     * @param deviceId 设备ID
     * @param request 换取凭证请求（包含token和sign）
     * @return 设备凭证
     */
    @PostMapping("/{deviceId}/credentials")
    public Result<CredentialsResponse> exchangeCredentials(
            @PathVariable("deviceId") String deviceId,
            @RequestBody ExchangeCredentialsRequest request) {
        log.info("换取设备凭证请求, deviceId={}, token={}", deviceId, request.getToken());
        CredentialsResponse response = registrationService.exchangeCredentials(deviceId, request);
        return Result.success(response);
    }

    /**
     * 刷新设备凭证
     * 设备凭证即将过期时调用此接口刷新
     *
     * @param deviceId 设备ID
     * @return 新凭证信息
     */
    @PostMapping("/{deviceId}/credentials/refresh")
    public Result<RefreshCredentialsResponse> refreshCredentials(@PathVariable("deviceId") String deviceId) {
        log.info("刷新设备凭证请求, deviceId={}", deviceId);
        RefreshCredentialsResponse response = registrationService.refreshCredentials(deviceId);
        return Result.success(response);
    }

    /**
     * 获取凭证状态
     * 用于查询设备凭证当前状态
     *
     * @param deviceId 设备ID
     * @return 凭证状态
     */
    @GetMapping("/{deviceId}/credentials/status")
    public Result<CredentialsResponse> getCredentialsStatus(@PathVariable("deviceId") String deviceId) {
        log.info("获取凭证状态请求, deviceId={}", deviceId);
        CredentialsResponse response = registrationService.getCredentialsStatus(deviceId);
        return Result.success(response);
    }

    /**
     * 撤销设备凭证
     * DB 置撤销 + 删除 Redis 缓存，使设备认证立即失效（用于风控、主动下线）
     *
     * @param deviceId 设备ID
     */
    @PostMapping("/{deviceId}/credentials/revoke")
    public Result<Void> revokeCredentials(@PathVariable("deviceId") String deviceId) {
        log.info("撤销设备凭证请求, deviceId={}", deviceId);
        registrationService.revokeCredentials(deviceId);
        return Result.success();
    }
}