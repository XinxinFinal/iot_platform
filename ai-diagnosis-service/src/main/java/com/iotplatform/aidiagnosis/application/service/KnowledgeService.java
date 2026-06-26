package com.iotplatform.aidiagnosis.application.service;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.iotplatform.aidiagnosis.application.ai.AiModelConfigProvider;
import com.iotplatform.aidiagnosis.application.ai.EmbeddingClient;
import com.iotplatform.aidiagnosis.domain.entity.KnowledgeChunk;
import com.iotplatform.aidiagnosis.domain.entity.KnowledgeDocument;
import com.iotplatform.aidiagnosis.domain.repository.KnowledgeChunkRepository;
import com.iotplatform.aidiagnosis.domain.repository.KnowledgeDocumentRepository;
import com.iotplatform.aidiagnosis.infrastructure.cache.RedisKnowledgeVectorRepository;
import com.iotplatform.aidiagnosis.infrastructure.feign.dto.ActiveAiModelDTO;
import com.iotplatform.aidiagnosis.interfaces.dto.request.KnowledgeIngestCommand;
import com.iotplatform.aidiagnosis.interfaces.dto.response.KnowledgeDocumentVO;
import com.iotplatform.framework.common.exception.BusinessException;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.CollectionUtils;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.util.HexFormat;
import java.util.List;

/**
 * 知识库入库服务
 *
 * @author IoT Platform
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class KnowledgeService {

    private final KnowledgeDocumentRepository documentRepository;
    private final KnowledgeChunkRepository chunkRepository;
    private final TextChunker textChunker;
    private final AiModelConfigProvider modelConfigProvider;
    private final EmbeddingClient embeddingClient;
    private final RedisKnowledgeVectorRepository redisVectorRepository;
    private final ObjectMapper objectMapper;

    @Transactional(rollbackFor = Exception.class)
    public KnowledgeDocumentVO ingest(KnowledgeIngestCommand command) {
        List<TextChunker.ChunkText> chunks = textChunker.split(command.getContent());
        if (CollectionUtils.isEmpty(chunks)) {
            throw new BusinessException("知识内容为空，无法入库");
        }

        ActiveAiModelDTO embeddingModel = modelConfigProvider.requireActiveModel(AiModelConfigProvider.MODEL_TYPE_EMBEDDING);

        KnowledgeDocument document = new KnowledgeDocument();
        document.setName(command.getName());
        document.setDocType(command.getDocType() == null ? "SOP" : command.getDocType());
        document.setSource(command.getSource());
        document.setContentHash(sha256(command.getContent()));
        document.setChunkCount(chunks.size());
        document.setStatus("READY");
        document.setRemark(command.getRemark());
        document.setTenantId(command.getTenantId() == null ? 1L : command.getTenantId());
        documentRepository.save(document);

        for (TextChunker.ChunkText chunkText : chunks) {
            List<Double> vector = embeddingClient.embed(embeddingModel, chunkText.getContent());
            KnowledgeChunk chunk = new KnowledgeChunk();
            chunk.setDocumentId(document.getId());
            chunk.setChunkNo(chunkText.getChunkNo());
            chunk.setTitle(chunkText.getTitle());
            chunk.setContent(chunkText.getContent());
            chunk.setDimension(vector.size());
            chunk.setTenantId(document.getTenantId());
            try {
                chunk.setEmbedding(objectMapper.writeValueAsString(vector));
            } catch (Exception e) {
                throw new BusinessException("序列化向量失败: " + e.getMessage());
            }
            chunkRepository.save(chunk);
            redisVectorRepository.upsert(chunk, vector);
        }

        log.info("AI 诊断知识入库完成，documentId={}, chunks={}", document.getId(), chunks.size());
        return toVO(document);
    }

    public List<KnowledgeDocumentVO> listLatest(Long tenantId, int limit) {
        return documentRepository.findLatest(tenantId == null ? 1L : tenantId, limit).stream()
                .map(this::toVO)
                .toList();
    }

    private KnowledgeDocumentVO toVO(KnowledgeDocument document) {
        return KnowledgeDocumentVO.builder()
                .id(document.getId())
                .name(document.getName())
                .docType(document.getDocType())
                .source(document.getSource())
                .chunkCount(document.getChunkCount())
                .status(document.getStatus())
                .remark(document.getRemark())
                .createdTime(document.getCreatedTime())
                .updatedTime(document.getUpdatedTime())
                .build();
    }

    private String sha256(String text) {
        try {
            MessageDigest digest = MessageDigest.getInstance("SHA-256");
            return HexFormat.of().formatHex(digest.digest(text.getBytes(StandardCharsets.UTF_8)));
        } catch (Exception e) {
            throw new BusinessException("计算文档 Hash 失败: " + e.getMessage());
        }
    }
}
