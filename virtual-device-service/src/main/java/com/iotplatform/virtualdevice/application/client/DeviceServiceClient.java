package com.iotplatform.virtualdevice.application.client;

import com.iotplatform.virtualdevice.interfaces.dto.CredentialsResponse;
import com.iotplatform.virtualdevice.interfaces.dto.ProvisionTokenResponse;
import com.iotplatform.virtualdevice.interfaces.dto.ThingModelDTO;
import com.iotplatform.virtualdevice.interfaces.dto.VirtualDeviceConfigDTO;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestTemplate;

import java.util.List;
import java.util.Map;

/**
 * device-service 客户端
 */
@Slf4j
@Component
public class DeviceServiceClient {

    private final RestTemplate restTemplate;

    public DeviceServiceClient(RestTemplate restTemplate) {
        this.restTemplate = restTemplate;
    }

    /**
     * 获取虚拟设备配置
     */
    public VirtualDeviceConfigDTO getVirtualDeviceConfig(String deviceId, String deviceServiceUrl) {
        String url = String.format("%s/devices/%s/virtual/config", deviceServiceUrl, deviceId);
        log.info("获取虚拟设备配置, url={}", url);
        try {
            return restTemplate.getForObject(url, VirtualDeviceConfigDTO.class);
        } catch (Exception e) {
            log.error("获取虚拟设备配置失败, deviceId={}, error={}", deviceId, e.getMessage());
            throw new RuntimeException("获取虚拟设备配置失败: " + e.getMessage());
        }
    }

    /**
     * 获取产品物模型
     */
    @SuppressWarnings("unchecked")
    public List<ThingModelDTO> getThingModels(String productId, String deviceServiceUrl) {
        String url = String.format("%s/products/%s/thing-models", deviceServiceUrl, productId);
        log.info("获取产品物模型, url={}", url);
        try {
            return restTemplate.getForObject(url, List.class);
        } catch (Exception e) {
            log.error("获取产品物模型失败, productId={}, error={}", productId, e.getMessage());
            throw new RuntimeException("获取产品物模型失败: " + e.getMessage());
        }
    }

    /**
     * 获取配网Token
     */
    public ProvisionTokenResponse getProvisionToken(String deviceId, String deviceServiceUrl) {
        String url = String.format("%s/api/v1/devices/%s/provision-token", deviceServiceUrl, deviceId);
        log.info("获取配网Token, url={}", url);
        try {
            @SuppressWarnings("unchecked")
            Map<String, Object> response = restTemplate.postForObject(url, null, Map.class);
            if (response != null && "200".equals(String.valueOf(response.get("code")))) {
                @SuppressWarnings("unchecked")
                Map<String, Object> data = (Map<String, Object>) response.get("data");
                ProvisionTokenResponse tokenResponse = new ProvisionTokenResponse();
                tokenResponse.setToken(String.valueOf(data.get("token")));
                tokenResponse.setSign(String.valueOf(data.get("sign")));
                tokenResponse.setDeviceId(String.valueOf(data.get("deviceId")));
                tokenResponse.setProductId(String.valueOf(data.get("productId")));
                tokenResponse.setExpiresIn(Integer.valueOf(String.valueOf(data.get("expiresIn"))));
                return tokenResponse;
            }
            throw new RuntimeException("获取配网Token失败: " + response);
        } catch (Exception e) {
            log.error("获取配网Token失败, deviceId={}, error={}", deviceId, e.getMessage());
            throw new RuntimeException("获取配网Token失败: " + e.getMessage());
        }
    }

    /**
     * 获取配网Token（指定用户ID，用于调试模式）
     */
    public ProvisionTokenResponse getProvisionToken(String deviceId, Long userId, String deviceServiceUrl) {
        String url = String.format("%s/api/v1/devices/%s/provision-token/user/%d", deviceServiceUrl, deviceId, userId);
        log.info("获取配网Token(调试用户), url={}, userId={}", url, userId);
        try {
            @SuppressWarnings("unchecked")
            Map<String, Object> response = restTemplate.postForObject(url, null, Map.class);
            if (response != null && "200".equals(String.valueOf(response.get("code")))) {
                @SuppressWarnings("unchecked")
                Map<String, Object> data = (Map<String, Object>) response.get("data");
                ProvisionTokenResponse tokenResponse = new ProvisionTokenResponse();
                tokenResponse.setToken(String.valueOf(data.get("token")));
                tokenResponse.setSign(String.valueOf(data.get("sign")));
                tokenResponse.setDeviceId(String.valueOf(data.get("deviceId")));
                tokenResponse.setProductId(String.valueOf(data.get("productId")));
                tokenResponse.setExpiresIn(Integer.valueOf(String.valueOf(data.get("expiresIn"))));
                return tokenResponse;
            }
            throw new RuntimeException("获取配网Token失败: " + response);
        } catch (Exception e) {
            log.error("获取配网Token失败, deviceId={}, error={}", deviceId, e.getMessage());
            throw new RuntimeException("获取配网Token失败: " + e.getMessage());
        }
    }

