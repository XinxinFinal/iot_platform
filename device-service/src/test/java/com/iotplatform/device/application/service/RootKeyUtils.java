package com.iotplatform.device.application.service;

import cn.hutool.core.codec.Base64;

import java.security.SecureRandom;

/**
 * 文件名: RootKeyUtils.java
 * <p>
 * 功能描述: rootKey工具类
 * <p>
 * 创建时间: 2025/4/1 09:43
 *
 * @author zhongdengjia
 * @version 1.0
 * @since 1.0.0
 */
public class RootKeyUtils {

    /**
     * 生成AES根密钥（32字节/256位）
     *
     * @return Base64编码的AES密钥
     */
    public static String rootKeyGenerator() {
        // 使用SecureRandom生成随机密钥
        SecureRandom secureRandom = new SecureRandom();

        byte[] aesKey = new byte[32];

        // 填充随机字节
        secureRandom.nextBytes(aesKey);

        return Base64.encode(aesKey);
    }

    public static void main(String[] args) {
        String key = rootKeyGenerator();
        System.out.println("Base64字符串: " + key);
        System.out.println("字符串长度: " + key.length());  // 44

        // 解码回字节数组
        byte[] decoded = Base64.decode(key);
        System.out.println("解码后字节数: " + decoded.length);  // 32
    }
}
//sGb9UpGM1hkxRpK7iO1Y6vPyrc80EjyLIQXdvJuDLW0=
//TA+MA8XN+JPF6j/YOJALjwJHMD0aImPu7FvF2QLPVGI=
