package com.iotplatform.foundation.interfaces.dto.request;

import lombok.Data;
import java.time.LocalDateTime;

@Data
public class UpdateTenantCommand {

    private String tenantName;

    private String contactName;

    private String contactPhone;

    private String contactEmail;

    private LocalDateTime expireTime;

    private String packageLevel;

    private Integer maxUsers;

    private String description;
}