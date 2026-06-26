package com.iotplatform.auth.interfaces.dto.response;

import com.fasterxml.jackson.databind.annotation.JsonSerialize;
import com.fasterxml.jackson.databind.ser.std.ToStringSerializer;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * AI 模型配置响应（api_key 掩码）
 *
 * @author IoT Platform
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class AiModelVO {

    /** 雪花 ID 序列化为字符串，避免前端 JS 精度丢失 */
    @JsonSerialize(using = ToStringSerializer.class)
    private Long id;
    private String name;
    private String provider;
    private String protocol;
    private String modelType;
    private Integer dimension;
    private String baseUrl;
    /** 掩码后的 api_key，如 sk-****1234 */
    private String apiKeyMasked;
    private String model;
    private String completionsPath;
    private BigDecimal temperature;
    private Boolean enabled;
    private String remark;
    private LocalDateTime createdTime;
    private LocalDateTime updatedTime;
}
