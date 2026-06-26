package com.iotplatform.aidiagnosis.interfaces.dto.response;

import com.fasterxml.jackson.databind.annotation.JsonSerialize;
import com.fasterxml.jackson.databind.ser.std.ToStringSerializer;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

/**
 * 智能诊断问答响应
 *
 * @author IoT Platform
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class DiagnosisChatResponse {

    @JsonSerialize(using = ToStringSerializer.class)
    private Long sessionId;

    private String answer;
    private List<CitationVO> citations;
    private String rawModel;
    private String deviceId;
}
