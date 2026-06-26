package com.iotplatform.device.infrastructure.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.iotplatform.device.domain.entity.ThingModel;
import org.apache.ibatis.annotations.Mapper;

/**
 * 物模型Mapper接口
 */
@Mapper
public interface ThingModelMapper extends BaseMapper<ThingModel> {

}