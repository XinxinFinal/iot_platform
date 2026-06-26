package com.iotplatform.aidiagnosis.interfaces.controller;

import com.iotplatform.aidiagnosis.application.service.DiagnosisService;
import com.iotplatform.aidiagnosis.interfaces.dto.request.DiagnosisChatCommand;
import com.iotplatform.aidiagnosis.interfaces.dto.response.DiagnosisChatResponse;
import com.iotplatform.aidiagnosis.interfaces.dto.response.DiagnosisMessageVO;
import com.iotplatform.aidiagnosis.interfaces.dto.response.DiagnosisSessionVO;
import com.iotplatform.framework.common.result.Result;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

/**
 * AI 售后智能诊断接口
 *
 * @author IoT Platform
 */
@RestController
@RequestMapping("/api/v1/ai-diagnosis")
@RequiredArgsConstructor
public class DiagnosisController {

    private final DiagnosisService diagnosisService;

    @PostMapping("/chat")
    public Result<DiagnosisChatResponse> chat(@Valid @RequestBody DiagnosisChatCommand command) {
        return Result.success(diagnosisService.chat(command));
    }

    @GetMapping("/sessions")
    public Result<List<DiagnosisSessionVO>> listSessions(@RequestParam(value = "tenantId", required = false) Long tenantId,
                                                         @RequestParam(value = "limit", defaultValue = "20") Integer limit) {
        return Result.success(diagnosisService.listSessions(tenantId, limit));
    }

    @GetMapping("/sessions/{sessionId}/messages")
    public Result<List<DiagnosisMessageVO>> listMessages(@PathVariable("sessionId") Long sessionId,
                                                         @RequestParam(value = "limit", defaultValue = "50") Integer limit) {
        return Result.success(diagnosisService.listMessages(sessionId, limit));
    }
}
