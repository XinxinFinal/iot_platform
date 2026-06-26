package com.iotplatform.device.domain.repository;

import com.iotplatform.device.domain.entity.DeviceCredentials;

import java.util.Optional;

/**
 * 设备凭证仓储接口
 *
 * @author IoT Platform
 * @date 2026-05-22
 */
public interface DeviceCredentialsRepository {

    /**
     * 根据ID查询
     */
    Optional<DeviceCredentials> findById(String id);

    /**
     * 根据设备ID查询
     */
    Optional<DeviceCredentials> findByDeviceId(String deviceId);

    /**
     * 保存凭证
     */
    DeviceCredentials save(DeviceCredentials credentials);

    /**
     * 更新凭证
     */
    DeviceCredentials update(DeviceCredentials credentials);

    /**
     * 根据设备ID删除
     */
    void deleteByDeviceId(String deviceId);

    /**
     * 更新状态
     */
    void updateStatus(String id, Integer status);

    /**
     * 更新使用信息
     */
    void updateUsageInfo(String id);
}