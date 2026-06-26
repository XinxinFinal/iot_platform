package com.iotplatform.device.infrastructure.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.iotplatform.device.domain.entity.DeviceShadow;
import org.apache.ibatis.annotations.Mapper;

/**
 * 设备影子Mapper接口
 */
@Mapper
public interface DeviceShadowMapper extends BaseMapper<DeviceShadow> {

}