package com.iotplatform.device.infrastructure.repository;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.iotplatform.device.domain.entity.DeviceSecret;
import com.iotplatform.device.domain.repository.DeviceSecretRepository;
import com.iotplatform.device.infrastructure.mapper.DeviceSecretMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

/**
 * 设备密钥仓储实现
 *
 * @author IoT Platform
 */
@Repository
@RequiredArgsConstructor
public class DeviceSecretRepositoryImpl implements DeviceSecretRepository {

    private final DeviceSecretMapper deviceSecretMapper;

    @Override
    public DeviceSecret save(DeviceSecret secret) {
        deviceSecretMapper.insert(secret);
        return secret;
    }

    @Override
    public DeviceSecret update(DeviceSecret secret) {
        deviceSecretMapper.updateById(secret);
        return secret;
    }

    @Override
    public Optional<DeviceSecret> findByDeviceId(String deviceId) {
        return Optional.ofNullable(deviceSecretMapper.selectOne(
                new LambdaQueryWrapper<DeviceSecret>().eq(DeviceSecret::getDeviceId, deviceId)));
    }

    @Override
    public Optional<DeviceSecret> findByProductKeyAndDeviceName(String productKey, String deviceName) {
        return Optional.ofNullable(deviceSecretMapper.selectOne(
                new LambdaQueryWrapper<DeviceSecret>()
                        .eq(DeviceSecret::getProductKey, productKey)
                        .eq(DeviceSecret::getDeviceName, deviceName)));
    }

    @Override
    public List<DeviceSecret> findByProductId(String productId) {
        return deviceSecretMapper.selectList(
                new LambdaQueryWrapper<DeviceSecret>().eq(DeviceSecret::getProductId, productId));
    }
}
