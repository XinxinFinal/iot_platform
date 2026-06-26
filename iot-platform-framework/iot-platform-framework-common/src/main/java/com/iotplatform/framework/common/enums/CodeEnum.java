package com.iotplatform.framework.common.enums;

/**
 * 枚举接口，所有业务枚举需实现此接口
 *
 * @author IoT Platform
 * @date 2026-04-29
 */
public interface CodeEnum<T> {

    /**
     * 获取枚举码
     */
    T getCode();

    /**
     * 获取枚举描述
     */
    String getMessage();
}