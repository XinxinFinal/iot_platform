package com.iotplatform.framework.common.exception;

/**
 * 资源不存在异常
 *
 * @author IoT Platform
 * @date 2026-04-29
 */
public class ResourceNotFoundException extends BusinessException {

    private static final long serialVersionUID = 1L;

    public ResourceNotFoundException(String resourceType, String resourceId) {
        super(404, resourceType + "不存在: " + resourceId);
    }

    public ResourceNotFoundException(String message) {
        super(404, message);
    }
}