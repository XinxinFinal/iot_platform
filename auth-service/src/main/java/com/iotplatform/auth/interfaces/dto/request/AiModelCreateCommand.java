package com.iotplatform.auth.interfaces.dto.request;

import jakarta.validation.constraints.NotBlank;
import lombok.Data;

import java.math.BigDecimal;

/**
 * 创建 AI 模型配置请求
 *
 * @author IoT Platform
 */
@Data
public class AiModelCreateCommand {

    @NotBlank(message = "配置名称不能为空")
    private String name;

    @NotBlank(message = "提供商不能为空")
    private String provider;

    /** 调用协议: openai / anthropic，留空默认 openai */
    private String protocol;

    /** 模型类型: CHAT / EMBEDDING，留空默认 CHAT */
    private String modelType;

    /** 向量维度，仅 EMBEDDING 类型需要 */
    private Integer dimension;

    @NotBlank(message = "接口地址不能为空")
    private String baseUrl;

    @NotBlank(message = "API密钥不能为空")
    private String apiKey;

    @NotBlank(message = "模型名不能为空")
    private String model;

    private String completionsPath;

    private BigDecimal temperature;

    private String remark;
}
