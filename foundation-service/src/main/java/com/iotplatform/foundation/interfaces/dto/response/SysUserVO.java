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
public class SysUserVO {

    private String id;

    private Long tenantId;

    private String username;

    private String nickname;

    private String phone;

    private String email;

    private String avatar;

    private String status;

    private LocalDateTime lastLoginTime;

    private String lastLoginIp;

    private LocalDateTime createdTime;
}