package com.iotplatform.framework.security.context;

import lombok.Data;

/**
 * 用户上下文信息
 *
 * @author IoT Platform
 * @date 2026-05-16
 */
@Data
public class UserContext {

    /** 用户ID */
    private String userId;

    /** 租户ID */
    private Long tenantId;

    /** 用户名 */
    private String username;
}