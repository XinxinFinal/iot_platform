package com.iotplatform.device.infrastructure.repository;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.toolkit.StringUtils;
import com.iotplatform.device.domain.entity.DeviceCredentials;
import com.iotplatform.device.domain.repository.DeviceCredentialsRepository;
import com.iotplatform.device.infrastructure.mapper.DeviceCredentialsMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.Optional;

/**
 * 设备凭证仓储实现
 *
 * @author IoT Platform
 * @date 2026-05-22
 */
@Repository
@RequiredArgsConstructor
public class DeviceCredentialsRepositoryImpl implements DeviceCredentialsRepository {

    private final DeviceCredentialsMapper mapper;

    @Override
    public DeviceCredentials save(DeviceCredentials credentials) {
        mapper.insert(credentials);
        return credentials;
    }

    @Override
    public DeviceCredentials update(DeviceCredentials credentials) {
        mapper.updateById(credentials);
        return credentials;
    }

    @Override
    public void deleteByDeviceId(String deviceId) {
        LambdaQueryWrapper<DeviceCredentials> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(DeviceCredentials::getDeviceId, deviceId);
        mapper.delete(wrapper);
    }

    @Override
    public void updateStatus(String id, Integer status) {
        DeviceCredentials credentials = new DeviceCredentials();
        credentials.setId(id);
        credentials.setStatus(status);
        mapper.updateById(credentials);
    }

    @Override
    public void updateUsageInfo(String id) {
        DeviceCredentials credentials = new DeviceCredentials();
        credentials.setId(id);
        credentials.setLastUsedAt(LocalDateTime.now());
        DeviceCredentials existing = mapper.selectById(id);
        credentials.setUseCount(existing.getUseCount() + 1);
        if (existing.getFirstUsedAt() == null) {
            credentials.setFirstUsedAt(LocalDateTime.now());
        }
        mapper.updateById(credentials);
    }

    @Override
    public Optional<DeviceCredentials> findById(String id) {
        return Optional.ofNullable(mapper.selectById(id));
    }

    @Override
    public Optional<DeviceCredentials> findByDeviceId(String deviceId) {
        LambdaQueryWrapper<DeviceCredentials> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(DeviceCredentials::getDeviceId, deviceId)
               .orderByDesc(DeviceCredentials::getCreatedAt)
               .last("LIMIT 1");
        return Optional.ofNullable(mapper.selectOne(wrapper));
    }
}