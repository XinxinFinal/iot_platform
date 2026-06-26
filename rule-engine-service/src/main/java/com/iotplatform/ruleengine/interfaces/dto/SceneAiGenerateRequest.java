package com.iotplatform.ruleengine.interfaces.dto;

import jakarta.validation.constraints.NotBlank;
import lombok.Data;

/**
 * AI 生成场景请求
 *
 * @author IoT Platform
 */
@Data
public class SceneAiGenerateRequest {

    @NotBlank(message = "设备ID不能为空")
    private String deviceId;

    @NotBlank(message = "描述文本不能为空")
    private String text;
}
