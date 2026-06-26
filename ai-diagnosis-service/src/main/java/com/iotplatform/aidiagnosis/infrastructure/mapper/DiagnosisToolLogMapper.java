package com.iotplatform.aidiagnosis.infrastructure.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.iotplatform.aidiagnosis.domain.entity.DiagnosisToolLog;
import org.apache.ibatis.annotations.Mapper;

/**
 * 诊断工具调用日志 Mapper
 *
 * @author IoT Platform
 */
@Mapper
public interface DiagnosisToolLogMapper extends BaseMapper<DiagnosisToolLog> {
}
