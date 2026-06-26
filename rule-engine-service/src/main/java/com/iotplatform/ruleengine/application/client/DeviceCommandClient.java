package com.iotplatform.ruleengine.application.client;

import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestTemplate;

import java.util.HashMap;
import java.util.Map;

/**
 * device-service 指令下发客户端（场景动作 DEVICE_CONTROL 调用）
 *
 * @author IoT Platform
 */
@Slf4j
@Component
public class DeviceCommandClient {

    private final RestTemplate restTemplate;

    @Value("${device-service.url:http://localhost:8084}")
    private String deviceServiceUrl;

    public DeviceCommandClient(RestTemplate restTemplate) {
        this.restTemplate = restTemplate;
    }

    /**
     * 下发控制指令到设备（真实/虚拟通用）
     *
     * @param commandType PROPERTY / SERVICE，为空默认 PROPERTY
     */
    @SuppressWarnings("unchecked")
    public void sendCommand(String deviceId, String commandType, String identifier, Object value, Map<String, Object> params) {
        String url = String.format("%s/api/v1/devices/%s/command", deviceServiceUrl, deviceId);
        Map<String, Object> body = new HashMap<>();
        body.put("type", commandType == null || commandType.isEmpty() ? "PROPERTY" : commandType);
        body.put("identifier", identifier);
        body.put("value", value);
        body.put("params", params);
        try {
            Map<String, Object> resp = restTemplate.postForObject(url, body, Map.class);
            if (resp == null || !"200".equals(String.valueOf(resp.get("code")))) {
                throw new RuntimeException("下发返回异常: " + resp);
            }
            log.info("场景动作下发成功: deviceId={}, identifier={}, value={}", deviceId, identifier, value);
        } catch (Exception e) {
            log.error("场景动作下发失败: deviceId={}, identifier={}, error={}", deviceId, identifier, e.getMessage());
            throw new RuntimeException("设备指令下发失败: " + e.getMessage(), e);
        }
    }
}
