package com.iotplatform.aidiagnosis.infrastructure.cache;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.iotplatform.aidiagnosis.application.service.RetrievedKnowledgeChunk;
import com.iotplatform.aidiagnosis.application.service.VectorMath;
import com.iotplatform.aidiagnosis.domain.entity.KnowledgeChunk;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Repository;
import org.springframework.util.CollectionUtils;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;

/**
 * Redis 知识向量缓存仓储。
 * <p>
 * 测试 MVP 用 Redis Hash 存 chunk payload 与向量 JSON；RediSearch 可用后可替换为 KNN 实现。
 *
 * @author IoT Platform
 */
@Slf4j
@Repository
@RequiredArgsConstructor
public class RedisKnowledgeVectorRepository {

    private static final String INDEX_KEY = "iot:ai-diagnosis:chunk-index";
    private static final String CHUNK_KEY_PREFIX = "iot:ai-diagnosis:chunk:";
    private static final TypeReference<List<Double>> VECTOR_TYPE = new TypeReference<>() { };

    private final StringRedisTemplate redisTemplate;
    private final ObjectMapper objectMapper;

    public void upsert(KnowledgeChunk chunk, List<Double> vector) {
        if (chunk == null || CollectionUtils.isEmpty(vector)) {
            return;
        }
        try {
            String key = keyOf(chunk.getId());
            Map<String, String> values = new HashMap<>();
            values.put("chunkId", String.valueOf(chunk.getId()));
            values.put("documentId", String.valueOf(chunk.getDocumentId()));
            values.put("title", chunk.getTitle() == null ? "" : chunk.getTitle());
            values.put("content", chunk.getContent());
            values.put("dimension", String.valueOf(vector.size()));
            values.put("embedding", objectMapper.writeValueAsString(vector));
            redisTemplate.opsForHash().putAll(key, values);
            redisTemplate.opsForSet().add(INDEX_KEY, key);
        } catch (Exception e) {
            log.warn("写入 Redis 知识向量失败，chunkId={}, error={}", chunk.getId(), e.getMessage());
        }
    }

    public List<RetrievedKnowledgeChunk> search(List<Double> queryVector, int topK) {
        if (CollectionUtils.isEmpty(queryVector)) {
            return List.of();
        }
        try {
            Set<String> keys = redisTemplate.opsForSet().members(INDEX_KEY);
            if (CollectionUtils.isEmpty(keys)) {
                return List.of();
            }
            List<RetrievedKnowledgeChunk> results = new ArrayList<>();
            for (String key : keys) {
                Map<Object, Object> values = redisTemplate.opsForHash().entries(key);
                Object vectorValue = values.get("embedding");
                if (vectorValue == null) {
                    continue;
                }
                List<Double> vector = objectMapper.readValue(vectorValue.toString(), VECTOR_TYPE);
                double score = VectorMath.cosine(queryVector, vector);
                results.add(RetrievedKnowledgeChunk.builder()
                        .chunkId(parseLong(values.get("chunkId")))
                        .documentId(parseLong(values.get("documentId")))
                        .title(asString(values.get("title")))
                        .content(asString(values.get("content")))
                        .score(score)
                        .build());
            }
            return results.stream()
                    .sorted(Comparator.comparingDouble(RetrievedKnowledgeChunk::getScore).reversed())
                    .limit(Math.max(1, topK))
                    .toList();
        } catch (Exception e) {
            log.warn("Redis 知识向量检索失败，降级到 MySQL 检索: {}", e.getMessage());
            return List.of();
        }
    }

    private String keyOf(Long chunkId) {
        return CHUNK_KEY_PREFIX + chunkId;
    }

    private Long parseLong(Object value) {
        if (value == null) {
            return null;
        }
        return Long.valueOf(value.toString());
    }

    private String asString(Object value) {
        return value == null ? "" : value.toString();
    }
}
