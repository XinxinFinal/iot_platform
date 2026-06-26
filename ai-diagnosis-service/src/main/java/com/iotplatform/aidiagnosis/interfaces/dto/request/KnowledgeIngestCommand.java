package com.iotplatform.aidiagnosis.interfaces.dto.request;

import jakarta.validation.constraints.NotBlank;
import lombok.Data;

/**
 * 知识入库请求
 *
 * @author IoT Platform
 */
@Data
public class KnowledgeIngestCommand {

    @NotBlank(message = "文档名称不能为空")
    private String name;

    private String docType;

    private String source;

    @NotBlank(message = "知识内容不能为空")
    private String content;

    private String remark;

    private Long tenantId;
}
