package com.iotplatform.device.infrastructure.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.iotplatform.device.domain.entity.DeviceGroup;
import org.apache.ibatis.annotations.Mapper;

/**
 * 设备分组Mapper接口
 */
@Mapper
public interface DeviceGroupMapper extends BaseMapper<DeviceGroup> {

}