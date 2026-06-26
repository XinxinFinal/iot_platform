package com.iotplatform.device.application.service;

import cn.hutool.core.codec.Base64;

import javax.crypto.SecretKey;
import javax.crypto.spec.SecretKeySpec;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;

/**
 * 文件名: RootKeyUtils.java
 * <p>
 * 功能描述: deviceKey工具类
 * <p>
 * 创建时间: 2025/4/1 09:43
 *
 * @author zhongdengjia
 * @version 1.0
 * @since 1.0.0
 */
public class DeviceKeyUtils {

    /**
     * 默认哈希算法
     */
    private static final String DEFAULT_HASH_ALGORITHM = "SHA-256";

    /**
     * 默认AES密钥长度
     */
    private static final int DEFAULT_AES_KEY_LENGTH = 32;

    /**
     * HKDF密钥派生函数
     *
     * @param rootKey   根密钥
     * @param salt      盐值
     * @param keyLength 派生密钥长度
     * @return 派生密钥
     */
    private static byte[] hkdf(byte[] rootKey, byte[] salt, int keyLength) {
        MessageDigest digest = null;
        try {
            digest = MessageDigest.getInstance(DEFAULT_HASH_ALGORITHM);
        } catch (NoSuchAlgorithmException e) {
            throw new IllegalArgumentException("不支持的哈希算法: " + DEFAULT_HASH_ALGORITHM);
        }
        digest.update(salt);
        digest.update(rootKey);
        byte[] hash = digest.digest();
        byte[] derivedKey = new byte[keyLength];
        System.arraycopy(hash, 0, derivedKey, 0, Math.min(hash.length, keyLength));
        return derivedKey;
    }



    /**
     * 从根密钥派生出设备密钥
     *
     * @param rootKey 根密钥(Base64编码)
     * @param sn      设备序列号
     * @return 设备密钥(SecretKey对象)
     */
    public static String generateDeviceKey(String rootKey, String sn) {
        byte[] rootKeyBytes = Base64.decode(rootKey);
        byte[] derivedKey = hkdf(rootKeyBytes, sn.getBytes(StandardCharsets.UTF_8), DEFAULT_AES_KEY_LENGTH);
        SecretKeySpec aes = new SecretKeySpec(derivedKey, "AES");
        return Base64.encode(aes.getEncoded());
    }

    /**
     * key转换
     * @param deviceKey
     * @return
     */
    public static SecretKey strToSecretKey(String deviceKey){
        return new SecretKeySpec(java.util.Base64.getDecoder().decode(deviceKey), "AES");
    }

    public static void main(String[] args) {
        String s = generateDeviceKey("TA+MA8XN+JPF6j/YOJALjwJHMD0aImPu7FvF2QLPVGI=", "439BC865:0AAD937A");
        System.out.println(s);
    }

}
