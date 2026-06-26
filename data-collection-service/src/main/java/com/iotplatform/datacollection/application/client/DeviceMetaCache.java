package com.iotplatform.datacollection.application.client;

import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

/**
 * 设备信息 / 物模型单位 的本地 TTL 缓存
 * <p>
 * 上报数据量大，落库前需频繁回填 deviceCode / unit，直接每条消息查 device-service 会造成压力。
 * 此处用 {@link ConcurrentHashMap} + 时间戳做轻量缓存，设备/物模型变更后最长 TTL 秒生效。
 *
 * @author IoT Platform
 */
@Slf4j
@Component
public class DeviceMetaCache {

    private final DeviceServiceClient deviceServiceClient;

    /** 缓存有效期（秒），默认 5 分钟 */
    @Value("${device-service.meta-cache-ttl-seconds:300}")
    private long ttlSeconds;

    private final Map<String, Cached<DeviceMeta>> deviceMetaCache = new ConcurrentHashMap<>();

    private final Map<String, Cached<Map<String, String>>> unitMapCache = new ConcurrentHashMap<>();

    public DeviceMetaCache(DeviceServiceClient deviceServiceClient) {
        this.deviceServiceClient = deviceServiceClient;
    }

    /**
     * 获取设备信息（带缓存）
     */
    public DeviceMeta getDeviceMeta(String deviceId) {
        Cached<DeviceMeta> cached = deviceMetaCache.get(deviceId);
        if (cached != null && !cached.isExpired(ttlSeconds)) {
            return cached.value;
        }
        DeviceMeta meta = deviceServiceClient.getDeviceMeta(deviceId);
        deviceMetaCache.put(deviceId, new Cached<>(meta));
        return meta;
    }

    /**
     * 获取产品物模型 identifier -> unit 映射（带缓存）
     */
    public Map<String, String> getUnitMap(String productId) {
        Cached<Map<String, String>> cached = unitMapCache.get(productId);
        if (cached != null && !cached.isExpired(ttlSeconds)) {
            return cached.value;
        }
        Map<String, String> unitMap = deviceServiceClient.getUnitMap(productId);
        unitMapCache.put(productId, new Cached<>(unitMap));
        return unitMap;
    }

    /**
     * 缓存项：值 + 写入时间戳
     */
    private static class Cached<T> {
        private final T value;
        private final long timestamp;

        Cached(T value) {
            this.value = value;
            this.timestamp = System.currentTimeMillis();
        }

        boolean isExpired(long ttlSeconds) {
            return System.currentTimeMillis() - timestamp > ttlSeconds * 1000;
        }
    }
}
