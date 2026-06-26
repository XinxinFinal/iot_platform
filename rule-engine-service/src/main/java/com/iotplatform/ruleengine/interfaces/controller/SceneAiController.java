package com.iotplatform.ruleengine.interfaces.controller;

import com.iotplatform.framework.common.result.Result;
import com.iotplatform.ruleengine.application.ai.SceneAiService;
import com.iotplatform.ruleengine.interfaces.dto.SceneAiGenerateRequest;
import com.iotplatform.ruleengine.interfaces.dto.SceneAiGenerateResponse;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * 场景联动 AI 生成控制器
 *
 * @author IoT Platform
 */
@Slf4j
@RestController
@RequestMapping("/api/v1/scenes")
@RequiredArgsConstructor
public class SceneAiController {

    private final SceneAiService sceneAiService;

    /** 自然语言生成场景规则草稿 */
    @PostMapping("/ai-generate")
    public Result<SceneAiGenerateResponse> generate(@Valid @RequestBody SceneAiGenerateRequest request) {
        return Result.success(sceneAiService.generate(request.getDeviceId(), request.getText()));
    }
}
