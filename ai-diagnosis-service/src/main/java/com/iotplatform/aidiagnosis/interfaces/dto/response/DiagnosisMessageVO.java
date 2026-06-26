package com.iotplatform.aidiagnosis.interfaces.dto.response;

import com.fasterxml.jackson.databind.annotation.JsonSerialize;
import com.fasterxml.jackson.databind.ser.std.ToStringSerializer;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;
import java.util.List;

/**
 * 诊断消息响应
 *
 * @author IoT Platform
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class DiagnosisMessageVO {

    @JsonSerialize(using = ToStringSerializer.class)
    private Long id;

    private String role;
    private String content;
    private List<CitationVO> citations;
    private String toolSummary;
    private LocalDateTime createdTime;
}
