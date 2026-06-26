package com.iotplatform.auth.interfaces.dto.request;

import lombok.Data;

/**
 * 用户查询对象
 *
 * @author IoT Platform
 * @date 2026-04-29
 */
@Data
public class UserQuery {

    /** 当前页码 */
    private long current = 1;

    /** 每页大小 */
    private long size = 10;

    /** 用户名 (模糊查询) */
    private String username;

    /** 昵称 (模糊查询) */
    private String nickname;

    /** 手机号 */
    private String phone;

    /** 状态 */
    private String status;

    /** 租户ID */
    private Long tenantId;
}
