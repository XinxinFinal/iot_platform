package com.iotplatform.datacollection.application.client;

import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestTemplate;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * device-service 客户端
 * <p>
 * 供上报数据落库时回填 deviceCode / productId / tenantId / unit。
 * 所有方法均做降级处理：device-service 不可达或返回异常时返回 null/空集合，不阻断数据落库。
 *
 * @author IoT Platform
 */
@Slf4j
@Component
public class DeviceServiceClient {

    private final RestTemplate restTemplate;

    @Value("${device-service.url:http://localhost:8084}")
    private String deviceServiceUrl;

    public DeviceServiceClient(RestTemplate restTemplate) {
        this.restTemplate = restTemplate;
    }

    /**
     * 按 deviceId 查询设备基础信息
     *
     * @return 设备信息；查不到或调用失败时返回 null
     */
    @SuppressWarnings("unchecked")
    public DeviceMeta getDeviceMeta(String deviceId) {
        String url = String.format("%s/api/v1/devices/%s", deviceServiceUrl, deviceId);
        try {
            Map<String, Object> response = restTemplate.getForObject(url, Map.class);
            if (response == null || !"200".equals(String.valueOf(response.get("code")))) {
                log.warn("查询设备信息返回异常, deviceId={}, response={}", deviceId, response);
                return null;
            }
            Map<String, Object> data = (Map<String, Object>) response.get("data");
            if (data == null) {
                return null;
            }
            DeviceMeta meta = new DeviceMeta();
            meta.setDeviceCode(asString(data.get("deviceCode")));
            meta.setProductId(asString(data.get("productId")));
            meta.setTenantId(asLong(data.get("tenantId")));
            return meta;
        } catch (Exception e) {
            log.error("查询设备信息失败, deviceId={}, error={}", deviceId, e.getMessage());
            return null;
        }
    }

    /**
     * 按 productId 查询产品物模型，构建 identifier -> unit 映射
     *
     * @return identifier -> 单位 映射；查不到或调用失败时返回空 map
     */
    @SuppressWarnings("unchecked")
    public Map<String, String> getUnitMap(String productId) {
        Map<String, String> unitMap = new HashMap<>();
        if (productId == null || productId.isEmpty()) {
            return unitMap;
        }
        String url = String.format("%s/api/v1/products/%s/thing-models", deviceServiceUrl, productId);
        try {
            Map<String, Object> response = restTemplate.getForObject(url, Map.class);
            if (response == null || !"200".equals(String.valueOf(response.get("code")))) {
                log.warn("查询产品物模型返回异常, productId={}, response={}", productId, response);
                return unitMap;
            }
            Object data = response.get("data");
            if (!(data instanceof List)) {
                return unitMap;
            }
            for (Object item : (List<Object>) data) {
                if (!(item instanceof Map)) {
                    continue;
                }
                Map<String, Object> tm = (Map<String, Object>) item;
                String identifier = asString(tm.get("identifier"));
                String unit = asString(tm.get("unit"));
                if (identifier != null && !identifier.isEmpty() && unit != null) {
                    unitMap.put(identifier, unit);
                }
            }
        } catch (Exception e) {
            log.error("查询产品物模型失败, productId={}, error={}", productId, e.getMessage());
        }
        return unitMap;
    }

    private String asString(Object value) {
        return value == null ? null : String.valueOf(value);
    }

    private Long asLong(Object value) {
        if (value == null) {
            return null;
        }
        try {
            return Long.valueOf(String.valueOf(value));
        } catch (NumberFormatException e) {
            return null;
        }
    }
}
