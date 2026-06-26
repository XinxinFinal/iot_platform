package com.iotplatform.aidiagnosis.application.ai;

import com.fasterxml.jackson.databind.JsonNode;
import com.iotplatform.aidiagnosis.infrastructure.feign.dto.ActiveAiModelDTO;
import com.iotplatform.framework.common.exception.BusinessException;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import org.springframework.util.StringUtils;
import org.springframework.web.client.RestClient;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

/**
 * OpenAI 兼容 Embedding 客户端。
 *
 * @author IoT Platform
 */
@Component
@RequiredArgsConstructor
public class EmbeddingClient {

    private static final String DEFAULT_EMBEDDINGS_PATH = "/v1/embeddings";

    private final RestClient.Builder restClientBuilder;

    public List<Double> embed(ActiveAiModelDTO model, String input) {
        if (model == null) {
            return List.of();
        }
        if ("anthropic".equalsIgnoreCase(model.getProtocol())) {
            throw new BusinessException("Embedding 模型暂不支持 Anthropic 协议，请配置 OpenAI 兼容向量模型");
        }

        String path = StringUtils.hasText(model.getCompletionsPath())
                ? model.getCompletionsPath() : DEFAULT_EMBEDDINGS_PATH;
        String url = joinUrl(model.getBaseUrl(), path);
        JsonNode body = restClientBuilder.build()
                .post()
                .uri(url)
                .header("Authorization", "Bearer " + model.getApiKey())
                .body(Map.of("model", model.getModel(), "input", input))
                .retrieve()
                .body(JsonNode.class);

        JsonNode embeddingNode = body == null ? null : body.path("data").path(0).path("embedding");
        if (embeddingNode == null || !embeddingNode.isArray()) {
            throw new BusinessException("Embedding 接口返回格式异常");
        }

        List<Double> vector = new ArrayList<>(embeddingNode.size());
        for (JsonNode item : embeddingNode) {
            vector.add(item.asDouble());
        }
        return vector;
    }

    private String joinUrl(String baseUrl, String path) {
        String base = baseUrl.endsWith("/") ? baseUrl.substring(0, baseUrl.length() - 1) : baseUrl;
        String suffix = path.startsWith("/") ? path : "/" + path;
        return base + suffix;
    }
}
