package com.iotplatform.framework.common.util;

import org.springframework.util.DigestUtils;

import java.nio.charset.StandardCharsets;

/**
 * 密码加密工具类
 *
 * @author IoT Platform
 * @date 2026-05-28
 */
public class PasswordEncoder {

    private static final String SALT = "{iot-platform}";

    /**
     * 加密密码
     * 规则: MD5(plaintext + salt)
     *
     * @param plaintext 明文密码
     * @return 加密后的密码
     */
    public static String encode(String plaintext) {
        if (plaintext == null || plaintext.isEmpty()) {
            throw new IllegalArgumentException("密码不能为空");
        }
        return DigestUtils.md5DigestAsHex(
                (plaintext + SALT).getBytes(StandardCharsets.UTF_8)
        );
    }

    /**
     * 验证密码
     *
     * @param plaintext 明文密码
     * @param encrypted 加密后的密码
     * @return true=密码正确, false=密码错误
     */
    public static boolean matches(String plaintext, String encrypted) {
        if (plaintext == null || encrypted == null) {
            return false;
        }
        return encode(plaintext).equals(encrypted);
    }

    /**
     * 生成测试密码的加密结果
     *
     * @param args 命令行参数
     */
    public static void main(String[] args) {
        if (args.length < 1) {
            System.out.println("用法: java PasswordEncoder <密码>");
            System.out.println("示例: java PasswordEncoder admin123");
            System.out.println();
            System.out.println("常用密码加密结果:");
            System.out.println("  admin123  -> " + encode("admin123"));
            System.out.println("  123456   -> " + encode("123456"));
            System.out.println("  password -> " + encode("password"));
            return;
        }

        String password = args[0];
        String encrypted = encode(password);
        System.out.println("明文: " + password);
        System.out.println("加密: " + encrypted);
        System.out.println("验证: " + matches(password, encrypted));
    }
}