package com.iotplatform.device.infrastructure.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.iotplatform.device.domain.entity.MqttClusterConfig;
import org.apache.ibatis.annotations.Mapper;

/**
 * MQTT集群配置Mapper
 *
 * @author IoT Platform
 * @date 2026-05-22
 */
@Mapper
public interface MqttClusterConfigMapper extends BaseMapper<MqttClusterConfig> {
}