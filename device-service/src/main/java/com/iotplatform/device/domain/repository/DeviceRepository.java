package com.iotplatform.device.domain.repository;

import com.iotplatform.device.domain.entity.Device;

import java.util.List;
import java.util.Optional;

/**
 * 设备仓储接口
 */
public interface DeviceRepository {

    /**
     * 根据ID查询
     */
    Optional<Device> findById(String id);

    /**
     * 根据设备编码查询
     */
    Optional<Device> findByDeviceCode(String deviceCode);

    /**
     * 根据产品ID查询设备列表
     */
    List<Device> findByProductId(String productId);

    /**
     * 根据租户ID查询设备列表
     */
    List<Device> findByTenantId(Long tenantId);

    /**
     * 保存设备
     */
    Device save(Device device);

    /**
     * 更新设备
     */
    Device update(Device device);

    /**
     * 删除设备
     */
    void deleteById(String id);

    /**
     * 统计产品下设备数量
     */
    long countByProductId(String productId);

    /**
     * 统计租户下设备数量
     */
    long countByTenantId(Long tenantId);

    /**
     * 根据租户ID和状态统计设备数量
     */
    long countByTenantIdAndStatus(Long tenantId, String status);

    /**
     * 分页查询设备列表
     */
    com.baomidou.mybatisplus.extension.plugins.pagination.Page<Device> findByQuery(Long tenantId, String productId, String deviceName, String status, int current, int size);

    /**
     * 更新设备用户ID
     */
    void updateUserId(String deviceId, Long userId);

    /**
     * 批量更新设备AuthKey
     */
    void batchUpdateAuthKey(List<String> deviceIds, List<String> authKeys);
}
