package com.iotplatform.framework.common.result;

import com.iotplatform.framework.common.enums.CodeEnum;
import lombok.AllArgsConstructor;
import lombok.Getter;

/**
 * 响应码枚举
 *
 * @author IoT Platform
 * @date 2026-04-29
 */
@Getter
@AllArgsConstructor
public enum ResultCode implements CodeEnum<Integer> {

    // ─────────────────────────────────────────────────────────────
    // 成功 (2xx)
    // ─────────────────────────────────────────────────────────────
    SUCCESS(200, "操作成功"),

    // ─────────────────────────────────────────────────────────────
    // 客户端错误 (4xx)
    // ─────────────────────────────────────────────────────────────
    BAD_REQUEST(400, "请求参数错误"),
    UNAUTHORIZED(401, "未授权访问"),
    FORBIDDEN(403, "禁止访问"),
    NOT_FOUND(404, "资源不存在"),
    METHOD_NOT_ALLOWED(405, "请求方法不支持"),

    // ─────────────────────────────────────────────────────────────
    // 业务错误 (6xx)
    // ─────────────────────────────────────────────────────────────
    BUSINESS_ERROR(600, "业务处理失败"),

    // ─────────────────────────────────────────────────────────────
    // 系统错误 (5xx)
    // ─────────────────────────────────────────────────────────────
    INTERNAL_ERROR(500, "系统内部错误"),
    SERVICE_UNAVAILABLE(503, "服务暂不可用"),

    // ─────────────────────────────────────────────────────────────
    // IoT 平台特定业务错误码 (9xxxxx)
    // ─────────────────────────────────────────────────────────────
    DEVICE_NOT_FOUND(900001, "设备不存在"),
    DEVICE_OFFLINE(900002, "设备不在线"),
    DEVICE_ALREADY_EXISTS(900003, "设备已存在"),
    PRODUCT_NOT_FOUND(900010, "产品不存在"),
    TENANT_NOT_FOUND(900020, "租户不存在"),
    USER_NOT_FOUND(900030, "用户不存在"),
    USER_DISABLED(900031, "用户已被禁用"),
    USER_ALREADY_EXISTS(900032, "用户已存在"),
    TOKEN_EXPIRED(900040, "Token已过期"),
    TOKEN_INVALID(900041, "Token无效"),
    PERMISSION_DENIED(900050, "权限不足"),
    VALIDATION_FAILED(900060, "参数校验失败"),
    DATA_CONFLICT(900070, "数据冲突");

    private final Integer code;
    private final String message;
}