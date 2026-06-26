package com.iotplatform.device.infrastructure.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.iotplatform.device.domain.entity.ProductTopicConfig;
import org.apache.ibatis.annotations.Mapper;

/**
 * 产品Topic配置 Mapper
 */
@Mapper
public interface ProductTopicConfigMapper extends BaseMapper<ProductTopicConfig> {
}