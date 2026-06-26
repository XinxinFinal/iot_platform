package com.iotplatform.gateway.filter;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.security.Keys;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.cloud.gateway.filter.GatewayFilterChain;
import org.springframework.cloud.gateway.filter.GlobalFilter;
import org.springframework.core.Ordered;
import org.springframework.http.HttpHeaders;
import org.springframework.http.server.reactive.ServerHttpRequest;
import org.springframework.stereotype.Component;
import org.springframework.web.server.ServerWebExchange;
import reactor.core.publisher.Mono;

import javax.crypto.SecretKey;
import java.nio.charset.StandardCharsets;

/**
 * JWT认证过滤器 - 网关层面验证Token并传递用户信息
 *
 * <p>功能：
 * <ul>
 *   <li>验证Authorization头中的JWT Token</li>
 *   <li>解析Token获取用户信息(userId, username, tenantId)</li>
 *   <li>将用户信息通过请求头传递给下游服务</li>
 * </ul>
 *
 * <p>下游服务获取用户信息的请求头：
 * <ul>
 *   <li>X-User-Id - 用户ID</li>
 *   <li>X-Tenant-Id - 租户ID</li>
 *   <li>X-Username - 用户名</li>
 * </ul>
 *
 * @author IoT Platform
 * @date 2026-05-16
 */
@Slf4j
@Component
public class JwtAuthenticationFilter implements GlobalFilter, Ordered {

    /** Authorization请求头名称 */
    private static final String AUTHORIZATION_HEADER = "Authorization";

    /** Bearer Token前缀 */
    private static final String BEARER_PREFIX = "Bearer ";

    /** 用户信息请求头 */
    private static final String HEADER_USER_ID = "X-User-Id";
    private static final String HEADER_TENANT_ID = "X-Tenant-Id";
    private static final String HEADER_USERNAME = "X-Username";

    /** 不需要认证的路径 */
    private static final String[] WHITE_LIST = {
            "/api/v1/auth/login",
            "/api/v1/auth/register",
            "/api/v1/auth/refresh",
            // 设备认证（设备端无用户 JWT，由设备签名/License 自行鉴权）
            "/coreapi/"
    };

    @Value("${jwt.secret:iot-platform-jwt-secret-key-must-be-at-least-256-bits-long-for-security}")
    private String jwtSecret;

    @Override
    public Mono<Void> filter(ServerWebExchange exchange, GatewayFilterChain chain) {
        ServerHttpRequest request = exchange.getRequest();
        String path = request.getURI().getPath();

        // 白名单路径不需要认证
        for (String whitePath : WHITE_LIST) {
            if (path.startsWith(whitePath)) {
                return chain.filter(exchange);
            }
        }

        // 获取Authorization头
        String authHeader = request.getHeaders().getFirst(AUTHORIZATION_HEADER);

        // 没有Token或者不是Bearer类型，放行（让下游服务处理认证）
        if (authHeader == null || !authHeader.startsWith(BEARER_PREFIX)) {
            log.debug("请求路径: {}，无有效Authorization头，放行", path);
            return chain.filter(exchange);
        }

        // 提取Token
        String token = authHeader.substring(BEARER_PREFIX.length());

        try {
            // 解析Token
            Claims claims = parseToken(token);

            // 提取用户信息
            String userId = claims.getSubject();
            String username = claims.get("username", String.class);
            // tenantId在JWT中可能是Long或String，需要先获取再转换
            Object tenantIdObj = claims.get("tenantId");
            String tenantId = tenantIdObj != null ? String.valueOf(tenantIdObj) : null;

            // 打印调试信息
            log.debug("JWT认证成功 - userId: {}, username: {}, tenantId: {}", userId, username, tenantId);

            // 将用户信息添加到请求头
            ServerHttpRequest modifiedRequest = request.mutate()
                    .header(HEADER_USER_ID, userId != null ? userId : "")
                    .header(HEADER_TENANT_ID, tenantId != null ? tenantId : "")
                    .header(HEADER_USERNAME, username != null ? username : "")
                    .build();

            return chain.filter(exchange.mutate().request(modifiedRequest).build());

        } catch (Exception e) {
            log.warn("JWT认证失败: {}, 请求路径: {}", e.getMessage(), path);
            // JWT解析失败也放行，让下游服务自行处理认证逻辑
            return chain.filter(exchange);
        }
    }

    /**
     * 解析JWT Token
     */
    private Claims parseToken(String token) {
        byte[] keyBytes = jwtSecret.getBytes(StandardCharsets.UTF_8);
        SecretKey key = Keys.hmacShaKeyFor(keyBytes);

        return Jwts.parser()
                .verifyWith(key)
                .build()
                .parseSignedClaims(token)
                .getPayload();
    }

    @Override
    public int getOrder() {
        // 高优先级，确保在路由之前执行
        return -100;
    }
}