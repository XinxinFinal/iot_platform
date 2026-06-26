package com.iotplatform.aidiagnosis.application.service;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * 检索命中的知识切片
 *
 * @author IoT Platform
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class RetrievedKnowledgeChunk {

    private Long chunkId;
    private Long documentId;
    private String title;
    private String content;
    private double score;
}
