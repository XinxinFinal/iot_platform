package com.iotplatform.device.application.service;

import com.iotplatform.framework.redis.RedisTemplateHelper;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.security.SecureRandom;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;

/**
 * 设备密钥生成服务（阿里云 IoT 三要素）
 * 负责生成 SN、ProductKey、DeviceSecret。
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class DeviceKeyService {

    private final RedisTemplateHelper redis;

    private static final SecureRandom RANDOM = new SecureRandom();
    private static final String SN_SEQ_KEY = "sn:seq:";
    private static final DateTimeFormatter SN_DATE = DateTimeFormatter.ofPattern("yyMMdd");
    private static final String BASE36 = "0123456789ABCDEFGHIJKLMNOPQRSTUVWXYZ";
    private static final String ALNUM = "abcdefghijklmnopqrstuvwxyz0123456789";
    private static final String HEX = "0123456789abcdef";

    /**
     * 生成设备序列号：产品码(4) + 日期(yyMMdd) + 流水号(5) + Luhn mod36 校验位(1)
     */
    public String generateSn(String productCode) {
        String pc = normalizeProductCode(productCode);
        String date = LocalDate.now().format(SN_DATE);
        long seq = nextSeq(pc, date);
        String seqStr = String.format("%05d", seq % 100000);
        String body = pc + date + seqStr;
        return body + luhnMod36CheckChar(body);
    }

    /**
     * 生成 ProductKey（产品级标识，12 位随机小写字母数字）
     */
    public String generateProductKey() {
        return randomString(ALNUM, 12);
    }

    /**
     * 生成 DeviceSecret（设备级对称密钥，32 位随机 hex）
     */
    public String generateDeviceSecret() {
        return randomString(HEX, 32);
    }

    /**
     * 生成 ProductSecret（产品级密钥，一型一密注册验签用，32 位随机 hex）
     */
    public String generateProductSecret() {
        return randomString(HEX, 32);
    }

    /**
     * 校验 HMAC-SHA256 签名：HMAC(content, secret) 的 hex 是否等于 signHex（忽略大小写，定时比较）
     */
    public boolean verifyHmacSha256(String secret, String content, String signHex) {
        if (secret == null || signHex == null) {
            return false;
        }
        try {
            javax.crypto.Mac mac = javax.crypto.Mac.getInstance("HmacSHA256");
            mac.init(new javax.crypto.spec.SecretKeySpec(
                    secret.getBytes(java.nio.charset.StandardCharsets.UTF_8), "HmacSHA256"));
            byte[] raw = mac.doFinal(content.getBytes(java.nio.charset.StandardCharsets.UTF_8));
            StringBuilder sb = new StringBuilder(raw.length * 2);
            for (byte b : raw) {
                sb.append(String.format("%02x", b));
            }
            return java.security.MessageDigest.isEqual(
                    sb.toString().toLowerCase().getBytes(java.nio.charset.StandardCharsets.UTF_8),
                    signHex.toLowerCase().getBytes(java.nio.charset.StandardCharsets.UTF_8));
        } catch (Exception e) {
            log.warn("HMAC 验签异常: {}", e.getMessage());
            return false;
        }
    }

    // ===== 内部实现 =====

    private long nextSeq(String pc, String date) {
        Long v = redis.increment(SN_SEQ_KEY + pc + ":" + date);
        return v != null ? v : (RANDOM.nextInt(99999) + 1);
    }

    private String normalizeProductCode(String productCode) {
        String pc = (productCode == null ? "" : productCode).toUpperCase().replaceAll("[^A-Z0-9]", "");
        if (pc.length() >= 4) {
            return pc.substring(0, 4);
        }
        return (pc + "0000").substring(0, 4);
    }

    private String randomString(String charset, int length) {
        StringBuilder sb = new StringBuilder(length);
        for (int i = 0; i < length; i++) {
            sb.append(charset.charAt(RANDOM.nextInt(charset.length())));
        }
        return sb.toString();
    }

    /**
     * Luhn mod 36 校验字符（输入为 A-Z0-9）
     */
    private static char luhnMod36CheckChar(String input) {
        int factor = 2;
        int sum = 0;
        int n = 36;
        for (int i = input.length() - 1; i >= 0; i--) {
            int code = BASE36.indexOf(Character.toUpperCase(input.charAt(i)));
            if (code < 0) {
                code = 0;
            }
            int addend = factor * code;
            factor = (factor == 2) ? 1 : 2;
            addend = (addend / n) + (addend % n);
            sum += addend;
        }
        int remainder = sum % n;
        int check = (n - remainder) % n;
        return BASE36.charAt(check);
    }
}
