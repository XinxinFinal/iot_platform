package com.iotplatform.framework.common.exception;

/**
 * 未授权异常
 *
 * @author IoT Platform
 * @date 2026-04-29
 */
public class UnauthorizedException extends BusinessException {

    private static final long serialVersionUID = 1L;

    public UnauthorizedException() {
        super(401, "未授权访问");
    }

    public UnauthorizedException(String message) {
        super(401, message);
    }
}