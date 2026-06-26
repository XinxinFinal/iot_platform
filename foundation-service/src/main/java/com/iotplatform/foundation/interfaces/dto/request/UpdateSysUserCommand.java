package com.iotplatform.foundation.interfaces.dto.request;

import lombok.Data;

@Data
public class UpdateSysUserCommand {

    private String nickname;

    private String phone;

    private String email;

    private String avatar;

    private String status;
}