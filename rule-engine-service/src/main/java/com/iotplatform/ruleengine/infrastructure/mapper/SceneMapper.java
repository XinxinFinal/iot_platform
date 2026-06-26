package com.iotplatform.ruleengine.infrastructure.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.iotplatform.ruleengine.domain.entity.Scene;
import org.apache.ibatis.annotations.Mapper;

/**
 * 场景 Mapper
 *
 * @author IoT Platform
 */
@Mapper
public interface SceneMapper extends BaseMapper<Scene> {
}
