package com.iotplatform.aidiagnosis.infrastructure.repository;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.iotplatform.aidiagnosis.domain.entity.DiagnosisSession;
import com.iotplatform.aidiagnosis.domain.repository.DiagnosisSessionRepository;
import com.iotplatform.aidiagnosis.infrastructure.mapper.DiagnosisSessionMapper;
import com.iotplatform.framework.common.util.IdGenerator;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Repository;

import java.util.List;

/**
 * 诊断会话仓储实现
 *
 * @author IoT Platform
 */
@Repository
@RequiredArgsConstructor
public class DiagnosisSessionRepositoryImpl implements DiagnosisSessionRepository {

    private final DiagnosisSessionMapper mapper;

    @Override
    public DiagnosisSession save(DiagnosisSession session) {
        if (session.getId() == null) {
            session.setId(IdGenerator.nextId());
        }
        mapper.insert(session);
        return session;
    }

    @Override
    public DiagnosisSession update(DiagnosisSession session) {
        mapper.updateById(session);
        return session;
    }

    @Override
    public DiagnosisSession findById(Long id) {
        return mapper.selectById(id);
    }

    @Override
    public List<DiagnosisSession> findLatest(Long tenantId, int limit) {
        return mapper.selectList(new LambdaQueryWrapper<DiagnosisSession>()
                .eq(DiagnosisSession::getTenantId, tenantId)
                .orderByDesc(DiagnosisSession::getUpdatedTime)
                .last("LIMIT " + Math.max(1, limit)));
    }
}
