package com.iotplatform.auth.interfaces.dto.response;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;

/**
 * 当前启用的 AI 模型配置（内部接口用，含解密后的 api_key）。
 * <p>
 * 仅供服务间调用（rule-engine 构建客户端），不经网关暴露给前端。
 *
 * @author IoT Platform
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ActiveAiModelDTO {

    private Long id;
    private String provider;
    private String protocol;
    private String modelType;
    private Integer dimension;
    private String baseUrl;
    /** 解密后的明文密钥 */
    private String apiKey;
    private String model;
    private String completionsPath;
    private BigDecimal temperature;
}
