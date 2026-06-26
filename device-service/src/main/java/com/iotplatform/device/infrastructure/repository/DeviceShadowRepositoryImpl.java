package com.iotplatform.device.infrastructure.repository;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.iotplatform.device.domain.entity.DeviceShadow;
import com.iotplatform.device.domain.repository.DeviceShadowRepository;
import com.iotplatform.device.infrastructure.mapper.DeviceShadowMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Repository;

import java.util.Optional;

/**
 * 设备影子仓储实现
 */
@Repository
@RequiredArgsConstructor
public class DeviceShadowRepositoryImpl implements DeviceShadowRepository {

    private final DeviceShadowMapper deviceShadowMapper;

    @Override
    public Optional<DeviceShadow> findById(String id) {
        DeviceShadow shadow = deviceShadowMapper.selectById(id);
        return Optional.ofNullable(shadow);
    }

    @Override
    public Optional<DeviceShadow> findByDeviceId(String deviceId) {
        LambdaQueryWrapper<DeviceShadow> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(DeviceShadow::getDeviceId, deviceId);
        DeviceShadow shadow = deviceShadowMapper.selectOne(wrapper);
        return Optional.ofNullable(shadow);
    }

    @Override
    public DeviceShadow save(DeviceShadow shadow) {
        deviceShadowMapper.insert(shadow);
        return shadow;
    }

    @Override
    public DeviceShadow update(DeviceShadow shadow) {
        deviceShadowMapper.updateById(shadow);
        return shadow;
    }

    @Override
    public void deleteById(String id) {
        deviceShadowMapper.deleteById(id);
    }

    @Override
    public void deleteByDeviceId(String deviceId) {
        LambdaQueryWrapper<DeviceShadow> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(DeviceShadow::getDeviceId, deviceId);
        deviceShadowMapper.delete(wrapper);
    }
}