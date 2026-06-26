package com.iotplatform.foundation.interfaces.dto.request;

import jakarta.validation.constraints.NotBlank;
import lombok.Data;

@Data
public class ResetPasswordCommand {

    @NotBlank(message = "New password is required")
    private String newPassword;
}