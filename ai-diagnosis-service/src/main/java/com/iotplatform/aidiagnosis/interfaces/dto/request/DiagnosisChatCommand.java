package com.iotplatform.aidiagnosis.interfaces.dto.request;

import jakarta.validation.constraints.NotBlank;
import lombok.Data;

/**
 * 智能诊断问答请求
 *
 * @author IoT Platform
 */
@Data
public class DiagnosisChatCommand {

    private Long sessionId;

    /** 设备 ID / 设备编码；后续可扩展 SN 查询 */
    private String deviceKey;

    @NotBlank(message = "问题不能为空")
    private String question;

    private Long tenantId;
}
