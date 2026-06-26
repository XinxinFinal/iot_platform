package com.iotplatform.foundation.interfaces.dto.request;

import jakarta.validation.constraints.NotBlank;
import lombok.Data;

@Data
public class CreateSysUserCommand {

    private Long tenantId;

    @NotBlank(message = "Username is required")
    private String username;

    @NotBlank(message = "Password is required")
    private String password;

    private String nickname;

    private String phone;

    private String email;

    private String avatar;
}