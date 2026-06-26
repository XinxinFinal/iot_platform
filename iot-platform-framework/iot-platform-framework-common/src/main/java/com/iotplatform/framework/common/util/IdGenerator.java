package com.iotplatform.framework.common.util;

import cn.hutool.core.lang.Snowflake;
import cn.hutool.core.util.IdUtil;

/**
 * ID 生成器
 *
 * @author IoT Platform
 * @date 2026-04-29
 */
public class IdGenerator {

    private static final Snowflake SNOWFLAKE = IdUtil.getSnowflake(1, 1);

    private IdGenerator() {
    }

    /**
     * 生成雪花ID (Long)
     */
    public static Long nextId() {
        return SNOWFLAKE.nextId();
    }

    /**
     * 生成雪花ID (String)
     */
    public static String nextIdStr() {
        return String.valueOf(SNOWFLAKE.nextId());
    }

    /**
     * 生成带前缀的ID
     */
    public static String nextIdWithPrefix(String prefix) {
        return prefix + "_" + SNOWFLAKE.nextId();
    }

    /**
     * 生成UUID (无中划线)
     */
    public static String uuid() {
        return IdUtil.fastSimpleUUID();
    }

    /**
     * 生成带前缀的UUID
     */
    public static String uuidWithPrefix(String prefix) {
        return prefix + "_" + IdUtil.fastSimpleUUID();
    }
}