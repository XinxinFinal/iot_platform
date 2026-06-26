package com.iotplatform.aidiagnosis.infrastructure.repository;

import com.iotplatform.aidiagnosis.domain.entity.DiagnosisToolLog;
import com.iotplatform.aidiagnosis.domain.repository.DiagnosisToolLogRepository;
import com.iotplatform.aidiagnosis.infrastructure.mapper.DiagnosisToolLogMapper;
import com.iotplatform.framework.common.util.IdGenerator;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Repository;

/**
 * 诊断工具调用日志仓储实现
 *
 * @author IoT Platform
 */
@Repository
@RequiredArgsConstructor
public class DiagnosisToolLogRepositoryImpl implements DiagnosisToolLogRepository {

    private final DiagnosisToolLogMapper mapper;

    @Override
    public DiagnosisToolLog save(DiagnosisToolLog toolLog) {
        if (toolLog.getId() == null) {
            toolLog.setId(IdGenerator.nextId());
        }
        mapper.insert(toolLog);
        return toolLog;
    }
}
