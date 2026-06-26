package com.iotplatform.device.infrastructure.repository;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.iotplatform.device.domain.entity.DeviceProvisionToken;
import com.iotplatform.device.domain.repository.DeviceProvisionTokenRepository;
import com.iotplatform.device.infrastructure.mapper.DeviceProvisionTokenMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.Optional;

/**
 * 配网Token仓储实现
 *
 * @author IoT Platform
 * @date 2026-05-22
 */
@Repository
@RequiredArgsConstructor
public class DeviceProvisionTokenRepositoryImpl implements DeviceProvisionTokenRepository {

    private final DeviceProvisionTokenMapper mapper;

    @Override
    public DeviceProvisionToken save(DeviceProvisionToken token) {
        mapper.insert(token);
        return token;
    }

    @Override
    public void updateStatus(String token, Integer status) {
        DeviceProvisionToken tokenEntity = new DeviceProvisionToken();
        tokenEntity.setToken(token);
        tokenEntity.setStatus(status);
        if (status == DeviceProvisionToken.STATUS_USED) {
            tokenEntity.setUsedAt(LocalDateTime.now());
        }
        mapper.updateById(tokenEntity);
    }

    @Override
    public void deleteByDeviceId(String deviceId) {
        LambdaQueryWrapper<DeviceProvisionToken> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(DeviceProvisionToken::getDeviceId, deviceId);
        mapper.delete(wrapper);
    }

    @Override
    public Optional<DeviceProvisionToken> findByToken(String token) {
        return Optional.ofNullable(mapper.selectById(token));
    }

    @Override
    public Optional<DeviceProvisionToken> findValidTokenByDeviceId(String deviceId) {
        LambdaQueryWrapper<DeviceProvisionToken> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(DeviceProvisionToken::getDeviceId, deviceId)
               .eq(DeviceProvisionToken::getStatus, DeviceProvisionToken.STATUS_UNUSED)
               .gt(DeviceProvisionToken::getExpiresAt, LocalDateTime.now())
               .orderByDesc(DeviceProvisionToken::getCreatedAt)
               .last("LIMIT 1");
        return Optional.ofNullable(mapper.selectOne(wrapper));
    }
}