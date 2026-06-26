package com.iotplatform.framework.security.jwt;

import com.iotplatform.framework.common.constant.CommonConstant;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;
import org.springframework.util.StringUtils;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;

/**
 * JWT 认证过滤器
 *
 * @author IoT Platform
 * @date 2026-04-29
 */
@Slf4j
@Component
@RequiredArgsConstructor
public class JwtAuthFilter extends OncePerRequestFilter {

    private final JwtTokenProvider jwtTokenProvider;

    @Override
    protected void doFilterInternal(HttpServletRequest request,
                                    HttpServletResponse response,
                                    FilterChain filterChain) throws ServletException, IOException {
        log.info("JwtAuthFilter doFilterInternal called, path={}", request.getServletPath());
        try {
            // 获取 Token
            String token = extractToken(request);

            // 如果请求带了 Authorization 头但没有有效的 Token，返回 401
            if (StringUtils.hasText(request.getHeader(CommonConstant.JWT_TOKEN_HEADER))) {
                if (!StringUtils.hasText(token) || !jwtTokenProvider.validateToken(token)) {
                    log.warn("JWT认证失败: Token无效或已过期");
                    response.setStatus(HttpServletResponse.SC_UNAUTHORIZED);
                    response.setContentType("application/json;charset=UTF-8");
                    response.getWriter().write("{\"code\":401,\"message\":\"未授权访问\",\"data\":null}");
                    return;
                }
            }

            if (StringUtils.hasText(token) && jwtTokenProvider.validateToken(token)) {
                // 获取用户信息
                String userId = jwtTokenProvider.getUserIdFromToken(token);
                String username = jwtTokenProvider.getUsernameFromToken(token);

                // 设置到请求属性中，供后续使用
                request.setAttribute(CommonConstant.USER_ID_HEADER, userId);
                request.setAttribute("username", username);

                log.debug("JWT认证成功: userId={}, username={}", userId, username);
            }
        } catch (Exception e) {
            log.warn("JWT认证失败: {}", e.getMessage());
        }

        filterChain.doFilter(request, response);
    }

    /**
     * 从请求头提取 Token
     */
    private String extractToken(HttpServletRequest request) {
        String bearerToken = request.getHeader(CommonConstant.JWT_TOKEN_HEADER);
        if (StringUtils.hasText(bearerToken) && bearerToken.startsWith(CommonConstant.JWT_TOKEN_PREFIX)) {
            return bearerToken.substring(CommonConstant.JWT_TOKEN_PREFIX.length());
        }
        return null;
    }

    @Override
    protected boolean shouldNotFilter(HttpServletRequest request) {
        String path = request.getServletPath();
        boolean skip = path.startsWith("/api/v1/auth/login")
                || path.startsWith("/api/v1/auth/register")
                // 设备激活接口无需认证（设备自带authKey + token）
                || path.matches("/api/v1/devices/[^/]+/activate");
        log.info("shouldNotFilter check: path={}, skip={}", path, skip);
        return skip;
    }
}