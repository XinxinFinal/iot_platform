package com.iotplatform.foundation.interfaces.dto.request;

import lombok.Data;

@Data
public class SysUserQuery {

    private String username;

    private String nickname;

    private String status;
}