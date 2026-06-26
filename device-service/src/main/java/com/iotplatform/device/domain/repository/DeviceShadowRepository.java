package com.iotplatform.device.domain.repository;

import com.iotplatform.device.domain.entity.DeviceShadow;

import java.util.Optional;

/**
 * 设备影子仓储接口
 */
public interface DeviceShadowRepository {

    /**
     * 根据ID查询
     */
    Optional<DeviceShadow> findById(String id);

    /**
     * 根据设备ID查询影子
     */
    Optional<DeviceShadow> findByDeviceId(String deviceId);

    /**
     * 保存设备影子
     */
    DeviceShadow save(DeviceShadow shadow);

    /**
     * 更新设备影子
     */
    DeviceShadow update(DeviceShadow shadow);

    /**
     * 删除设备影子
     */
    void deleteById(String id);

    /**
     * 删除设备影子
     */
    void deleteByDeviceId(String deviceId);
}