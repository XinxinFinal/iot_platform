package com.iotplatform.aidiagnosis.infrastructure.feign.dto;

import lombok.Data;

import java.math.BigDecimal;

/**
 * 当前启用的 AI 模型配置（来自 auth-service 内部接口，含明文 api_key）
 *
 * @author IoT Platform
 */
@Data
public class ActiveAiModelDTO {

    private Long id;
    private String provider;
    private String protocol;
    private String modelType;
    private Integer dimension;
    private String baseUrl;
    private String apiKey;
    private String model;
    private String completionsPath;
    private BigDecimal temperature;
}
