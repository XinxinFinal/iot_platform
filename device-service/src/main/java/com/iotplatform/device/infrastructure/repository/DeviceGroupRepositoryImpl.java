package com.iotplatform.device.infrastructure.repository;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.iotplatform.device.domain.entity.DeviceGroup;
import com.iotplatform.device.domain.repository.DeviceGroupRepository;
import com.iotplatform.device.infrastructure.mapper.DeviceGroupMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

/**
 * 设备分组仓储实现
 */
@Repository
@RequiredArgsConstructor
public class DeviceGroupRepositoryImpl implements DeviceGroupRepository {

    private final DeviceGroupMapper deviceGroupMapper;

    @Override
    public Optional<DeviceGroup> findById(String id) {
        DeviceGroup group = deviceGroupMapper.selectById(id);
        return Optional.ofNullable(group);
    }

    @Override
    public Optional<DeviceGroup> findByGroupCode(String groupCode) {
        LambdaQueryWrapper<DeviceGroup> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(DeviceGroup::getGroupCode, groupCode);
        DeviceGroup group = deviceGroupMapper.selectOne(wrapper);
        return Optional.ofNullable(group);
    }

    @Override
    public List<DeviceGroup> findByParentId(String parentId) {
        LambdaQueryWrapper<DeviceGroup> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(DeviceGroup::getParentId, parentId);
        return deviceGroupMapper.selectList(wrapper);
    }

    @Override
    public List<DeviceGroup> findByTenantId(Long tenantId) {
        LambdaQueryWrapper<DeviceGroup> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(DeviceGroup::getTenantId, tenantId);
        return deviceGroupMapper.selectList(wrapper);
    }

    @Override
    public DeviceGroup save(DeviceGroup group) {
        deviceGroupMapper.insert(group);
        return group;
    }

    @Override
    public DeviceGroup update(DeviceGroup group) {
        deviceGroupMapper.updateById(group);
        return group;
    }

    @Override
    public void deleteById(String id) {
        deviceGroupMapper.deleteById(id);
    }

    @Override
    public long countByTenantId(Long tenantId) {
        LambdaQueryWrapper<DeviceGroup> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(DeviceGroup::getTenantId, tenantId);
        return deviceGroupMapper.selectCount(wrapper);
    }
}