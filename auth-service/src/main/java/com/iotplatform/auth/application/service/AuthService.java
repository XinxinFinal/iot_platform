package com.iotplatform.auth.application.service;

import com.iotplatform.auth.domain.entity.SysUser;
import com.iotplatform.auth.domain.repository.SysUserRepository;
import com.iotplatform.auth.interfaces.dto.request.LoginRequest;
import com.iotplatform.auth.interfaces.dto.response.LoginVO;
import com.iotplatform.auth.interfaces.dto.response.UserVO;
import com.iotplatform.framework.common.constant.RedisKeyConstant;
import com.iotplatform.framework.common.exception.BusinessException;
import com.iotplatform.framework.common.exception.ResourceNotFoundException;
import com.iotplatform.framework.common.exception.UnauthorizedException;
import com.iotplatform.framework.common.result.ResultCode;
import com.iotplatform.framework.redis.RedisTemplateHelper;
import com.iotplatform.framework.security.jwt.JwtTokenProvider;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.util.DigestUtils;
import org.springframework.util.StringUtils;

import java.nio.charset.StandardCharsets;
import java.util.HashMap;
import java.util.Map;
import java.util.concurrent.TimeUnit;

/**
 * 认证服务
 *
 * @author IoT Platform
 * @date 2026-04-29
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class AuthService {

    private final SysUserRepository sysUserRepository;
    private final JwtTokenProvider jwtTokenProvider;
    private final RedisTemplateHelper redisTemplateHelper;

    @Value("${jwt.expiration:86400000}")
    private long jwtExpiration;

    /**
     * 用户登录
     */
    public LoginVO login(LoginRequest request) {
        // 查询用户
        SysUser user = sysUserRepository.findByUsername(request.getUsername());
        if (user == null) {
            throw new UnauthorizedException("用户名或密码错误");
        }

        // 验证密码
        String encryptedPassword = encryptPassword(request.getPassword());
        if (!encryptedPassword.equals(user.getPassword())) {
            throw new UnauthorizedException("用户名或密码错误");
        }

        // 检查用户状态
        if ("DISABLED".equals(user.getStatus())) {
            throw new BusinessException(ResultCode.USER_DISABLED.getCode(), ResultCode.USER_DISABLED.getMessage());
        }

        // 生成Token
        Map<String, Object> claims = new HashMap<>();
        claims.put("username", user.getUsername());
        claims.put("tenantId", user.getTenantId());

        String accessToken = jwtTokenProvider.generateToken(String.valueOf(user.getId()), user.getUsername(), claims);
        String refreshToken = jwtTokenProvider.generateRefreshToken(String.valueOf(user.getId()));

        // 更新登录信息
        user.setLastLoginTime(java.time.LocalDateTime.now());
        user.setLastLoginIp("127.0.0.1"); // TODO: 从请求上下文获取真实IP
        sysUserRepository.update(user);

        // 缓存用户信息
        redisTemplateHelper.setObject(
                RedisKeyConstant.getUserInfoKey(String.valueOf(user.getId())),
                user,
                jwtExpiration,
                TimeUnit.MILLISECONDS
        );

        // 构建响应
        return LoginVO.builder()
                .accessToken(accessToken)
                .refreshToken(refreshToken)
                .expiresIn(jwtExpiration / 1000)
                .user(convertToUserVO(user))
                .build();
    }

    /**
     * 用户登出
     */
    public void logout(String token) {
        if (StringUtils.hasText(token)) {
            // 解析Token获取用户ID
            try {
                String userId = jwtTokenProvider.getUserIdFromToken(token);
                // 删除缓存的用户信息
                redisTemplateHelper.delete(RedisKeyConstant.getUserInfoKey(userId));
                // 删除Token
                redisTemplateHelper.delete(RedisKeyConstant.getTokenKey(token));
            } catch (Exception e) {
                log.warn("登出处理异常: {}", e.getMessage());
            }
        }
    }

    /**
     * 获取当前用户信息
     */
    public UserVO getCurrentUser(String token) {
        if (!StringUtils.hasText(token)) {
            throw new UnauthorizedException("未提供访问令牌");
        }

        String userId = jwtTokenProvider.getUserIdFromToken(token);

        // 先从缓存获取
        UserVO cachedUser = redisTemplateHelper.getObject(
                RedisKeyConstant.getUserInfoKey(userId),
                UserVO.class
        );
        if (cachedUser != null) {
            return cachedUser;
        }

        // 从数据库获取
        SysUser user = sysUserRepository.findById(Long.parseLong(userId));
        if (user == null) {
            throw new ResourceNotFoundException("用户", userId);
        }

        // 缓存用户信息
        redisTemplateHelper.setObject(
                RedisKeyConstant.getUserInfoKey(userId),
                convertToUserVO(user),
                jwtExpiration,
                TimeUnit.MILLISECONDS
        );

        return convertToUserVO(user);
    }

    /**
     * 刷新Token
     */
    public LoginVO refreshToken(String refreshToken) {
        if (!StringUtils.hasText(refreshToken)) {
            throw new UnauthorizedException("未提供刷新令牌");
        }

        // 验证刷新Token
        if (!jwtTokenProvider.validateToken(refreshToken)) {
            throw new UnauthorizedException("刷新令牌无效或已过期");
        }

        String userId = jwtTokenProvider.getUserIdFromToken(refreshToken);
        SysUser user = sysUserRepository.findById(Long.parseLong(userId));

        if (user == null) {
            throw new ResourceNotFoundException("用户", userId);
        }

        // 生成新Token
        Map<String, Object> claims = new HashMap<>();
        claims.put("username", user.getUsername());
        claims.put("tenantId", user.getTenantId());

        String newAccessToken = jwtTokenProvider.generateToken(String.valueOf(user.getId()), user.getUsername(), claims);
        String newRefreshToken = jwtTokenProvider.generateRefreshToken(String.valueOf(user.getId()));

        return LoginVO.builder()
                .accessToken(newAccessToken)
                .refreshToken(newRefreshToken)
                .expiresIn(jwtExpiration / 1000)
                .user(convertToUserVO(user))
                .build();
    }

    /**
     * 密码加密
     */
    private String encryptPassword(String password) {
        return DigestUtils.md5DigestAsHex(
                (password + "{iot-platform}").getBytes(StandardCharsets.UTF_8)
        );
    }

    /**
     * 转换用户实体为VO
     */
    private UserVO convertToUserVO(SysUser user) {
        return UserVO.builder()
                .id(user.getId())
                .username(user.getUsername())
                .nickname(user.getNickname())
                .phone(user.getPhone())
                .email(user.getEmail())
                .avatar(user.getAvatar())
                .status(user.getStatus())
                .tenantId(user.getTenantId())
                .lastLoginTime(user.getLastLoginTime())
                .lastLoginIp(user.getLastLoginIp())
                .createdTime(user.getCreatedTime())
                .build();
    }
}
