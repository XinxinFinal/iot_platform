package com.iotplatform.aidiagnosis.domain.repository;

import com.iotplatform.aidiagnosis.domain.entity.DiagnosisToolLog;

/**
 * 诊断工具调用日志仓储接口
 *
 * @author IoT Platform
 */
public interface DiagnosisToolLogRepository {

    DiagnosisToolLog save(DiagnosisToolLog toolLog);
}
