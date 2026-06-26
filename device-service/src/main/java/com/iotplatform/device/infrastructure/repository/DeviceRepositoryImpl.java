package com.iotplatform.device.infrastructure.repository;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.toolkit.StringUtils;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.iotplatform.device.domain.entity.Device;
import com.iotplatform.device.domain.repository.DeviceRepository;
import com.iotplatform.device.infrastructure.mapper.DeviceMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

/**
 * 设备仓储实现
 */
@Repository
@RequiredArgsConstructor
public class DeviceRepositoryImpl implements DeviceRepository {

    private final DeviceMapper deviceMapper;

    @Override
    public Optional<Device> findById(String id) {
        Device device = deviceMapper.selectById(id);
        return Optional.ofNullable(device);
    }

    @Override
    public Optional<Device> findByDeviceCode(String deviceCode) {
        LambdaQueryWrapper<Device> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(Device::getDeviceCode, deviceCode);
        Device device = deviceMapper.selectOne(wrapper);
        return Optional.ofNullable(device);
    }

    @Override
    public List<Device> findByProductId(String productId) {
        LambdaQueryWrapper<Device> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(Device::getProductId, productId);
        return deviceMapper.selectList(wrapper);
    }

    @Override
    public List<Device> findByTenantId(Long tenantId) {
        LambdaQueryWrapper<Device> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(Device::getTenantId, tenantId);
        return deviceMapper.selectList(wrapper);
    }

    @Override
    public Device save(Device device) {
        deviceMapper.insert(device);
        return device;
    }

    @Override
    public Device update(Device device) {
        deviceMapper.updateById(device);
        return device;
    }

    @Override
    public void deleteById(String id) {
        deviceMapper.deleteById(id);
    }

    @Override
    public long countByProductId(String productId) {
        LambdaQueryWrapper<Device> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(Device::getProductId, productId);
        return deviceMapper.selectCount(wrapper);
    }

    @Override
    public long countByTenantId(Long tenantId) {
        LambdaQueryWrapper<Device> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(Device::getTenantId, tenantId);
        return deviceMapper.selectCount(wrapper);
    }

    @Override
    public long countByTenantIdAndStatus(Long tenantId, String status) {
        LambdaQueryWrapper<Device> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(Device::getTenantId, tenantId)
               .eq(Device::getStatus, status);
        return deviceMapper.selectCount(wrapper);
    }

    @Override
    public Page<Device> findByQuery(Long tenantId, String productId, String deviceName, String status, int current, int size) {
        LambdaQueryWrapper<Device> wrapper = new LambdaQueryWrapper<>();
        if (tenantId != null) {
            wrapper.eq(Device::getTenantId, tenantId);
        }
        if (StringUtils.isNotBlank(productId)) {
            wrapper.eq(Device::getProductId, productId);
        }
        if (StringUtils.isNotBlank(deviceName)) {
            wrapper.like(Device::getDeviceName, deviceName);
        }
        if (StringUtils.isNotBlank(status)) {
            wrapper.eq(Device::getStatus, status);
        }
        wrapper.orderByDesc(Device::getCreatedTime);

        Page<Device> page = new Page<>(current, size);
        return deviceMapper.selectPage(page, wrapper);
    }

    @Override
    public void updateUserId(String deviceId, Long userId) {
        Device device = new Device();
        device.setId(deviceId);
        device.setUserId(userId);
        deviceMapper.updateById(device);
    }

    @Override
    public void batchUpdateAuthKey(List<String> deviceIds, List<String> authKeys) {
        for (int i = 0; i < deviceIds.size(); i++) {
            Device device = new Device();
            device.setId(deviceIds.get(i));
            device.setAuthKey(authKeys.get(i));
            deviceMapper.updateById(device);
        }
    }
}
