package com.iotplatform.ruleengine.application.ai;

import com.iotplatform.ruleengine.infrastructure.feign.dto.ActiveAiModelDTO;
import org.springframework.ai.anthropic.AnthropicChatModel;
import org.springframework.ai.anthropic.AnthropicChatOptions;
import org.springframework.ai.anthropic.api.AnthropicApi;
import org.springframework.ai.chat.model.ChatModel;
import org.springframework.ai.openai.OpenAiChatModel;
import org.springframework.ai.openai.OpenAiChatOptions;
import org.springframework.ai.openai.api.OpenAiApi;
import org.springframework.stereotype.Component;
import org.springframework.util.StringUtils;

/**
 * 运行时根据「当前启用的模型配置」动态构建 ChatModel。
 * <p>
 * 按配置的 protocol 分流：openai 走 /v1/chat/completions，anthropic 走 /v1/messages。
 * 不依赖 Spring Boot 自动配置的固定 Bean，换模型 = 换配置，代码零改动。
 *
 * @author IoT Platform
 */
@Component
public class AiModelClientFactory {

    private static final String PROTOCOL_ANTHROPIC = "anthropic";

    /** Anthropic 协议必须携带 max_tokens，结构化输出给足额度避免截断 */
    private static final int DEFAULT_MAX_TOKENS = 4096;

    public ChatModel build(ActiveAiModelDTO cfg) {
        double temperature = cfg.getTemperature() != null ? cfg.getTemperature().doubleValue() : 0.2;

        if (PROTOCOL_ANTHROPIC.equalsIgnoreCase(cfg.getProtocol())) {
            AnthropicApi api = AnthropicApi.builder()
                    .baseUrl(cfg.getBaseUrl())
                    .apiKey(cfg.getApiKey())
                    .completionsPath(StringUtils.hasText(cfg.getCompletionsPath())
                            ? cfg.getCompletionsPath() : "/v1/messages")
                    .build();

            AnthropicChatOptions options = AnthropicChatOptions.builder()
                    .model(cfg.getModel())
                    .temperature(temperature)
                    .maxTokens(DEFAULT_MAX_TOKENS)
                    .build();

            return AnthropicChatModel.builder()
                    .anthropicApi(api)
                    .defaultOptions(options)
                    .build();
        }

        OpenAiApi api = OpenAiApi.builder()
                .baseUrl(cfg.getBaseUrl())
                .apiKey(cfg.getApiKey())
                .completionsPath(StringUtils.hasText(cfg.getCompletionsPath())
                        ? cfg.getCompletionsPath() : "/v1/chat/completions")
                .build();

        OpenAiChatOptions options = OpenAiChatOptions.builder()
                .model(cfg.getModel())
                .temperature(temperature)
                .build();

        return OpenAiChatModel.builder()
                .openAiApi(api)
                .defaultOptions(options)
                .build();
    }
}
