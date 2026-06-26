package com.iotplatform.device.domain.repository;

import com.iotplatform.device.domain.entity.DeviceProvisionToken;

import java.util.Optional;

/**
 * 配网Token仓储接口
 *
 * @author IoT Platform
 * @date 2026-05-22
 */
public interface DeviceProvisionTokenRepository {

    /**
     * 根据Token查询
     */
    Optional<DeviceProvisionToken> findByToken(String token);

    /**
     * 根据设备ID查询最新的有效Token
     */
    Optional<DeviceProvisionToken> findValidTokenByDeviceId(String deviceId);

    /**
     * 保存Token
     */
    DeviceProvisionToken save(DeviceProvisionToken token);

    /**
     * 更新状态
     */
    void updateStatus(String token, Integer status);

    /**
     * 删除设备的所有Token
     */
    void deleteByDeviceId(String deviceId);
}