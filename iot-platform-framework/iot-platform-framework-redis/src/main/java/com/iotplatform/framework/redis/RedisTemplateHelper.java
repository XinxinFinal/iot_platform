package com.iotplatform.framework.redis;

import com.fasterxml.jackson.core.type.TypeReference;
import com.iotplatform.framework.common.util.JsonUtils;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Component;

import java.time.Duration;
import java.util.Collection;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.TimeUnit;

/**
 * Redis 模板辅助类
 *
 * @author IoT Platform
 * @date 2026-04-29
 */
@Slf4j
@Component
@RequiredArgsConstructor
public class RedisTemplateHelper {

    private final StringRedisTemplate stringRedisTemplate;

    // ─────────────────────────────────────────────────────────────
    // String 操作
    // ─────────────────────────────────────────────────────────────

    /**
     * 设置值
     */
    public void set(String key, String value) {
        stringRedisTemplate.opsForValue().set(key, value);
    }

    /**
     * 设置值 (带过期时间)
     */
    public void set(String key, String value, long timeout, TimeUnit unit) {
        stringRedisTemplate.opsForValue().set(key, value, timeout, unit);
    }

    /**
     * 设置值 (带过期时间 Duration)
     */
    public void set(String key, String value, Duration duration) {
        stringRedisTemplate.opsForValue().set(key, value, duration);
    }

    /**
     * 获取值
     */
    public String get(String key) {
        return stringRedisTemplate.opsForValue().get(key);
    }

    /**
     * 递增
     */
    public Long increment(String key) {
        return stringRedisTemplate.opsForValue().increment(key);
    }

    /**
     * 递增指定值
     */
    public Long increment(String key, long delta) {
        return stringRedisTemplate.opsForValue().increment(key, delta);
    }

    /**
     * 递减
     */
    public Long decrement(String key) {
        return stringRedisTemplate.opsForValue().decrement(key);
    }

    // ─────────────────────────────────────────────────────────────
    // Object 操作 (JSON序列化)
    // ─────────────────────────────────────────────────────────────

    /**
     * 设置对象
     */
    public <T> void setObject(String key, T value) {
        set(key, JsonUtils.toJson(value));
    }

    /**
     * 设置对象 (带过期时间)
     */
    public <T> void setObject(String key, T value, long timeout, TimeUnit unit) {
        set(key, JsonUtils.toJson(value), timeout, unit);
    }

    /**
     * 设置对象 (带过期时间 Duration)
     */
    public <T> void setObject(String key, T value, Duration duration) {
        set(key, JsonUtils.toJson(value), duration);
    }

    /**
     * 获取对象
     */
    public <T> T getObject(String key, Class<T> clazz) {
        String json = get(key);
        return JsonUtils.fromJson(json, clazz);
    }

    /**
     * 获取对象 (复杂类型)
     */
    public <T> T getObject(String key, TypeReference<T> typeRef) {
        String json = get(key);
        return JsonUtils.fromJson(json, typeRef);
    }

    // ─────────────────────────────────────────────────────────────
    // Hash 操作
    // ─────────────────────────────────────────────────────────────

    /**
     * 设置 Hash
     */
    public void hashPut(String key, String hashKey, String value) {
        stringRedisTemplate.opsForHash().put(key, hashKey, value);
    }

    /**
     * 批量设置 Hash
     */
    public void hashPutAll(String key, Map<String, String> map) {
        stringRedisTemplate.opsForHash().putAll(key, map);
    }

    /**
     * 设置 Hash (对象)
     */
    public <T> void hashPutObject(String key, String hashKey, T value) {
        hashPut(key, hashKey, JsonUtils.toJson(value));
    }

    /**
     * 获取 Hash 值
     */
    public Object hashGet(String key, String hashKey) {
        return stringRedisTemplate.opsForHash().get(key, hashKey);
    }

    /**
     * 获取 Hash 值 (对象)
     */
    public <T> T hashGetObject(String key, String hashKey, Class<T> clazz) {
        Object value = hashGet(key, hashKey);
        if (value == null) {
            return null;
        }
        return JsonUtils.fromJson(value.toString(), clazz);
    }

    /**
     * 获取整个 Hash
     */
    public Map<Object, Object> hashGetAll(String key) {
        return stringRedisTemplate.opsForHash().entries(key);
    }

    /**
     * 删除 Hash 值
     */
    public Long hashDelete(String key, Object... hashKeys) {
        return stringRedisTemplate.opsForHash().delete(key, hashKeys);
    }

    // ─────────────────────────────────────────────────────────────
    // Set 操作
    // ─────────────────────────────────────────────────────────────

    /**
     * 添加 Set 成员
     */
    public Long setAdd(String key, String... values) {
        return stringRedisTemplate.opsForSet().add(key, values);
    }

    /**
     * 获取 Set 所有成员
     */
    public Set<String> setMembers(String key) {
        return stringRedisTemplate.opsForSet().members(key);
    }

    /**
     * 判断是否为 Set 成员
     */
    public Boolean isMember(String key, String value) {
        return stringRedisTemplate.opsForSet().isMember(key, value);
    }

    /**
     * 从 Set 中删除成员
     */
    public Long setRemove(String key, String... values) {
        return stringRedisTemplate.opsForSet().remove(key, values);
    }

    // ─────────────────────────────────────────────────────────────
    // List 操作
    // ─────────────────────────────────────────────────────────────

    /**
     * 左侧添加
     */
    public Long leftPush(String key, String value) {
        return stringRedisTemplate.opsForList().leftPush(key, value);
    }

    /**
     * 右侧添加
     */
    public Long rightPush(String key, String value) {
        return stringRedisTemplate.opsForList().rightPush(key, value);
    }

    /**
     * 获取 List 范围
     */
    public List<String> range(String key, long start, long end) {
        return stringRedisTemplate.opsForList().range(key, start, end);
    }

    /**
     * 裁剪 List，只保留 [start, end] 区间的元素
     */
    public void listTrim(String key, long start, long end) {
        stringRedisTemplate.opsForList().trim(key, start, end);
    }

    /**
     * 获取 List 长度
     */
    public Long listSize(String key) {
        return stringRedisTemplate.opsForList().size(key);
    }

    // ─────────────────────────────────────────────────────────────
    // 通用操作
    // ─────────────────────────────────────────────────────────────

    /**
     * 删除 key
     */
    public Boolean delete(String key) {
        return stringRedisTemplate.delete(key);
    }

    /**
     * 批量删除 key
     */
    public Long delete(Collection<String> keys) {
        return stringRedisTemplate.delete(keys);
    }

    /**
     * 判断 key 是否存在
     */
    public Boolean hasKey(String key) {
        return stringRedisTemplate.hasKey(key);
    }

    /**
     * 设置过期时间
     */
    public Boolean expire(String key, long timeout, TimeUnit unit) {
        return stringRedisTemplate.expire(key, timeout, unit);
    }

    /**
     * 获取过期时间
     */
    public Long getExpire(String key) {
        return stringRedisTemplate.getExpire(key);
    }
}