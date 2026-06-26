package com.iotplatform.aidiagnosis.infrastructure.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.iotplatform.aidiagnosis.domain.entity.DiagnosisSession;
import org.apache.ibatis.annotations.Mapper;

/**
 * 诊断会话 Mapper
 *
 * @author IoT Platform
 */
@Mapper
public interface DiagnosisSessionMapper extends BaseMapper<DiagnosisSession> {
}
