package com.iotplatform.virtualdevice.interfaces.controller;

import com.iotplatform.virtualdevice.application.client.DeviceServiceClient;
import com.iotplatform.virtualdevice.application.service.DeviceMessageRecorder;
import com.iotplatform.virtualdevice.application.service.VirtualDeviceManager;
import com.iotplatform.virtualdevice.domain.entity.VirtualDeviceInstance;
import com.iotplatform.virtualdevice.interfaces.dto.ActivateCommand;
import com.iotplatform.virtualdevice.interfaces.dto.ConnectParamsVO;
import com.iotplatform.virtualdevice.interfaces.dto.CredentialsResponse;
import com.iotplatform.virtualdevice.interfaces.dto.DeviceMessageRecord;
import com.iotplatform.virtualdevice.interfaces.dto.ProvisionTokenVO;
import com.iotplatform.virtualdevice.interfaces.dto.ReportDataRequest;
import com.iotplatform.virtualdevice.interfaces.dto.SendCommandRequest;
import com.iotplatform.virtualdevice.interfaces.dto.StartDeviceCommand;
import com.iotplatform.virtualdevice.interfaces.dto.VirtualDeviceConfigDTO;
import com.iotplatform.framework.common.result.Result;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.client.RestTemplate;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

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
    private final DeviceMessageRecorder messageRecorder;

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
    public Result<ProvisionTokenVO> generateProvisionToken(@PathVariable("deviceId") String deviceId) {
        log.info("生成配网Token请求(调试模式), deviceId={}", deviceId);
        RestTemplate restTemplate = new RestTemplate();
        DeviceServiceClient client = new DeviceServiceClient(restTemplate);
        // 使用配置的调试用户ID
        Long debugUserId = 7582938402834351L;
        var tokenResponse = client.getProvisionToken(deviceId, debugUserId, deviceServiceUrl);
        ProvisionTokenVO vo = new ProvisionTokenVO();
        vo.setToken(tokenResponse.getToken());
        vo.setSign(tokenResponse.getSign());
        return Result.success(vo);
    }

    /**
     * 激活设备
     * 使用配网Token激活设备，获取MQTT凭证，并存储到内存供后续启动使用
     */
    @PostMapping("/{deviceId}/activate")
    public Result<Map<String, Object>> activateDevice(@PathVariable("deviceId") String deviceId,
                                                     @RequestBody ActivateCommand command) {
        log.info("激活设备请求(阿里三要素), deviceId={}", deviceId);

        RestTemplate restTemplate = new RestTemplate();
        DeviceServiceClient client = new DeviceServiceClient(restTemplate);

        // 1. 获取虚拟设备配置
        VirtualDeviceConfigDTO config = client.getVirtualDeviceConfig(deviceId, deviceServiceUrl);

        // 2. 获取三要素密钥（不再走旧 authKey/activate 流程）
        Map<String, Object> secretData = client.getDeviceSecret(deviceId, deviceServiceUrl);
        String productKey = String.valueOf(secretData.get("productKey"));
        String deviceName = String.valueOf(secretData.get("deviceName"));
        String deviceSecret = String.valueOf(secretData.get("deviceSecret"));
        String brokerHost = String.valueOf(secretData.get("brokerHost"));
        int brokerPort = Integer.parseInt(String.valueOf(secretData.get("brokerPort")));

        // 3. 写入实例（三要素 + broker）
        VirtualDeviceInstance instance = virtualDeviceManager.getInstance(deviceId);
        if (instance == null) {
            instance = new VirtualDeviceInstance();
            instance.setDeviceId(deviceId);
            instance.setDeviceCode(config.getDeviceCode());
            instance.setProductId(config.getProductId());
            instance.setTenantId(config.getTenantId());
            instance.setProtocol(config.getProtocol());
        }
        instance.setProductKey(productKey);
        instance.setDeviceName(deviceName);
        instance.setDeviceSecret(deviceSecret);
        instance.setHost(brokerHost);
        instance.setPort(brokerPort);
        instance.setStatus("ACTIVATED");

        // Topic 默认值（无旧 credentials，用约定格式）
        instance.setPropertyUpTopic("/device/" + deviceId + "/property/up");
        instance.setPropertyDownTopic("/device/" + deviceId + "/property/down");
        instance.setTopic("COMMAND_UP", "/device/" + deviceId + "/command/up");
        instance.setTopic("COMMAND_DOWN", "/device/" + deviceId + "/command/down");

        virtualDeviceManager.saveInstance(deviceId, instance);

        // 返回摘要（三要素，secret 脱敏；扁平结构，前端按字段直接取）
        Map<String, Object> result = new java.util.LinkedHashMap<>();
        result.put("productKey", productKey);
        result.put("deviceName", deviceName);
        result.put("deviceSecretMasked", maskSecret(deviceSecret));
        result.put("host", brokerHost);
        result.put("port", brokerPort);
        return Result.success(result);
    }

    /**
     * 启动虚拟设备模拟
     * 完整流程：获取AuthKey → 使用传入的配网Token激活 → 获取MQTT凭证 → 连接
     * 注意：token由前端传入，不再内部重新生成，符合正常配网流程
     */
    @PostMapping("/{deviceId}/start")
    public Result<Void> startVirtualDevice(@PathVariable("deviceId") String deviceId,
                                          @RequestBody StartDeviceCommand command) {
        log.info("启动虚拟设备模拟请求, deviceId={}, token={}", deviceId, command.getTokenValue());
        virtualDeviceManager.startSimulation(deviceId, command.getTokenValue(), command.getSignValue());
        return Result.success();
    }

    /**
     * 手动下发指令（按物模型）
     * 平台侧模拟下发：属性下发(property.set) / 服务调用(command.invoke)
     *
     * @return 实际下发的完整报文(IoTMessage JSON)
     */
    @PostMapping("/{deviceId}/command")
    public Result<String> sendCommand(@PathVariable("deviceId") String deviceId,
                                      @RequestBody SendCommandRequest request) {
        log.info("手动下发指令请求, deviceId={}, type={}, identifier={}",
                deviceId, request.getType(), request.getIdentifier());
        String payload = virtualDeviceManager.sendDownlink(deviceId, request);
        return Result.success(payload);
    }

    /**
     * 手动上报数据（按功能点）
     * 模拟设备 → 平台上报：通过协议适配器真实上报属性数据
     *
     * @return 实际上报的完整报文(IoTMessage JSON)
     */
    @PostMapping("/{deviceId}/report")
    public Result<String> reportData(@PathVariable("deviceId") String deviceId,
                                     @RequestBody ReportDataRequest request) {
        int count = request.getProperties() == null ? 0 : request.getProperties().size();
        log.info("手动上报数据请求, deviceId={}, count={}", deviceId, count);
        String payload = virtualDeviceManager.reportData(deviceId, request.getProperties());
        return Result.success(payload);
    }

    /**
     * 切换设备上报模式（AUTO 自动定时 / MANUAL 仅手动触发）
     */
    @PostMapping("/{deviceId}/report-mode")
    public Result<String> setReportMode(@PathVariable("deviceId") String deviceId,
                                        @RequestParam("mode") String mode,
                                        @RequestParam(value = "intervalSeconds", required = false) Integer intervalSeconds) {
        log.info("切换上报模式, deviceId={}, mode={}, interval={}s", deviceId, mode, intervalSeconds);
        virtualDeviceManager.setReportMode(deviceId, mode, intervalSeconds);
        return Result.success(mode);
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
     * 刷新设备密钥
     * 密钥在生产端被重置后调用，重新拉取最新三要素；若设备在线则用新密钥重连
     */
    @PostMapping("/{deviceId}/refresh-secret")
    public Result<String> refreshSecret(@PathVariable("deviceId") String deviceId) {
        log.info("刷新虚拟设备密钥请求, deviceId={}", deviceId);
        return Result.success(virtualDeviceManager.refreshSecret(deviceId));
    }

    /**
     * 计算 MQTT 鉴权参数预览
     * 模拟真实设备用三要素本地派生 username/clientId/password（需先读取设备身份）
     */
    @GetMapping("/{deviceId}/connect-params")
    public Result<ConnectParamsVO> getConnectParams(@PathVariable("deviceId") String deviceId) {
        log.info("计算 MQTT 鉴权参数请求, deviceId={}", deviceId);
        return Result.success(virtualDeviceManager.buildConnectParams(deviceId));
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

    /**
     * 获取设备收发的消息记录（用于调试页面展示）
     *
     * @param deviceId 设备ID
     * @param limit    返回条数上限，默认 100
     */
    @GetMapping("/{deviceId}/messages")
    public Result<List<DeviceMessageRecord>> getDeviceMessages(
            @PathVariable("deviceId") String deviceId,
            @RequestParam(value = "limit", defaultValue = "100") int limit) {
        List<DeviceMessageRecord> messages = messageRecorder.getRecent(deviceId, limit);
        return Result.success(messages);
    }

    /**
     * DeviceSecret 脱敏：仅保留后4位
     */
    private String maskSecret(String secret) {
        if (secret == null || secret.isEmpty()) {
            return "";
        }
        if (secret.length() <= 4) {
            return "****";
        }
        return "****" + secret.substring(secret.length() - 4);
    }
}