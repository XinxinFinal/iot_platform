package com.iotplatform.aidiagnosis.interfaces.dto.response;

import com.fasterxml.jackson.databind.annotation.JsonSerialize;
import com.fasterxml.jackson.databind.ser.std.ToStringSerializer;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * 引用证据响应
 *
 * @author IoT Platform
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class CitationVO {

    @JsonSerialize(using = ToStringSerializer.class)
    private Long chunkId;

    @JsonSerialize(using = ToStringSerializer.class)
    private Long documentId;

    private String title;
    private String content;
    private double score;
}
