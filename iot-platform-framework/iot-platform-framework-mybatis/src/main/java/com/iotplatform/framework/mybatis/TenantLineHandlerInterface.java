package com.iotplatform.framework.mybatis;

import net.sf.jsqlparser.expression.Expression;

/**
 * 租户字段处理接口
 * 用于多租户数据隔离
 *
 * @author IoT Platform
 * @date 2026-04-29
 */
public interface TenantLineHandlerInterface {
    /**
     * 获取租户ID
     * 从ThreadLocal或请求上下文中获取当前租户ID
     */
    Expression getTenantId();

    /**
     * 获取租户字段名
     */
    String getTenantIdColumn();

    /**
     * 判断是否为忽略租户的表
     * 系统表不需要租户隔离
     */
    boolean ignoreTable(String tableName);
}