package com.iotplatform.aidiagnosis.infrastructure.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.iotplatform.aidiagnosis.domain.entity.DiagnosisMessage;
import org.apache.ibatis.annotations.Mapper;

/**
 * 诊断消息 Mapper
 *
 * @author IoT Platform
 */
@Mapper
public interface DiagnosisMessageMapper extends BaseMapper<DiagnosisMessage> {
}
