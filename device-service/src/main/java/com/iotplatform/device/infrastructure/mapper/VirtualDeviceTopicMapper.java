package com.iotplatform.device.infrastructure.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.iotplatform.device.domain.entity.VirtualDeviceTopic;
import org.apache.ibatis.annotations.Mapper;

/**
 * 虚拟设备Topic配置 Mapper
 */
@Mapper
public interface VirtualDeviceTopicMapper extends BaseMapper<VirtualDeviceTopic> {
}