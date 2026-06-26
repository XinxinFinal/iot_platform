package com.iotplatform.aidiagnosis.domain.repository;

import com.iotplatform.aidiagnosis.domain.entity.KnowledgeChunk;

import java.util.List;

/**
 * 知识切片仓储接口
 *
 * @author IoT Platform
 */
public interface KnowledgeChunkRepository {

    KnowledgeChunk save(KnowledgeChunk chunk);

    List<KnowledgeChunk> findByDocumentId(Long documentId);

    List<KnowledgeChunk> findByTenantId(Long tenantId, int limit);
}
