package com.iotplatform.ruleengine.infrastructure.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.iotplatform.ruleengine.domain.entity.SceneLog;
import org.apache.ibatis.annotations.Mapper;

/**
 * 场景日志 Mapper
 *
 * @author IoT Platform
 */
@Mapper
public interface SceneLogMapper extends BaseMapper<SceneLog> {
}
