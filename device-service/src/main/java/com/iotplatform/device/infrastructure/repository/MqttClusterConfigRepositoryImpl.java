package com.iotplatform.device.infrastructure.repository;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.toolkit.StringUtils;
import com.iotplatform.device.domain.entity.MqttClusterConfig;
import com.iotplatform.device.domain.repository.MqttClusterConfigRepository;
import com.iotplatform.device.infrastructure.mapper.MqttClusterConfigMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

/**
 * MQTT集群配置仓储实现
 *
 * @author IoT Platform
 * @date 2026-05-22
 */
@Repository
@RequiredArgsConstructor
public class MqttClusterConfigRepositoryImpl implements MqttClusterConfigRepository {

    private final MqttClusterConfigMapper mapper;

    @Override
    public MqttClusterConfig save(MqttClusterConfig config) {
        mapper.insert(config);
        return config;
    }

    @Override
    public void updateLoad(String id, Integer load) {
        MqttClusterConfig config = new MqttClusterConfig();
        config.setId(id);
        config.setCurrentLoad(load);
        mapper.updateById(config);
    }

    @Override
    public Optional<MqttClusterConfig> findById(String id) {
        return Optional.ofNullable(mapper.selectById(id));
    }

    @Override
    public Optional<MqttClusterConfig> findActiveByTenantId(Long tenantId) {
        // 优先查找租户专属配置
        LambdaQueryWrapper<MqttClusterConfig> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(MqttClusterConfig::getTenantId, tenantId)
               .eq(MqttClusterConfig::getStatus, 1)
               .orderByAsc(MqttClusterConfig::getPriority)
               .last("LIMIT 1");
        MqttClusterConfig config = mapper.selectOne(wrapper);

        if (config == null && tenantId != null) {
            // 租户无专属配置，查找公共配置
            return findDefaultConfig();
        }
        return Optional.ofNullable(config);
    }

    @Override
    public List<MqttClusterConfig> findAllActive() {
        LambdaQueryWrapper<MqttClusterConfig> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(MqttClusterConfig::getStatus, 1)
               .orderByAsc(MqttClusterConfig::getPriority);
        return mapper.selectList(wrapper);
    }

    @Override
    public Optional<MqttClusterConfig> findDefaultConfig() {
        LambdaQueryWrapper<MqttClusterConfig> wrapper = new LambdaQueryWrapper<>();
        wrapper.isNull(MqttClusterConfig::getTenantId)
               .eq(MqttClusterConfig::getStatus, 1)
               .orderByAsc(MqttClusterConfig::getPriority)
               .last("LIMIT 1");
        return Optional.ofNullable(mapper.selectOne(wrapper));
    }
}