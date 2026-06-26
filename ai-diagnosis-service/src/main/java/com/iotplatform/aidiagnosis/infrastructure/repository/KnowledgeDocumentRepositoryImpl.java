package com.iotplatform.aidiagnosis.infrastructure.repository;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.iotplatform.aidiagnosis.domain.entity.KnowledgeDocument;
import com.iotplatform.aidiagnosis.domain.repository.KnowledgeDocumentRepository;
import com.iotplatform.aidiagnosis.infrastructure.mapper.KnowledgeDocumentMapper;
import com.iotplatform.framework.common.util.IdGenerator;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Repository;

import java.util.List;

/**
 * 知识文档仓储实现
 *
 * @author IoT Platform
 */
@Repository
@RequiredArgsConstructor
public class KnowledgeDocumentRepositoryImpl implements KnowledgeDocumentRepository {

    private final KnowledgeDocumentMapper mapper;

    @Override
    public KnowledgeDocument save(KnowledgeDocument document) {
        if (document.getId() == null) {
            document.setId(IdGenerator.nextId());
        }
        mapper.insert(document);
        return document;
    }

    @Override
    public KnowledgeDocument update(KnowledgeDocument document) {
        mapper.updateById(document);
        return document;
    }

    @Override
    public KnowledgeDocument findById(Long id) {
        return mapper.selectById(id);
    }

    @Override
    public List<KnowledgeDocument> findLatest(Long tenantId, int limit) {
        return mapper.selectList(new LambdaQueryWrapper<KnowledgeDocument>()
                .eq(KnowledgeDocument::getTenantId, tenantId)
                .orderByDesc(KnowledgeDocument::getCreatedTime)
                .last("LIMIT " + Math.max(1, limit)));
    }
}
