package com.iotplatform.device.application.service;

import cn.hutool.core.codec.Base64;

import javax.crypto.SecretKey;
import javax.crypto.spec.SecretKeySpec;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;

public class DeviceKeyGenerator {
    public static SecretKey generateDeviceKey(String rootKey, String deviceId) throws NoSuchAlgorithmException {
        // 使用HKDF从根密钥派生出设备密钥
        byte[] derivedKey = hkdf(rootKey.getBytes(), deviceId.getBytes(), 32); // 使用设备序列号作为盐值
        return new SecretKeySpec(derivedKey, "AES");
    }

    private static byte[] hkdf(byte[] rootKey, byte[] salt, int keyLength) throws NoSuchAlgorithmException {
        MessageDigest digest = MessageDigest.getInstance("SHA-256");
        digest.update(salt);
        digest.update(rootKey);
        byte[] hash = digest.digest();
        byte[] derivedKey = new byte[keyLength];
        System.arraycopy(hash, 0, derivedKey, 0, keyLength);
        return derivedKey;
    }

    public static void main(String[] args) throws NoSuchAlgorithmException {
        // xU8JDjyiKPrCHTksdF1cWA==
        String rootKey="TA+MA8XN+JPF6j/YOJALjwJHMD0aImPu7FvF2QLPVGI=";
//        String sn="439BC865:0AAD937A";
        String sn="813135675619909";
        SecretKey deviceKey = generateDeviceKey(rootKey, sn);
        System.out.println(Base64.encode(deviceKey.getEncoded()));}
}
