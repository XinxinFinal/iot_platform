package com.iotplatform.auth.interfaces.dto.request;

import lombok.Data;

import java.math.BigDecimal;

/**
 * 更新 AI 模型配置请求。
 * <p>
 * apiKey 留空表示不变更原密钥。
 *
 * @author IoT Platform
 */
@Data
public class AiModelUpdateCommand {

    private String name;

    private String provider;

    /** 调用协议: openai / anthropic */
    private String protocol;

    /** 模型类型: CHAT / EMBEDDING */
    private String modelType;

    /** 向量维度，仅 EMBEDDING 类型需要 */
    private Integer dimension;

    private String baseUrl;

    /** 留空表示不修改原密钥 */
    private String apiKey;

    private String model;

    private String completionsPath;

    private BigDecimal temperature;

    private String remark;
}
