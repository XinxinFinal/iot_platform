package com.iotplatform.virtualdevice.application.service;

import com.iotplatform.framework.common.util.JsonUtils;
import com.iotplatform.framework.redis.RedisTemplateHelper;
import com.iotplatform.virtualdevice.interfaces.dto.DeviceMessageRecord;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.TimeUnit;

/**
 * 设备消息记录器
 * 记录虚拟设备收发的消息到 Redis，供前端调试页面拉取展示。
 * 每个设备保留最近 {@link #MAX_MESSAGES} 条消息。
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class DeviceMessageRecorder {

    /** 消息方向：上行(设备→平台) */
    public static final String DIRECTION_UP = "UP";

    /** 消息方向：下行(平台→设备) */
    public static final String DIRECTION_DOWN = "DOWN";

    /** Redis Key 前缀 */
    private static final String REDIS_KEY_MESSAGES = "virtual:device:messages:";

    /** 每个设备保留的最大消息条数 */
    private static final int MAX_MESSAGES = 100;

    /** 消息记录过期时间(天) */
    private static final int TTL_DAYS = 1;

    private final RedisTemplateHelper redis;

    /**
     * 记录一条设备消息
     *
     * @param deviceId  设备ID
     * @param direction 方向(UP/DOWN)
     * @param topic     主题
     * @param method    消息类型
     * @param payload   消息内容
     */
    public void record(String deviceId, String direction, String topic, String method, String payload) {
        try {
            DeviceMessageRecord record = new DeviceMessageRecord(
                    deviceId, direction, topic, method, payload, System.currentTimeMillis());
            String key = REDIS_KEY_MESSAGES + deviceId;
            // 新消息放在列表头部
            redis.leftPush(key, JsonUtils.toJson(record));
            // 只保留最近 MAX_MESSAGES 条
            redis.listTrim(key, 0, MAX_MESSAGES - 1);
            redis.expire(key, TTL_DAYS, TimeUnit.DAYS);
        } catch (Exception e) {
            // 记录失败不影响主流程
            log.warn("记录设备消息失败: deviceId={}, error={}", deviceId, e.getMessage());
        }
    }

    /**
     * 获取设备最近的消息(时间倒序，最新在前)
     *
     * @param deviceId 设备ID
     * @param limit    返回条数上限
     */
    public List<DeviceMessageRecord> getRecent(String deviceId, int limit) {
        String key = REDIS_KEY_MESSAGES + deviceId;
        int end = Math.min(limit, MAX_MESSAGES) - 1;
        List<String> raw = redis.range(key, 0, end);
        List<DeviceMessageRecord> records = new ArrayList<>();
        if (raw != null) {
            for (String json : raw) {
                try {
                    records.add(JsonUtils.fromJson(json, DeviceMessageRecord.class));
                } catch (Exception e) {
                    log.warn("反序列化设备消息失败: {}", e.getMessage());
                }
            }
        }
        return records;
    }
}
