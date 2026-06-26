package com.iotplatform.device.application.service;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.iotplatform.device.domain.entity.DeviceShadow;
import com.iotplatform.device.domain.repository.DeviceShadowRepository;
import com.iotplatform.device.interfaces.dto.response.DeviceShadowVO;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.BeanUtils;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.LinkedHashMap;
import java.util.Map;

/**
 * 设备影子服务
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class DeviceShadowService {

    private final DeviceShadowRepository deviceShadowRepository;

    private static final ObjectMapper OBJECT_MAPPER = new ObjectMapper();

    /**
     * 获取设备影子
     */
    @Transactional(readOnly = true)
    public DeviceShadowVO getByDeviceId(String deviceId) {
        log.debug("获取设备影子, deviceId={}", deviceId);

        DeviceShadow shadow = deviceShadowRepository.findByDeviceId(deviceId)
                .orElseThrow(() -> new RuntimeException("设备影子不存在"));
        return convertToVO(shadow);
    }

    /**
     * 更新设备影子（期望值）
     */
    @Transactional
    public DeviceShadowVO updateDesired(String deviceId, String desired) {
        log.info("更新设备影子期望值, deviceId={}", deviceId);

        DeviceShadow shadow = deviceShadowRepository.findByDeviceId(deviceId)
                .orElseThrow(() -> new RuntimeException("设备影子不存在"));

        shadow.setDesired(desired);
        shadow.setVersion(shadow.getVersion() + 1);

        DeviceShadow updated = deviceShadowRepository.update(shadow);
        log.info("设备影子期望值更新成功, deviceId={}, version={}", deviceId, updated.getVersion());
        return convertToVO(updated);
    }

    /**
     * 更新设备影子（报告值）
     */
    @Transactional
    public DeviceShadowVO updateReported(String deviceId, String reported) {
        log.info("更新设备影子报告值, deviceId={}", deviceId);

        DeviceShadow shadow = deviceShadowRepository.findByDeviceId(deviceId)
                .orElseThrow(() -> new RuntimeException("设备影子不存在"));

        shadow.setReported(reported);
        shadow.setVersion(shadow.getVersion() + 1);

        DeviceShadow updated = deviceShadowRepository.update(shadow);
        log.info("设备影子报告值更新成功, deviceId={}, version={}", deviceId, updated.getVersion());
        return convertToVO(updated);
    }

    /**
     * 合并更新设备影子报告值（按属性合并，保留既有属性）
     * <p>
     * 用于虚拟设备状态同步：设备每次只上报/下发部分属性时，将新属性累积到既有 reported 上，
     * 避免 {@link #updateReported} 的整体覆盖把未上报的历史属性冲掉。
     */
    @Transactional
    public DeviceShadowVO mergeReportedProperties(String deviceId, Map<String, Object> properties) {
        log.info("合并更新设备影子报告值, deviceId={}, count={}", deviceId, properties != null ? properties.size() : 0);

        // 影子不存在则自动创建（虚拟设备可能尚未初始化影子）
        DeviceShadow shadow = deviceShadowRepository.findByDeviceId(deviceId).orElse(null);
        boolean isNew = shadow == null;
        if (isNew) {
            shadow = new DeviceShadow();
            shadow.setDeviceId(deviceId);
            shadow.setVersion(0L);
        }

        Map<String, Object> merged = new LinkedHashMap<>();
        // 先放既有 reported
        String existing = shadow.getReported();
        if (existing != null && !existing.isBlank()) {
            try {
                Map<String, Object> old = OBJECT_MAPPER.readValue(existing, new TypeReference<Map<String, Object>>() {});
                if (old != null) {
                    merged.putAll(old);
                }
            } catch (JsonProcessingException e) {
                log.warn("解析既有 reported 失败，将忽略历史值, deviceId={}, error={}", deviceId, e.getMessage());
            }
        }
        // 合并新属性（覆盖同名）
        if (properties != null) {
            merged.putAll(properties);
        }

        try {
            shadow.setReported(OBJECT_MAPPER.writeValueAsString(merged));
        } catch (JsonProcessingException e) {
            throw new RuntimeException("序列化设备影子报告值失败", e);
        }
        shadow.setVersion((shadow.getVersion() == null ? 0L : shadow.getVersion()) + 1);

        DeviceShadow updated = isNew ? deviceShadowRepository.save(shadow) : deviceShadowRepository.update(shadow);
        log.info("设备影子报告值{}成功, deviceId={}, version={}", isNew ? "创建" : "合并", deviceId, updated.getVersion());
        return convertToVO(updated);
    }

    /**
     * 创建设备影子
     */
    @Transactional
    public DeviceShadowVO createShadow(String deviceId) {
        log.info("创建设备影子, deviceId={}", deviceId);

        deviceShadowRepository.findByDeviceId(deviceId)
                .ifPresent(s -> {
                    throw new RuntimeException("设备影子已存在");
                });

        DeviceShadow shadow = new DeviceShadow();
        shadow.setDeviceId(deviceId);
        shadow.setVersion(0L);

        DeviceShadow saved = deviceShadowRepository.save(shadow);
        log.info("设备影子创建成功, shadowId={}", saved.getId());
        return convertToVO(saved);
    }

    /**
     * 删除设备影子
     */
    @Transactional
    public void deleteByDeviceId(String deviceId) {
        log.info("删除设备影子, deviceId={}", deviceId);
        deviceShadowRepository.deleteByDeviceId(deviceId);
        log.info("设备影子删除成功, deviceId={}", deviceId);
    }

    private DeviceShadowVO convertToVO(DeviceShadow shadow) {
        DeviceShadowVO vo = new DeviceShadowVO();
        BeanUtils.copyProperties(shadow, vo);
        if (shadow.getCreatedTime() != null) {
            vo.setCreatedTime(shadow.getCreatedTime().toString());
        }
        if (shadow.getUpdatedTime() != null) {
            vo.setUpdatedTime(shadow.getUpdatedTime().toString());
        }
        return vo;
    }
}