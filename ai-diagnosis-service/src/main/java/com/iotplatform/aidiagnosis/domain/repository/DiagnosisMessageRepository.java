package com.iotplatform.aidiagnosis.domain.repository;

import com.iotplatform.aidiagnosis.domain.entity.DiagnosisMessage;

import java.util.List;

/**
 * 诊断消息仓储接口
 *
 * @author IoT Platform
 */
public interface DiagnosisMessageRepository {

    DiagnosisMessage save(DiagnosisMessage message);

    List<DiagnosisMessage> findBySessionId(Long sessionId, int limit);
}
