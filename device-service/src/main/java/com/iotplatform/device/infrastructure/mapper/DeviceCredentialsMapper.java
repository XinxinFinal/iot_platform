package com.iotplatform.device.infrastructure.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.iotplatform.device.domain.entity.DeviceCredentials;
import org.apache.ibatis.annotations.Mapper;

/**
 * 设备凭证Mapper
 *
 * @author IoT Platform
 * @date 2026-05-22
 */
@Mapper
public interface DeviceCredentialsMapper extends BaseMapper<DeviceCredentials> {
}