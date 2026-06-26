package com.iotplatform.auth.infrastructure.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.iotplatform.auth.domain.entity.AiModelConfig;
import org.apache.ibatis.annotations.Mapper;

/**
 * AI 模型配置 Mapper
 *
 * @author IoT Platform
 */
@Mapper
public interface AiModelConfigMapper extends BaseMapper<AiModelConfig> {
}
