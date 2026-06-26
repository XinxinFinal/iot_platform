package com.iotplatform.aidiagnosis.interfaces.controller;

import com.iotplatform.aidiagnosis.application.service.KnowledgeService;
import com.iotplatform.aidiagnosis.interfaces.dto.request.KnowledgeIngestCommand;
import com.iotplatform.aidiagnosis.interfaces.dto.response.KnowledgeDocumentVO;
import com.iotplatform.framework.common.result.Result;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

/**
 * AI 诊断知识库接口
 *
 * @author IoT Platform
 */
@RestController
@RequestMapping("/api/v1/ai-diagnosis/knowledge")
@RequiredArgsConstructor
public class KnowledgeController {

    private final KnowledgeService knowledgeService;

    @PostMapping("/ingest")
    public Result<KnowledgeDocumentVO> ingest(@Valid @RequestBody KnowledgeIngestCommand command) {
        return Result.success(knowledgeService.ingest(command));
    }

    @GetMapping("/documents")
    public Result<List<KnowledgeDocumentVO>> listDocuments(@RequestParam(value = "tenantId", required = false) Long tenantId,
                                                           @RequestParam(value = "limit", defaultValue = "20") Integer limit) {
        return Result.success(knowledgeService.listLatest(tenantId, limit));
    }
}
