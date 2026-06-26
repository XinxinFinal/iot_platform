package com.iotplatform.device.infrastructure.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.iotplatform.device.domain.entity.DeviceSecret;
import org.apache.ibatis.annotations.Mapper;

/**
 * 设备密钥Mapper
 *
 * @author IoT Platform
 */
@Mapper
public interface DeviceSecretMapper extends BaseMapper<DeviceSecret> {
}
