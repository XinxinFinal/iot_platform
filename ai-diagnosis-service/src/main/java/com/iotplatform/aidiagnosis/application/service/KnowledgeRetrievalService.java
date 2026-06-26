package com.iotplatform.aidiagnosis.application.service;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.iotplatform.aidiagnosis.application.ai.AiModelConfigProvider;
import com.iotplatform.aidiagnosis.application.ai.EmbeddingClient;
import com.iotplatform.aidiagnosis.domain.entity.KnowledgeChunk;
import com.iotplatform.aidiagnosis.domain.repository.KnowledgeChunkRepository;
import com.iotplatform.aidiagnosis.infrastructure.cache.RedisKnowledgeVectorRepository;
import com.iotplatform.aidiagnosis.infrastructure.feign.dto.ActiveAiModelDTO;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.util.CollectionUtils;

import java.util.Comparator;
import java.util.List;

/**
 * RAG 知识检索服务
 *
 * @author IoT Platform
 */
@Service
@RequiredArgsConstructor
public class KnowledgeRetrievalService {

    private static final TypeReference<List<Double>> VECTOR_TYPE = new TypeReference<>() { };

    private final AiModelConfigProvider modelConfigProvider;
    private final EmbeddingClient embeddingClient;
    private final RedisKnowledgeVectorRepository redisVectorRepository;
    private final KnowledgeChunkRepository chunkRepository;
    private final ObjectMapper objectMapper;

    @Value("${ai-diagnosis.retrieval.top-k:5}")
    private int topK;

    @Value("${ai-diagnosis.retrieval.min-score:0.18}")
    private double minScore;

    public List<RetrievedKnowledgeChunk> retrieve(String question, Long tenantId) {
        ActiveAiModelDTO embeddingModel = modelConfigProvider.requireActiveModel(AiModelConfigProvider.MODEL_TYPE_EMBEDDING);
        List<Double> queryVector = embeddingClient.embed(embeddingModel, question);

        List<RetrievedKnowledgeChunk> redisResults = redisVectorRepository.search(queryVector, topK).stream()
                .filter(item -> item.getScore() >= minScore)
                .toList();
        if (!redisResults.isEmpty()) {
            return redisResults;
        }

        return chunkRepository.findByTenantId(tenantId == null ? 1L : tenantId, 500).stream()
                .map(chunk -> scoreChunk(chunk, queryVector))
                .filter(item -> item.getScore() >= minScore)
                .sorted(Comparator.comparingDouble(RetrievedKnowledgeChunk::getScore).reversed())
                .limit(Math.max(1, topK))
                .toList();
    }

    private RetrievedKnowledgeChunk scoreChunk(KnowledgeChunk chunk, List<Double> queryVector) {
        List<Double> vector = List.of();
        if (!CollectionUtils.isEmpty(queryVector) && chunk.getEmbedding() != null) {
            try {
                vector = objectMapper.readValue(chunk.getEmbedding(), VECTOR_TYPE);
            } catch (Exception ignored) {
                vector = List.of();
            }
        }
        return RetrievedKnowledgeChunk.builder()
                .chunkId(chunk.getId())
                .documentId(chunk.getDocumentId())
                .title(chunk.getTitle())
                .content(chunk.getContent())
                .score(VectorMath.cosine(queryVector, vector))
                .build();
    }
}
