package com.iotplatform.device.application.service;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.iotplatform.device.domain.entity.Device;
import com.iotplatform.device.domain.entity.DeviceSecret;
import com.iotplatform.device.domain.repository.DeviceRepository;
import com.iotplatform.device.domain.repository.DeviceSecretRepository;
import com.iotplatform.device.interfaces.dto.request.CreateDeviceCommand;
import com.iotplatform.device.interfaces.dto.request.DeviceQuery;
import com.iotplatform.device.interfaces.dto.request.UpdateDeviceCommand;
import com.iotplatform.device.interfaces.dto.response.DeviceSecretVO;
import com.iotplatform.device.interfaces.dto.response.DeviceStatsVO;
import com.iotplatform.device.interfaces.dto.response.DeviceVO;
import com.iotplatform.device.interfaces.dto.response.VirtualDeviceConfigVO;
import com.iotplatform.framework.common.result.PageResult;
import com.iotplatform.framework.redis.RedisTemplateHelper;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;

/**
 * 设备服务
 *
 * @author IoT Platform
 * @date 2026-05-01
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class DeviceService {

    private final DeviceRepository deviceRepository;
    private final DeviceRegistrationService deviceRegistrationService;
    private final DeviceSecretRepository deviceSecretRepository;
    private final RedisTemplateHelper redis;

    /** Golang 验签读取的设备密钥 Redis Key 前缀（value=deviceSecret，key 与 MQTT username 一致） */
    private static final String REDIS_DEVICE_SECRET_KEY = "iot:device:secret:";

    @Value("${device.mqtt.broker:tcp://119.91.126.196:1883}")
    private String mqttBroker;
    /**
     * 创建设备
     */
    @Transactional
    public DeviceVO createDevice(CreateDeviceCommand command) {
        log.info("创建设备, deviceCode={}, productId={}", command.getDeviceCode(), command.getProductId());

        // 检查设备编码是否已存在
        deviceRepository.findByDeviceCode(command.getDeviceCode())
                .ifPresent(d -> {
                    throw new RuntimeException("设备编码已存在");
                });

        Device device = new Device();
        BeanUtils.copyProperties(command, device);
        device.setStatus("INACTIVE"); // 默认未激活

        Device saved = deviceRepository.save(device);
        log.info("设备创建成功, deviceId={}", saved.getId());
        return convertToVO(saved);
    }

    /**
     * 更新设备
     */
    @Transactional
    public DeviceVO updateDevice(UpdateDeviceCommand command) {
        log.info("更新设备, deviceId={}", command.getId());

        Device device = deviceRepository.findById(command.getId())
                .orElseThrow(() -> new RuntimeException("设备不存在"));

        if (command.getDeviceName() != null) {
            device.setDeviceName(command.getDeviceName());
        }
        if (command.getDeviceType() != null) {
            device.setDeviceType(command.getDeviceType());
        }
        if (command.getDescription() != null) {
            device.setDescription(command.getDescription());
        }

        Device updated = deviceRepository.update(device);
        log.info("设备更新成功, deviceId={}", updated.getId());
        return convertToVO(updated);
    }

    /**
     * 获取设备详情
     */
    @Transactional(readOnly = true)
    public DeviceVO getDevice(String id) {
        log.debug("获取设备详情, deviceId={}", id);

        Device device = deviceRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("设备不存在"));
        return convertToVO(device);
    }

    /**
     * 删除设备
     */
    @Transactional
    public void deleteDevice(String id) {
        log.info("删除设备, deviceId={}", id);

        deviceRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("设备不存在"));

        // 先撤销凭证（DB 置撤销 + 删 Redis 缓存），避免删除后设备在 TTL 内仍能通过认证
        deviceRegistrationService.revokeCredentials(id);

        deviceRepository.deleteById(id);

        log.info("设备删除成功, deviceId={}", id);
    }

    /**
     * 查询设备列表（分页）
     */
    @Transactional(readOnly = true)
    public PageResult<DeviceVO> queryDevices(DeviceQuery query) {
        log.debug("查询设备列表, tenantId={}, productId={}, deviceName={}, status={}",
                query.getTenantId(), query.getProductId(), query.getDeviceName(), query.getStatus());

        Page<Device> page = deviceRepository.findByQuery(
                query.getTenantId(),
                query.getProductId(),
                query.getDeviceName(),
                query.getStatus(),
                query.getCurrent(),
                query.getSize()
        );

        return PageResult.of(
                page.getRecords().stream().map(this::convertToVO).toList(),
                page.getTotal(),
                page.getCurrent(),
                page.getSize()
        );
    }

    /**
     * 根据设备编码获取设备
     */
    @Transactional(readOnly = true)
    public DeviceVO getDeviceByCode(String deviceCode) {
        log.debug("根据设备编码获取设备, deviceCode={}", deviceCode);

        Device device = deviceRepository.findByDeviceCode(deviceCode)
                .orElseThrow(() -> new RuntimeException("设备不存在"));
        return convertToVO(device);
    }

    /**
     * 更新设备状态
     */
    @Transactional
    public void updateDeviceStatus(String id, String status) {
        log.info("更新设备状态, deviceId={}, status={}", id, status);

        Device device = deviceRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("设备不存在"));
        device.setStatus(status);
        deviceRepository.update(device);
    }

    /**
     * 更新设备最后在线时间
     */
    @Transactional
    public void updateLastOnlineTime(String id) {
        log.debug("更新设备最后在线时间, deviceId={}", id);

        Device device = deviceRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("设备不存在"));
        device.setLastOnlineTime(LocalDateTime.now());
        deviceRepository.update(device);
    }

    /**
     * 获取设备实体（内部使用）
     */
    @Transactional(readOnly = true)
    public Device getDeviceEntity(String id) {
        return deviceRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("设备不存在"));
    }

    /**
     * 获取设备密钥（阿里三要素+broker，供虚拟设备/调试使用）
     */
    @Transactional(readOnly = true)
    public DeviceSecretVO getDeviceSecret(String deviceId) {
        DeviceSecret secret = deviceSecretRepository.findByDeviceId(deviceId)
                .orElseThrow(() -> new RuntimeException("设备密钥不存在，请在生产管理创建设备"));

        // 解析 broker 地址，去掉 tcp:// 前缀
        String brokerAddress = mqttBroker.replaceFirst("^tcp://", "");
        String host = brokerAddress;
        int port = 1883;
        int colonIdx = brokerAddress.lastIndexOf(':');
        if (colonIdx > 0) {
            host = brokerAddress.substring(0, colonIdx);
            try {
                port = Integer.parseInt(brokerAddress.substring(colonIdx + 1));
            } catch (NumberFormatException ignored) { }
        }

        // 写穿 Redis 验签缓存，确保 broker 端密钥与 device_secret 表一致（自愈缺失/陈旧的缓存）
        redis.set(REDIS_DEVICE_SECRET_KEY + secret.getDeviceName() + "&" + secret.getProductKey(),
                secret.getDeviceSecret());

        return new DeviceSecretVO(
                secret.getProductKey(),
                secret.getDeviceName(),
                secret.getDeviceSecret(),
                host,
                port);
    }

    /**
     * 获取设备统计信息
     */
    @Transactional(readOnly = true)
    public DeviceStatsVO getDeviceStats(Long tenantId) {
        log.info("获取设备统计信息, tenantId={}", tenantId);

        long total = deviceRepository.countByTenantId(tenantId);
        long online = deviceRepository.countByTenantIdAndStatus(tenantId, "ONLINE");
        long offline = deviceRepository.countByTenantIdAndStatus(tenantId, "OFFLINE");

        DeviceStatsVO stats = new DeviceStatsVO();
        stats.setTotal(total);
        stats.setOnline(online);
        stats.setOffline(offline);
        stats.setProductCount(0L); // TODO: 后续从产品服务获取
        stats.setAlertCount(0L);   // TODO: 后续从告警服务获取
        return stats;
    }

    /**
     * 获取虚拟设备配置
     */
    @Transactional(readOnly = true)
    public VirtualDeviceConfigVO getVirtualDeviceConfig(String id) {
        log.info("获取虚拟设备配置, deviceId={}", id);

        Device device = deviceRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("设备不存在"));

        if (!Boolean.TRUE.equals(device.getIsVirtual())) {
            throw new RuntimeException("该设备不是虚拟设备");
        }

        VirtualDeviceConfigVO config = new VirtualDeviceConfigVO();
        config.setDeviceId(device.getId());
        config.setDeviceCode(device.getDeviceCode());
        config.setProductId(device.getProductId());
        config.setTenantId(device.getTenantId());
        config.setProtocol(device.getProtocol());
        config.setConfigJson(device.getVirtualConfig());
        return config;
    }

    private DeviceVO convertToVO(Device device) {
        DeviceVO vo = new DeviceVO();
        BeanUtils.copyProperties(device, vo);
        if (device.getLastOnlineTime() != null) {
            vo.setLastOnlineTime(device.getLastOnlineTime().toString());
        }
        if (device.getCreatedTime() != null) {
            vo.setCreatedTime(device.getCreatedTime().toString());
        }
        return vo;
    }
}
