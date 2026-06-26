package com.iotplatform.auth.interfaces.controller;

import com.iotplatform.auth.application.service.AiModelConfigService;
import com.iotplatform.auth.interfaces.dto.response.ActiveAiModelDTO;
import com.iotplatform.framework.common.result.Result;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

/**
 * AI 模型配置内部接口（仅服务间调用，不经网关暴露）。
 * <p>
 * 返回当前启用配置（含解密后的 api_key），供 rule-engine 构建客户端。
 *
 * @author IoT Platform
 */
@Slf4j
@RestController
@RequestMapping("/internal/ai")
@RequiredArgsConstructor
public class AiModelInternalController {

    private final AiModelConfigService service;

    /** 当前启用的模型配置（无则 data=null），默认返回 CHAT 模型以兼容历史调用 */
    @GetMapping("/active-model")
    public Result<ActiveAiModelDTO> getActiveModel(@RequestParam(value = "modelType", required = false) String modelType) {
        return Result.success(service.getActiveModel(modelType));
    }
}
