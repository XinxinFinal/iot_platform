package com.iotplatform.foundation.interfaces.dto.request;

import jakarta.validation.constraints.NotBlank;
import lombok.Data;
import java.time.LocalDateTime;

@Data
public class CreateTenantCommand {

    @NotBlank(message = "Tenant code is required")
    private String tenantCode;

    @NotBlank(message = "Tenant name is required")
    private String tenantName;

    private String contactName;

    private String contactPhone;

    private String contactEmail;

    private LocalDateTime expireTime;

    private String packageLevel;

    private Integer maxUsers;

    private String description;
}