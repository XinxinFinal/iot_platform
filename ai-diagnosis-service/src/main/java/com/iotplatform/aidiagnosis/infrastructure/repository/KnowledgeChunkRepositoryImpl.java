package com.iotplatform.aidiagnosis.infrastructure.repository;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.iotplatform.aidiagnosis.domain.entity.KnowledgeChunk;
import com.iotplatform.aidiagnosis.domain.repository.KnowledgeChunkRepository;
import com.iotplatform.aidiagnosis.infrastructure.mapper.KnowledgeChunkMapper;
import com.iotplatform.framework.common.util.IdGenerator;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Repository;

import java.util.List;

/**
 * 知识切片仓储实现
 *
 * @author IoT Platform
 */
@Repository
@RequiredArgsConstructor
public class KnowledgeChunkRepositoryImpl implements KnowledgeChunkRepository {

    private final KnowledgeChunkMapper mapper;

    @Override
    public KnowledgeChunk save(KnowledgeChunk chunk) {
        if (chunk.getId() == null) {
            chunk.setId(IdGenerator.nextId());
        }
        mapper.insert(chunk);
        return chunk;
    }

    @Override
    public List<KnowledgeChunk> findByDocumentId(Long documentId) {
        return mapper.selectList(new LambdaQueryWrapper<KnowledgeChunk>()
                .eq(KnowledgeChunk::getDocumentId, documentId)
                .orderByAsc(KnowledgeChunk::getChunkNo));
    }

    @Override
    public List<KnowledgeChunk> findByTenantId(Long tenantId, int limit) {
        return mapper.selectList(new LambdaQueryWrapper<KnowledgeChunk>()
                .eq(KnowledgeChunk::getTenantId, tenantId)
                .orderByDesc(KnowledgeChunk::getCreatedTime)
                .last("LIMIT " + Math.max(1, limit)));
    }
}
