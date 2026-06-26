package com.iotplatform.device.domain.repository;

import com.iotplatform.device.domain.entity.DeviceGroup;

import java.util.List;
import java.util.Optional;

/**
 * 设备分组仓储接口
 */
public interface DeviceGroupRepository {

    /**
     * 根据ID查询
     */
    Optional<DeviceGroup> findById(String id);

    /**
     * 根据分组编码查询
     */
    Optional<DeviceGroup> findByGroupCode(String groupCode);

    /**
     * 根据父分组ID查询子分组
     */
    List<DeviceGroup> findByParentId(String parentId);

    /**
     * 根据租户ID查询分组列表
     */
    List<DeviceGroup> findByTenantId(Long tenantId);

    /**
     * 保存分组
     */
    DeviceGroup save(DeviceGroup group);

    /**
     * 更新分组
     */
    DeviceGroup update(DeviceGroup group);

    /**
     * 删除分组
     */
    void deleteById(String id);

    /**
     * 统计租户下分组数量
     */
    long countByTenantId(Long tenantId);
}