package com.iotplatform.aidiagnosis.domain.repository;

import com.iotplatform.aidiagnosis.domain.entity.KnowledgeDocument;

import java.util.List;

/**
 * 知识文档仓储接口
 *
 * @author IoT Platform
 */
public interface KnowledgeDocumentRepository {

    KnowledgeDocument save(KnowledgeDocument document);

    KnowledgeDocument update(KnowledgeDocument document);

    KnowledgeDocument findById(Long id);

    List<KnowledgeDocument> findLatest(Long tenantId, int limit);
}
