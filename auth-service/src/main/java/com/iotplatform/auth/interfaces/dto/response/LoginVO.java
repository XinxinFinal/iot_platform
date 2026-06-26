package com.iotplatform.auth.interfaces.dto.response;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

/**
 * 登录响应
 *
 * @author IoT Platform
 * @date 2026-04-29
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class LoginVO {

    /** 访问令牌 */
    private String accessToken;

    /** 刷新令牌 */
    private String refreshToken;

    /** 令牌类型 */
    private String tokenType = "Bearer";

    /** 过期时间 (秒) */
    private long expiresIn;

    /** 用户信息 */
    private UserVO user;
}
