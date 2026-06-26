package com.iotplatform.device.domain.repository;

import com.iotplatform.device.domain.entity.MqttClusterConfig;

import java.util.List;
import java.util.Optional;

/**
 * MQTT集群配置仓储接口
 *
 * @author IoT Platform
 * @date 2026-05-22
 */
public interface MqttClusterConfigRepository {

    /**
     * 根据ID查询
     */
    Optional<MqttClusterConfig> findById(String id);

    /**
     * 查询租户专属配置（优先）或公共配置
     */
    Optional<MqttClusterConfig> findActiveByTenantId(Long tenantId);

    /**
     * 查询所有可用配置（按优先级排序）
     */
    List<MqttClusterConfig> findAllActive();

    /**
     * 查询公共配置
     */
    Optional<MqttClusterConfig> findDefaultConfig();

    /**
     * 保存配置
     */
    MqttClusterConfig save(MqttClusterConfig config);

    /**
     * 更新负载
     */
    void updateLoad(String id, Integer load);
}