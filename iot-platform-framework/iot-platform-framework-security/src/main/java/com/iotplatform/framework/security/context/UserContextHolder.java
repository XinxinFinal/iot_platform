package com.iotplatform.framework.security.context;

/**
 * 用户上下文持有工具类
 *
 * <p>提供静态方法获取当前登录用户信息，从ThreadLocal中获取</p>
 *
 * <p>使用示例：</p>
 * <pre>
 * String userId = UserContextHolder.getUserId();
 * Long tenantId = UserContextHolder.getTenantId();
 * String username = UserContextHolder.getUsername();
 * </pre>
 *
 * @author IoT Platform
 * @date 2026-05-16
 */
public class UserContextHolder {

    private static final ThreadLocal<UserContext> CONTEXT = new ThreadLocal<>();

    /**
     * 设置用户上下文
     */
    public static void set(UserContext context) {
        CONTEXT.set(context);
    }

    /**
     * 获取用户上下文
     */
    public static UserContext get() {
        return CONTEXT.get();
    }

    /**
     * 清除用户上下文
     * <p>必须在Filter的finally块中调用，防止内存泄漏</p>
     */
    public static void clear() {
        CONTEXT.remove();
    }

    /**
     * 获取当前用户ID
     */
    public static String getUserId() {
        UserContext ctx = get();
        return ctx != null ? ctx.getUserId() : null;
    }

    /**
     * 获取当前租户ID
     */
    public static Long getTenantId() {
        UserContext ctx = get();
        return ctx != null ? ctx.getTenantId() : null;
    }

    /**
     * 获取当前用户名
     */
    public static String getUsername() {
        UserContext ctx = get();
        return ctx != null ? ctx.getUsername() : null;
    }
}