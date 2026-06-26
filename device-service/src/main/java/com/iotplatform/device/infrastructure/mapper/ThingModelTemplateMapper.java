package com.iotplatform.device.infrastructure.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.iotplatform.device.domain.entity.ThingModelTemplate;
import org.apache.ibatis.annotations.Mapper;

/**
 * 物模型标准功能模板Mapper
 */
@Mapper
public interface ThingModelTemplateMapper extends BaseMapper<ThingModelTemplate> {
}
