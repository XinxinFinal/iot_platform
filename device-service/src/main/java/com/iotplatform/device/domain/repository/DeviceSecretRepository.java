package com.iotplatform.device.domain.repository;

import com.iotplatform.device.domain.entity.DeviceSecret;

import java.util.List;
import java.util.Optional;

/**
 * 设备密钥仓储接口
 *
 * @author IoT Platform
 */
public interface DeviceSecretRepository {

    /**
     * 保存
     */
    DeviceSecret save(DeviceSecret secret);

    /**
     * 更新（用于重置 DeviceSecret）
     */
    DeviceSecret update(DeviceSecret secret);

    /**
     * 根据设备ID查询
     */
    Optional<DeviceSecret> findByDeviceId(String deviceId);

    /**
     * 根据 productKey + deviceName 查询
     */
    Optional<DeviceSecret> findByProductKeyAndDeviceName(String productKey, String deviceName);

    /**
     * 根据产品ID查询
     */
    List<DeviceSecret> findByProductId(String productId);
}
