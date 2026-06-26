package com.iotplatform.framework.security.filter;

import com.iotplatform.framework.security.context.UserContext;
import com.iotplatform.framework.security.context.UserContextHolder;
import jakarta.servlet.*;
import jakarta.servlet.http.HttpServletRequest;
import java.io.IOException;
import org.springframework.core.Ordered;
import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;

/**
 * 用户上下文过滤器
 *
 * <p>从请求头中提取用户信息并设置到ThreadLocal</p>
 *
 * <p>请求头名称：</p>
 * <ul>
 *   <li>X-User-Id - 用户ID</li>
 *   <li>X-Tenant-Id - 租户ID</li>
 *   <li>X-Username - 用户名</li>
 * </ul>
 *
 * <p>这些请求头由API网关在JWT验证成功后写入</p>
 *
 * @author IoT Platform
 * @date 2026-05-16
 */
@Component
@Order(Ordered.HIGHEST_PRECEDENCE)
public class UserContextFilter implements Filter {

    /** 用户ID请求头名称 */
    private static final String HEADER_USER_ID = "X-User-Id";

    /** 租户ID请求头名称 */
    private static final String HEADER_TENANT_ID = "X-Tenant-Id";

    /** 用户名请求头名称 */
    private static final String HEADER_USERNAME = "X-Username";

    @Override
    public void doFilter(ServletRequest request, ServletResponse response, FilterChain chain)
            throws IOException, ServletException {
        try {
            HttpServletRequest httpRequest = (HttpServletRequest) request;
            UserContext context = new UserContext();
            context.setUserId(httpRequest.getHeader(HEADER_USER_ID));
            context.setTenantId(parseTenantId(httpRequest.getHeader(HEADER_TENANT_ID)));
            context.setUsername(httpRequest.getHeader(HEADER_USERNAME));
            UserContextHolder.set(context);
            chain.doFilter(request, response);
        } finally {
            UserContextHolder.clear();
        }
    }

    /**
     * 解析租户ID
     */
    private Long parseTenantId(String value) {
        if (value == null || value.isEmpty()) {
            return null;
        }
        try {
            return Long.parseLong(value);
        } catch (NumberFormatException e) {
            return null;
        }
    }
}