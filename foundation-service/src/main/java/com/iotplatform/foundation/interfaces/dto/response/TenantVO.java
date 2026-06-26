package com.iotplatform.foundation.interfaces.dto.response;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import java.time.LocalDateTime;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class TenantVO {

    private Long id;

    private String tenantCode;

    private String tenantName;

    private String contactName;

    private String contactPhone;

    private String contactEmail;

    private Integer status;

    private LocalDateTime expireTime;

    private String packageLevel;

    private Integer maxUsers;

    private String description;

    private LocalDateTime createdTime;
}