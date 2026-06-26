package com.iotplatform.framework.common.constant;

/**
 * 通用常量
 *
 * @author IoT Platform
 * @date 2026-04-29
 */
public interface CommonConstant {

    /** 成功响应码 */
    int SUCCESS_CODE = 200;

    /** 默认分页页码 */
    int DEFAULT_PAGE_NUMBER = 1;

    /** 默认分页大小 */
    int DEFAULT_PAGE_SIZE = 10;

    /** 最大分页大小 */
    int MAX_PAGE_SIZE = 100;

    /** JWT Token 头名称 */
    String JWT_TOKEN_HEADER = "Authorization";

    /** JWT Token 前缀 */
    String JWT_TOKEN_PREFIX = "Bearer ";

    /** 租户ID请求头 */
    String TENANT_ID_HEADER = "X-Tenant-Id";

    /** 登录用户请求头 */
    String USER_ID_HEADER = "X-User-Id";

    /** 追踪ID日志键 */
    String TRACE_ID_LOG_KEY = "traceId";

    /** 链路追踪ID请求头 */
    String TRACE_ID_HEADER = "X-Trace-Id";
}