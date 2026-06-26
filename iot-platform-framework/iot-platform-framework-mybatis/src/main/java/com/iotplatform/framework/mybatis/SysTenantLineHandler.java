package com.iotplatform.framework.mybatis;

import com.baomidou.mybatisplus.extension.plugins.handler.TenantLineHandler;
import net.sf.jsqlparser.expression.Expression;
import net.sf.jsqlparser.expression.LongValue;

/**
 * 系统租户字段处理
 * 用于多租户数据隔离
 *
 * @author IoT Platform
 * @date 2026-04-29
 */
public class SysTenantLineHandler implements TenantLineHandler {

    /**
     * 获取租户ID
     * 从ThreadLocal或请求上下文中获取当前租户ID
     */
    @Override
    public Expression getTenantId() {
        // TODO: 从安全上下文或ThreadLocal中获取当前租户ID
        // 示例：从请求头、Token或用户上下文获取
        // String tenantId = SecurityContextHolder.getTenantId();
        // return new LongValue(tenantId);
        return new LongValue(1L); // 默认租户ID，后续需替换为真实获取逻辑
    }

    /**
     * 获取租户字段名
     */
    @Override
    public String getTenantIdColumn() {
        return "tenant_id";
    }

    /**
     * 判断是否为忽略租户的表
     * 系统表不需要租户隔离
     */
    @Override
    public boolean ignoreTable(String tableName) {
        // 系统表忽略租户隔离
        return "sys_user".equalsIgnoreCase(tableName)
                || "sys_role".equalsIgnoreCase(tableName)
                || "sys_permission".equalsIgnoreCase(tableName)
                || "sys_menu".equalsIgnoreCase(tableName)
                || "sys_login_log".equalsIgnoreCase(tableName);
    }
}