    /**
     * 获取设备AuthKey
     */
    public String getAuthKey(String deviceId, String deviceServiceUrl) {
        String url = String.format("%s/api/v1/devices/%s/auth-key", deviceServiceUrl, deviceId);
        log.info("获取设备AuthKey, url={}", url);
        try {
            @SuppressWarnings("unchecked")
            Map<String, Object> response = restTemplate.getForObject(url, Map.class);
            if (response != null && "200".equals(String.valueOf(response.get("code")))) {
                Object data = response.get("data");
                return data != null ? String.valueOf(data) : null;
            }
            throw new RuntimeException("获取设备AuthKey失败: " + response);
        } catch (Exception e) {
            log.error("获取设备AuthKey失败, deviceId={}, error={}", deviceId, e.getMessage());
            throw new RuntimeException("获取设备AuthKey失败: " + e.getMessage());
        }
    }

    /**
     * 设备激活（使用authKey + token + sign + timestamp）
     */
    public CredentialsResponse activate(String deviceId, String authKey, String token, String sign, long timestamp, String deviceServiceUrl) {
        String url = String.format("%s/api/v1/devices/%s/activate", deviceServiceUrl, deviceId);
        log.info("设备激活, url={}, authKey={}, token={}, timestamp={}", url, authKey, token, timestamp);
        try {
            HttpHeaders headers = new HttpHeaders();
            headers.setContentType(MediaType.APPLICATION_JSON);
            Map<String, Object> body = Map.of(
                    "authKey", authKey,
                    "token", token,
                    "sign", sign,
                    "timestamp", timestamp
            );
            HttpEntity<Map<String, Object>> request = new HttpEntity<>(body, headers);
            @SuppressWarnings("unchecked")
            Map<String, Object> response = restTemplate.postForObject(url, request, Map.class);
            if (response != null && "200".equals(String.valueOf(response.get("code")))) {
                @SuppressWarnings("unchecked")
                Map<String, Object> data = (Map<String, Object>) response.get("data");
                return parseCredentialsResponse(data);
            }
            throw new RuntimeException("设备激活失败: " + response);
        } catch (Exception e) {
            log.error("设备激活失败, deviceId={}, error={}", deviceId, e.getMessage());
            throw new RuntimeException("设备激活失败: " + e.getMessage());
        }
    }

    /**
     * 换取设备凭证
     */
    public CredentialsResponse exchangeCredentials(String deviceId, String token, String sign, String deviceServiceUrl) {
        String url = String.format("%s/api/v1/devices/%s/credentials", deviceServiceUrl, deviceId);
        log.info("换取设备凭证, url={}", url);
        try {
            HttpHeaders headers = new HttpHeaders();
            headers.setContentType(MediaType.APPLICATION_JSON);
            Map<String, String> body = Map.of("token", token, "sign", sign);
            HttpEntity<Map<String, String>> request = new HttpEntity<>(body, headers);
            @SuppressWarnings("unchecked")
            Map<String, Object> response = restTemplate.postForObject(url, request, Map.class);
            if (response != null && "200".equals(String.valueOf(response.get("code")))) {
                @SuppressWarnings("unchecked")
                Map<String, Object> data = (Map<String, Object>) response.get("data");
                return parseCredentialsResponse(data);
            }
            throw new RuntimeException("换取设备凭证失败: " + response);
        } catch (Exception e) {
            log.error("换取设备凭证失败, deviceId={}, error={}", deviceId, e.getMessage());
            throw new RuntimeException("换取设备凭证失败: " + e.getMessage());
        }
    }

    @SuppressWarnings("unchecked")
    private CredentialsResponse parseCredentialsResponse(Map<String, Object> data) {
        CredentialsResponse resp = new CredentialsResponse();
        resp.setCredentialsId(String.valueOf(data.get("credentialsId")));
        resp.setDeviceId(String.valueOf(data.get("deviceId")));

        // 解析 MQTT 配置
        Map<String, Object> mqttMap = (Map<String, Object>) data.get("mqtt");
        if (mqttMap != null) {
            CredentialsResponse.MqttConfig mqtt = new CredentialsResponse.MqttConfig();
            mqtt.setHost(String.valueOf(mqttMap.get("host")));
            mqtt.setPort(Integer.valueOf(String.valueOf(mqttMap.get("port"))));
            mqtt.setUsername(String.valueOf(mqttMap.get("username")));
            mqtt.setPassword(String.valueOf(mqttMap.get("password")));
            mqtt.setClientId(String.valueOf(mqttMap.get("clientId")));
            resp.setMqtt(mqtt);
        }

        // 解析 Topic 配置
        Map<String, Object> topicMap = (Map<String, Object>) data.get("topics");
        if (topicMap != null) {
            CredentialsResponse.TopicConfig topics = new CredentialsResponse.TopicConfig();
            topics.setPropertyUp(String.valueOf(topicMap.get("propertyUp")));
            topics.setPropertyDown(String.valueOf(topicMap.get("propertyDown")));
            topics.setCommandUp(String.valueOf(topicMap.get("commandUp")));
            topics.setCommandDown(String.valueOf(topicMap.get("commandDown")));
            resp.setTopics(topics);
        }

        return resp;
    }
}