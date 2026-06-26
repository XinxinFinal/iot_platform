package com.iotplatform.ruleengine.application.client;

import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestTemplate;

import java.util.HashMap;
import java.util.Map;

/**
 * notification-service 客户端（场景动作 NOTIFY / ALARM 调用）
 *
 * @author IoT Platform
 */
@Slf4j
@Component
public class NotificationClient {

    private final RestTemplate restTemplate;

    @Value("${notification-service.url:http://localhost:8087}")
    private String notificationServiceUrl;

    public NotificationClient(RestTemplate restTemplate) {
        this.restTemplate = restTemplate;
    }

    @SuppressWarnings("unchecked")
    public void createNotification(Map<String, Object> command) {
        String url = notificationServiceUrl + "/api/v1/notifications";
        try {
            Map<String, Object> resp = restTemplate.postForObject(url, command, Map.class);
            if (resp == null || !"200".equals(String.valueOf(resp.get("code")))) {
                throw new RuntimeException("通知服务返回异常: " + resp);
            }
            Object data = resp.get("data");
            log.info("场景通知创建成功: data={}", data);
        } catch (Exception e) {
            log.error("场景通知创建失败: title={}, error={}", command.get("title"), e.getMessage());
            throw new RuntimeException("通知创建失败: " + e.getMessage(), e);
        }
    }

    public Map<String, Object> newCommand() {
        return new HashMap<>();
    }
}
