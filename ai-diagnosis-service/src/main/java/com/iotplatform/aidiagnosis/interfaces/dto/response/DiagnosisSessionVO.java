package com.iotplatform.aidiagnosis.interfaces.dto.response;

import com.fasterxml.jackson.databind.annotation.JsonSerialize;
import com.fasterxml.jackson.databind.ser.std.ToStringSerializer;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

/**
 * 诊断会话响应
 *
 * @author IoT Platform
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class DiagnosisSessionVO {

    @JsonSerialize(using = ToStringSerializer.class)
    private Long id;
    private String title;
    private String deviceKey;
    private String deviceId;
    private LocalDateTime createdTime;
    private LocalDateTime updatedTime;
}
