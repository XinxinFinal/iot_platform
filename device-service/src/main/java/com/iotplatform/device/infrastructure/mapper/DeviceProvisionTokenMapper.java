package com.iotplatform.device.infrastructure.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.iotplatform.device.domain.entity.DeviceProvisionToken;
import org.apache.ibatis.annotations.Mapper;

/**
 * 配网Token Mapper
 *
 * @author IoT Platform
 * @date 2026-05-22
 */
@Mapper
public interface DeviceProvisionTokenMapper extends BaseMapper<DeviceProvisionToken> {
}