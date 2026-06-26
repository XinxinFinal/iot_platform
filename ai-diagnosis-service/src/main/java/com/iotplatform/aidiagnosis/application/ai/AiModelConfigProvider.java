package com.iotplatform.aidiagnosis.application.ai;

import com.iotplatform.aidiagnosis.infrastructure.feign.AuthAiConfigClient;
import com.iotplatform.aidiagnosis.infrastructure.feign.dto.ActiveAiModelDTO;
import com.iotplatform.framework.common.exception.BusinessException;
import com.iotplatform.framework.common.result.Result;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

/**
 * AI 模型运行时配置提供者。
 *
 * @author IoT Platform
 */
@Component
@RequiredArgsConstructor
public class AiModelConfigProvider {

    public static final String MODEL_TYPE_CHAT = "CHAT";
    public static final String MODEL_TYPE_EMBEDDING = "EMBEDDING";

    private final AuthAiConfigClient authAiConfigClient;

    public ActiveAiModelDTO getActiveModel(String modelType) {
        Result<ActiveAiModelDTO> result = authAiConfigClient.getActiveModel(modelType);
        if (result == null) {
            throw new BusinessException("查询 AI 模型配置失败");
        }
        if (result.getCode() != 200) {
            throw new BusinessException(result.getMessage());
        }
        return result.getData();
    }

    public ActiveAiModelDTO requireActiveModel(String modelType) {
        ActiveAiModelDTO model = getActiveModel(modelType);
        if (model == null) {
            throw new BusinessException("未配置可用的 " + modelType + " 模型，请先在「系统管理-模型配置」中启用");
        }
        return model;
    }
}
