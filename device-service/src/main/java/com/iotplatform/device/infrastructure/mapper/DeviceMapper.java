package com.iotplatform.device.infrastructure.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.iotplatform.device.domain.entity.Device;
import org.apache.ibatis.annotations.Mapper;

/**
 * 设备Mapper接口
 */
@Mapper
public interface DeviceMapper extends BaseMapper<Device> {

}
