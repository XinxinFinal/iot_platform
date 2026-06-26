package com.iotplatform.auth.interfaces.controller;

import com.iotplatform.auth.application.service.AuthService;
import com.iotplatform.auth.interfaces.dto.request.LoginRequest;
import com.iotplatform.auth.interfaces.dto.response.LoginVO;
import com.iotplatform.auth.interfaces.dto.response.UserVO;
import com.iotplatform.framework.common.constant.CommonConstant;
import com.iotplatform.framework.common.result.Result;
import com.iotplatform.framework.security.jwt.JwtTokenProvider;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.util.StringUtils;
import org.springframework.web.bind.annotation.*;

/**
 * 认证控制器
 *
 * @author IoT Platform
 * @date 2026-04-29
 */
@Slf4j
@RestController
@RequestMapping("/api/v1/auth")
@RequiredArgsConstructor
public class AuthController {

    private final AuthService authService;
    private final JwtTokenProvider jwtTokenProvider;

    /**
     * 用户登录
     */
    @PostMapping("/login")
    public Result<LoginVO> login(@Valid @RequestBody LoginRequest request) {
        LoginVO loginVO = authService.login(request);
        return Result.success(loginVO);
    }

    /**
     * 用户登出
     */
    @PostMapping("/logout")
    public Result<Void> logout(@RequestHeader(value = CommonConstant.JWT_TOKEN_HEADER, required = false) String token) {
        if (StringUtils.hasText(token) && token.startsWith(CommonConstant.JWT_TOKEN_PREFIX)) {
            token = token.substring(CommonConstant.JWT_TOKEN_PREFIX.length());
        }
        authService.logout(token);
        return Result.success();
    }

    /**
     * 获取当前用户信息
     */
    @GetMapping("/current-user")
    public Result<UserVO> getCurrentUser(
            @RequestHeader(value = CommonConstant.JWT_TOKEN_HEADER, required = false) String token) {
        if (StringUtils.hasText(token) && token.startsWith(CommonConstant.JWT_TOKEN_PREFIX)) {
            token = token.substring(CommonConstant.JWT_TOKEN_PREFIX.length());
        }
        UserVO userVO = authService.getCurrentUser(token);
        return Result.success(userVO);
    }

    /**
     * 刷新Token
     */
    @PostMapping("/refresh")
    public Result<LoginVO> refreshToken(@RequestParam("refreshToken") String refreshToken) {
        LoginVO loginVO = authService.refreshToken(refreshToken);
        return Result.success(loginVO);
    }
}
