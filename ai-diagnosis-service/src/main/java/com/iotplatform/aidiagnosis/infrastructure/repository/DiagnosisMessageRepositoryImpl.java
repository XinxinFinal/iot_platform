package com.iotplatform.aidiagnosis.infrastructure.repository;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.iotplatform.aidiagnosis.domain.entity.DiagnosisMessage;
import com.iotplatform.aidiagnosis.domain.repository.DiagnosisMessageRepository;
import com.iotplatform.aidiagnosis.infrastructure.mapper.DiagnosisMessageMapper;
import com.iotplatform.framework.common.util.IdGenerator;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Repository;

import java.util.List;

/**
 * 诊断消息仓储实现
 *
 * @author IoT Platform
 */
@Repository
@RequiredArgsConstructor
public class DiagnosisMessageRepositoryImpl implements DiagnosisMessageRepository {

    private final DiagnosisMessageMapper mapper;

    @Override
    public DiagnosisMessage save(DiagnosisMessage message) {
        if (message.getId() == null) {
            message.setId(IdGenerator.nextId());
        }
        mapper.insert(message);
        return message;
    }

    @Override
    public List<DiagnosisMessage> findBySessionId(Long sessionId, int limit) {
        return mapper.selectList(new LambdaQueryWrapper<DiagnosisMessage>()
                .eq(DiagnosisMessage::getSessionId, sessionId)
                .orderByAsc(DiagnosisMessage::getCreatedTime)
                .last("LIMIT " + Math.max(1, limit)));
    }
}
