package com.iotplatform.virtualdevice.application.service;

import com.iotplatform.virtualdevice.domain.entity.VirtualDeviceInstance;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;

import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.Map;

/**
 * 虚拟设备状态同步服务
 * 负责将虚拟设备运行时状态同步到 device-service
 */
@Slf4j
@Service
public class VirtualDeviceStatusSyncService {

    @Value("${device-service.url:http://localhost:8084}")
    private String deviceServiceUrl;

    private final RestTemplate restTemplate;

    public VirtualDeviceStatusSyncService() {
        this.restTemplate = new RestTemplate();
    }

    /**
     * 同步虚拟设备状态到 device-service
     */
    public void reportStatus(VirtualDeviceInstance instance) {
        try {
            String url = String.format("%s/api/v1/virtual-devices/%s/status", deviceServiceUrl, instance.getDeviceId());

            Map<String, Object> requestBody = new HashMap<>();
            requestBody.put("status", instance.getStatus());
            requestBody.put("isRunning", instance.getIsRunning());
            requestBody.put("lastReportAt", instance.getLastReportAt() != null ? instance.getLastReportAt().toString() : LocalDateTime.now().toString());

            restTemplate.postForEntity(url, requestBody, Void.class);
            log.debug("状态同步成功: deviceId={}, status={}", instance.getDeviceId(), instance.getStatus());
        } catch (Exception e) {
            log.error("状态同步失败: deviceId={}, error={}", instance.getDeviceId(), e.getMessage());
        }
    }

    /**
     * 同步属性值到 device-service
     */
    public void reportProperties(VirtualDeviceInstance instance, Map<String, Object> properties) {
        try {
            String url = String.format("%s/api/v1/virtual-devices/%s/status", deviceServiceUrl, instance.getDeviceId());

            Map<String, Object> requestBody = new HashMap<>();
            requestBody.put("status", instance.getStatus());
            requestBody.put("isRunning", instance.getIsRunning());
            requestBody.put("properties", properties);
            requestBody.put("lastReportAt", LocalDateTime.now().toString());

            restTemplate.postForEntity(url, requestBody, Void.class);
            log.debug("属性同步成功: deviceId={}, properties={}", instance.getDeviceId(), properties.size());
        } catch (Exception e) {
            log.error("属性同步失败: deviceId={}, error={}", instance.getDeviceId(), e.getMessage());
        }
    }

    /**
     * 获取远程设备运行状态
     */
    public Map<String, Object> getRemoteStatus(String deviceId) {
        try {
            String url = String.format("%s/api/v1/virtual-devices/%s/status", deviceServiceUrl, deviceId);
            var response = restTemplate.getForEntity(url, Map.class);
            if (response.getStatusCode().is2xxSuccessful() && response.getBody() != null) {
                @SuppressWarnings("unchecked")
                Map<String, Object> data = (Map<String, Object>) response.getBody().get("data");
                return data;
            }
        } catch (Exception e) {
            log.error("获取远程状态失败: deviceId={}, error={}", deviceId, e.getMessage());
        }
        return null;
    }
}
