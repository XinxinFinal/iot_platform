package com.iotplatform.aidiagnosis.domain.repository;

import com.iotplatform.aidiagnosis.domain.entity.DiagnosisSession;

import java.util.List;

/**
 * 诊断会话仓储接口
 *
 * @author IoT Platform
 */
public interface DiagnosisSessionRepository {

    DiagnosisSession save(DiagnosisSession session);

    DiagnosisSession update(DiagnosisSession session);

    DiagnosisSession findById(Long id);

    List<DiagnosisSession> findLatest(Long tenantId, int limit);
}
