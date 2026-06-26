package com.iotplatform.device.application.service;

import com.iotplatform.device.domain.entity.Device;
import com.iotplatform.device.domain.entity.DeviceCredentials;
import com.iotplatform.device.domain.entity.DeviceProvisionToken;
import com.iotplatform.device.domain.entity.MqttClusterConfig;
import com.iotplatform.device.domain.repository.DeviceCredentialsRepository;
import com.iotplatform.device.domain.repository.DeviceProvisionTokenRepository;
import com.iotplatform.device.domain.repository.DeviceRepository;
import com.iotplatform.device.domain.repository.MqttClusterConfigRepository;
import com.iotplatform.device.interfaces.dto.request.ExchangeCredentialsRequest;
import com.iotplatform.device.interfaces.dto.response.ConnectionStatusVO;
import com.iotplatform.device.interfaces.dto.response.CredentialsResponse;
import com.iotplatform.device.interfaces.dto.response.ProvisionTokenResponse;
import com.iotplatform.device.interfaces.dto.response.RefreshCredentialsResponse;
import com.iotplatform.framework.common.exception.BusinessException;
import com.iotplatform.framework.common.result.ResultCode;
import com.iotplatform.framework.redis.RedisTemplateHelper;
import com.iotplatform.framework.security.context.UserContextHolder;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import javax.crypto.Mac;
import javax.crypto.spec.SecretKeySpec;
import java.nio.charset.StandardCharsets;
import java.security.SecureRandom;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Base64;
import java.util.List;
import java.util.Map;
import java.util.concurrent.TimeUnit;

/**
 * 设备注册服务
 *
 * @author IoT Platform
 * @date 2026-05-22
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class DeviceRegistrationService {

    private final DeviceRepository deviceRepository;
    private final DeviceCredentialsRepository credentialsRepository;
    private final DeviceProvisionTokenRepository tokenRepository;
    private final MqttClusterConfigRepository clusterConfigRepository;
    private final RedisTemplateHelper redis;

    /** 配网Token有效期（秒） */
    @Value("${device.provision.token.ttl:300}")
    private Integer provisionTokenTtl;

    /** License有效期（小时） */
    @Value("${device.license.ttl:24}")
    private Integer licenseTtl;

    /** 默认MQTT Broker地址 */
    @Value("${mqtt.broker.host:mqtt.iot-platform.com}")
    private String defaultMqttHost;

    /** 默认MQTT端口 */
    @Value("${mqtt.broker.port:1883}")
    private Integer defaultMqttPort;

    /** Token签名密钥 */
    @Value("${device.provision.token.secret:iot-platform-secret-key}")
    private String tokenSecret;

    private static final String REDIS_KEY_PROVISION_TOKEN = "device:provision:token:";
    private static final String REDIS_KEY_CREDENTIALS = "device:credentials:";
    private static final SecureRandom SECURE_RANDOM = new SecureRandom();

    /**
     * 生成配网Token
     */
    @Transactional
    public ProvisionTokenResponse generateProvisionToken(String deviceId) {
        // 从UserContext获取userId
        String userIdStr = UserContextHolder.getUserId();
        if (userIdStr == null) {
            throw new BusinessException(ResultCode.UNAUTHORIZED, "用户未登录");
        }
        try {
            Long userId = Long.parseLong(userIdStr);
            return generateProvisionToken(deviceId, userId);
        } catch (NumberFormatException e) {
            throw new BusinessException(ResultCode.UNAUTHORIZED, "用户身份无效，请重新登录");
        }
    }

    /**
     * 生成配网Token（指定用户ID）
     * 用于调试用户或系统内部调用
     *
     * @param deviceId 设备ID
     * @param userId 用户ID
     * @return 配网Token响应
     */
    @Transactional
    public ProvisionTokenResponse generateProvisionToken(String deviceId, Long userId) {
        log.info("生成配网Token, deviceId={}, userId={}", deviceId, userId);

        // 1. 验证设备存在
        Device device = deviceRepository.findById(deviceId)
                .orElseThrow(() -> new BusinessException(ResultCode.NOT_FOUND, "设备不存在"));

        // 2. 生成Token（8位16进制大写字符串）
        String token = generateHexString(8);
        long timestamp = System.currentTimeMillis();

        // 3. 生成签名
        String sign = generateSign(deviceId, device.getProductId(), timestamp);

        // 4. 构建Token实体
        DeviceProvisionToken provisionToken = new DeviceProvisionToken();
        provisionToken.setToken(token);
        provisionToken.setDeviceId(deviceId);
        provisionToken.setProductId(device.getProductId());
        provisionToken.setTenantId(device.getTenantId());
        provisionToken.setUserId(userId);
        provisionToken.setSign(sign);
        provisionToken.setExpiresAt(LocalDateTime.now().plusSeconds(provisionTokenTtl));
        provisionToken.setStatus(DeviceProvisionToken.STATUS_UNUSED);

        // 5. 保存到数据库
        tokenRepository.save(provisionToken);

        // 6. 缓存到Redis（用于快速验证）
        Map<String, String> tokenCache = Map.of(
                "token", token,
                "deviceId", deviceId,
                "productId", device.getProductId(),
                "userId", userId.toString(),
                "sign", sign
        );
        redis.hashPutAll(REDIS_KEY_PROVISION_TOKEN + deviceId, tokenCache);
        redis.expire(REDIS_KEY_PROVISION_TOKEN + deviceId, provisionTokenTtl, TimeUnit.SECONDS);

        // 7. 构建响应
        ProvisionTokenResponse response = new ProvisionTokenResponse();
        response.setToken(token);
        response.setSign(sign);
        response.setDeviceId(deviceId);
        response.setProductId(device.getProductId());
        response.setExpiresIn(provisionTokenTtl);
        response.setExpiresAt(provisionToken.getExpiresAt());

        log.info("配网Token生成成功, deviceId={}, userId={}, token={}", deviceId, userId, token);
        return response;
    }

    /**
     * 换取设备凭证
     */
    @Transactional
    public CredentialsResponse exchangeCredentials(String deviceId, ExchangeCredentialsRequest request) {
        log.info("换取设备凭证, deviceId={}, token={}", deviceId, request.getToken());

        // 1. 验证配网Token
        Map<Object, Object> tokenCache = redis.hashGetAll(REDIS_KEY_PROVISION_TOKEN + deviceId);

        if (tokenCache.isEmpty()) {
            // Redis没有，尝试从数据库获取
            DeviceProvisionToken dbToken = tokenRepository.findValidTokenByDeviceId(deviceId)
                    .orElseThrow(() -> new BusinessException(ResultCode.UNAUTHORIZED, "配网Token已过期，请重新配网"));

            // 验证签名
            if (!verifySign(deviceId, dbToken.getProductId(), dbToken.getSign(), request.getSign())) {
                throw new BusinessException(ResultCode.UNAUTHORIZED, "签名验证失败");
            }

            // 检查Token是否匹配
            if (!dbToken.getToken().equals(request.getToken())) {
                throw new BusinessException(ResultCode.UNAUTHORIZED, "配网Token无效");
            }
        } else {
            // 验证token和签名
            if (!request.getToken().equals(tokenCache.get("token"))) {
                throw new BusinessException(ResultCode.UNAUTHORIZED, "配网Token无效");
            }

            long timestamp = System.currentTimeMillis();
            String expectedSign = generateSign(deviceId, (String) tokenCache.get("productId"), timestamp);
            // 签名验证（简化版，直接比对）
            if (!request.getSign().equals(tokenCache.get("sign"))) {
                // 如果签名不包含timestamp，重新验证
                if (!verifySignFromCache(tokenCache, request.getSign())) {
                    throw new BusinessException(ResultCode.UNAUTHORIZED, "签名验证失败");
                }
            }
        }

        // 2. 删除已使用的Token（一次性）
        redis.delete(REDIS_KEY_PROVISION_TOKEN + deviceId);
        tokenRepository.updateStatus(request.getToken(), DeviceProvisionToken.STATUS_USED);

        // 3. 获取设备信息
        Device device = deviceRepository.findById(deviceId)
                .orElseThrow(() -> new BusinessException(ResultCode.NOT_FOUND, "设备不存在"));

        // 4. 获取MQTT集群配置
        MqttClusterConfig cluster = clusterConfigRepository.findActiveByTenantId(device.getTenantId())
                .orElseGet(() -> {
                    // 使用默认配置
                    MqttClusterConfig defaultCluster = new MqttClusterConfig();
                    defaultCluster.setBrokerHost(defaultMqttHost);
                    defaultCluster.setBrokerPort(defaultMqttPort);
                    defaultCluster.setId("default");
                    return defaultCluster;
                });

        // 5. 生成MQTT凭证
        String mqttPassword = generateRandomString(32);
        String mqttUsername = "dev_" + deviceId;

        // 6. 构建主题配置
        String topicsJson = buildTopicsJson(deviceId);

        // 7. 创建凭证
        DeviceCredentials credentials = new DeviceCredentials();
        credentials.setId("cred_" + generateRandomString(12));
        credentials.setDeviceId(deviceId);
        credentials.setProductId(device.getProductId());
        credentials.setTenantId(device.getTenantId());
        credentials.setMqttUsername(mqttUsername);
        credentials.setMqttPassword(encryptPassword(mqttPassword));
        credentials.setMqttClientId(deviceId);
        credentials.setClusterId(cluster.getId());
        credentials.setTopicsConfig(topicsJson);
        credentials.setExpiresAt(LocalDateTime.now().plusHours(licenseTtl));
        credentials.setStatus(DeviceCredentials.STATUS_ACTIVE);

        // 8. 保存到数据库
        credentialsRepository.save(credentials);

        // 9. 缓存到Redis
        Map<String, String> credCache = Map.of(
                "id", credentials.getId(),
                "deviceId", deviceId,
                "productId", device.getProductId(),
                "password", mqttPassword,
                "clientId", deviceId,
                "expiresAt", String.valueOf(credentials.getExpiresAt().toEpochSecond(java.time.ZoneOffset.UTC)),
                "clusterId", cluster.getId(),
                "topics", topicsJson
        );
        redis.hashPutAll(REDIS_KEY_CREDENTIALS + deviceId, credCache);
        redis.expire(REDIS_KEY_CREDENTIALS + deviceId, licenseTtl, TimeUnit.HOURS);

        // 10. 构建响应
        return buildCredentialsResponse(credentials, cluster, mqttPassword);
    }

    /**
     * 刷新凭证
     */
    @Transactional
    public RefreshCredentialsResponse refreshCredentials(String deviceId) {
        log.info("刷新凭证, deviceId={}", deviceId);

        // 1. 获取当前凭证
        DeviceCredentials oldCred = credentialsRepository.findByDeviceId(deviceId)
                .orElseThrow(() -> new BusinessException(ResultCode.NOT_FOUND, "设备凭证不存在，需要重新配网"));

        // 2. 检查是否过期太久（超过7天不允许刷新）
        if (oldCred.getExpiresAt().isBefore(LocalDateTime.now().minusDays(7))) {
            throw new BusinessException(ResultCode.BAD_REQUEST, "凭证已过期太久，需要重新配网");
        }

        // 3. 生成新凭证
        String newPassword = generateRandomString(32);
        String newCredId = "cred_" + generateRandomString(12);

        // 4. 更新凭证
        DeviceCredentials newCredentials = new DeviceCredentials();
        newCredentials.setId(newCredId);
        newCredentials.setDeviceId(deviceId);
        newCredentials.setProductId(oldCred.getProductId());
        newCredentials.setTenantId(oldCred.getTenantId());
        newCredentials.setMqttUsername(oldCred.getMqttUsername());
        newCredentials.setMqttPassword(encryptPassword(newPassword));
        newCredentials.setMqttClientId(oldCred.getMqttClientId());
        newCredentials.setClusterId(oldCred.getClusterId());
        newCredentials.setTopicsConfig(oldCred.getTopicsConfig());
        newCredentials.setExpiresAt(LocalDateTime.now().plusHours(licenseTtl));
        newCredentials.setStatus(DeviceCredentials.STATUS_ACTIVE);

        credentialsRepository.save(newCredentials);

        // 5. 作废旧凭证（加入黑名单）
        String blacklistKey = "credentials:blacklist:" + oldCred.getId();
        redis.set(blacklistKey, "revoked", licenseTtl, TimeUnit.HOURS);

        // 6. 更新Redis缓存
        redis.delete(REDIS_KEY_CREDENTIALS + deviceId);
        Map<String, String> credCache = Map.of(
                "id", newCredId,
                "deviceId", deviceId,
                "productId", oldCred.getProductId(),
                "password", newPassword,
                "clientId", deviceId,
                "expiresAt", String.valueOf(newCredentials.getExpiresAt().toEpochSecond(java.time.ZoneOffset.UTC)),
                "clusterId", oldCred.getClusterId()
        );
        redis.hashPutAll(REDIS_KEY_CREDENTIALS + deviceId, credCache);
        redis.expire(REDIS_KEY_CREDENTIALS + deviceId, licenseTtl, TimeUnit.HOURS);

        // 7. 返回
        RefreshCredentialsResponse response = new RefreshCredentialsResponse();
        response.setCredentialsId(newCredId);
        response.setExpiresAt(newCredentials.getExpiresAt().format(DateTimeFormatter.ISO_LOCAL_DATE_TIME));

        log.info("凭证刷新成功, deviceId={}, newCredId={}", deviceId, newCredId);
        return response;
    }

    /**
     * 撤销设备凭证（幂等）
     * DB 凭证置为已撤销 + 删除 Redis 凭证缓存，使 EMQX 认证回调立即拒绝该设备。
     * 用于设备删除、风控、主动下线等场景。
     */
    @Transactional
    public void revokeCredentials(String deviceId) {
        log.info("撤销设备凭证, deviceId={}", deviceId);

        credentialsRepository.findByDeviceId(deviceId).ifPresent(cred ->
                credentialsRepository.updateStatus(cred.getId(), DeviceCredentials.STATUS_REVOKED));

        // 删除 Redis 凭证缓存：iot_core auth-webhook 据此校验，删除后即时失效
        redis.delete(REDIS_KEY_CREDENTIALS + deviceId);

        log.info("设备凭证已撤销, deviceId={}", deviceId);
    }

    /**
     * 获取凭证状态（用于设备查询）
     */
    public CredentialsResponse getCredentialsStatus(String deviceId) {
        Map<Object, Object> cache = redis.hashGetAll(REDIS_KEY_CREDENTIALS + deviceId);
        if (!cache.isEmpty()) {
            // 从缓存返回
            CredentialsResponse response = new CredentialsResponse();
            response.setCredentialsId((String) cache.get("id"));

            CredentialsResponse.MqttConfig mqtt = new CredentialsResponse.MqttConfig();
            mqtt.setUsername((String) cache.get("username"));
            mqtt.setClientId((String) cache.get("clientId"));
            response.setMqtt(mqtt);

            return response;
        }

        // 从数据库获取
        DeviceCredentials cred = credentialsRepository.findByDeviceId(deviceId)
                .orElseThrow(() -> new BusinessException(ResultCode.NOT_FOUND, "设备凭证不存在"));

        MqttClusterConfig cluster = clusterConfigRepository.findById(cred.getClusterId())
                .orElse(null);
        return buildCredentialsResponse(cred, cluster, decryptPassword(cred.getMqttPassword()));
    }

    // ==================== 私有方法 ====================

    /**
     * 生成随机字符串
     */
    private String generateRandomString(int length) {
        String chars = "ABCDEFGHIJKLMNOPQRSTUVWXYZabcdefghijklmnopqrstuvwxyz0123456789";
        StringBuilder sb = new StringBuilder(length);
        for (int i = 0; i < length; i++) {
            sb.append(chars.charAt(SECURE_RANDOM.nextInt(chars.length())));
        }
        return sb.toString();
    }

    /**
     * 生成指定长度的16进制大写字符串
     */
    private String generateHexString(int length) {
        String chars = "0123456789ABCDEF";
        StringBuilder sb = new StringBuilder(length);
        for (int i = 0; i < length; i++) {
            sb.append(chars.charAt(SECURE_RANDOM.nextInt(chars.length())));
        }
        return sb.toString();
    }

    /**
     * 生成签名
     */
    private String generateSign(String deviceId, String productId, long timestamp) {
        try {
            String message = deviceId + productId + timestamp;
            Mac mac = Mac.getInstance("HmacSHA256");
            SecretKeySpec secretKey = new SecretKeySpec(tokenSecret.getBytes(StandardCharsets.UTF_8), "HmacSHA256");
            mac.init(secretKey);
            byte[] hmacBytes = mac.doFinal(message.getBytes(StandardCharsets.UTF_8));
            return Base64.getEncoder().encodeToString(hmacBytes);
        } catch (Exception e) {
            log.error("生成签名失败", e);
            throw new BusinessException(ResultCode.INTERNAL_ERROR, "生成签名失败");
        }
    }

    /**
     * 验证签名
     */
    private boolean verifySign(String deviceId, String productId, String originalSign, String providedSign) {
        // 简化验证：直接比对（实际应该用时间窗口验证）
        return originalSign != null && originalSign.equals(providedSign);
    }

    /**
     * 从缓存验证签名
     */
    private boolean verifySignFromCache(Map<Object, Object> cache, String providedSign) {
        String cachedSign = (String) cache.get("sign");
        return cachedSign != null && cachedSign.equals(providedSign);
    }

    /**
     * 构建主题配置JSON
     */
    private String buildTopicsJson(String deviceId) {
        return String.format(
                "{\"propertyUp\":\"/device/%s/property/up\",\"propertyDown\":\"/device/%s/property/down\",\"commandUp\":\"/device/%s/command/up\",\"commandDown\":\"/device/%s/command/down\",\"shadowUpdate\":\"/device/%s/shadow/update\"}",
                deviceId, deviceId, deviceId, deviceId, deviceId
        );
    }

    /**
     * 构建凭证响应
     */
    private CredentialsResponse buildCredentialsResponse(DeviceCredentials credentials, MqttClusterConfig cluster, String mqttPassword) {
        CredentialsResponse response = new CredentialsResponse();
        response.setCredentialsId(credentials.getId());
        response.setDeviceId(credentials.getDeviceId());
        response.setExpiresAt(credentials.getExpiresAt());

        CredentialsResponse.MqttConfig mqtt = new CredentialsResponse.MqttConfig();
        mqtt.setHost(cluster != null ? cluster.getBrokerHost() : defaultMqttHost);
        mqtt.setPort(cluster != null ? cluster.getBrokerPort() : defaultMqttPort);
        mqtt.setTlsPort(cluster != null ? cluster.getTlsPort() : 8883);
        mqtt.setUsername(credentials.getMqttUsername());
        mqtt.setPassword(mqttPassword);
        mqtt.setClientId(credentials.getMqttClientId());
        mqtt.setProtocol("mqtt");
        response.setMqtt(mqtt);

        CredentialsResponse.TopicConfig topics = new CredentialsResponse.TopicConfig();
        topics.setPropertyUp("/device/" + credentials.getDeviceId() + "/property/up");
        topics.setPropertyDown("/device/" + credentials.getDeviceId() + "/property/down");
        topics.setCommandUp("/device/" + credentials.getDeviceId() + "/command/up");
        topics.setCommandDown("/device/" + credentials.getDeviceId() + "/command/down");
        topics.setShadowUpdate("/device/" + credentials.getDeviceId() + "/shadow/update");
        response.setTopics(topics);

        return response;
    }

    /**
     * 密码加密（实际应该用bcrypt，这里简化处理）
     */
    private String encryptPassword(String password) {
        // 实际应该使用 BCryptPasswordEncoder
        return password; // 简化：直接存储原文（生产环境必须加密）
    }

    /**
     * 密码解密
     */
    private String decryptPassword(String encryptedPassword) {
        return encryptedPassword; // 简化
    }

    // ==================== 连接状态追踪 ====================

    /**
     * 获取设备连接状态
     */
    public ConnectionStatusVO getConnectionStatus(String deviceId) {
        ConnectionStatusVO status = new ConnectionStatusVO();
        status.setDeviceId(deviceId);
        status.setCurrentStep(1);

        // 构建步骤列表
        java.util.List<ConnectionStatusVO.StepInfo> steps = new java.util.ArrayList<>();

        // Step 1: 配网Token
        ConnectionStatusVO.StepInfo step1 = new ConnectionStatusVO.StepInfo();
        step1.setId(1);
        step1.setName("生成配网Token");
        step1.setStatus("pending");
        steps.add(step1);

        // Step 2: 获取License
        ConnectionStatusVO.StepInfo step2 = new ConnectionStatusVO.StepInfo();
        step2.setId(2);
        step2.setName("获取License");
        step2.setStatus("pending");
        steps.add(step2);

        // Step 3: 连接MQTT
        ConnectionStatusVO.StepInfo step3 = new ConnectionStatusVO.StepInfo();
        step3.setId(3);
        step3.setName("连接MQTT");
        step3.setStatus("pending");
        steps.add(step3);

        // Step 4: 数据上报
        ConnectionStatusVO.StepInfo step4 = new ConnectionStatusVO.StepInfo();
        step4.setId(4);
        step4.setName("数据上报");
        step4.setStatus("pending");
        steps.add(step4);

        status.setSteps(steps);
        status.setConnectionStatus("pending");

        // 检查当前状态
        // 1. 检查是否有有效Token
        java.util.Optional<DeviceProvisionToken> token = tokenRepository.findValidTokenByDeviceId(deviceId);
        if (token.isPresent()) {
            step1.setStatus("completed");
            status.setCurrentStep(2);
        }

        // 2. 检查是否有有效凭证
        java.util.Optional<DeviceCredentials> credentials = credentialsRepository.findByDeviceId(deviceId);
        if (credentials.isPresent()) {
            step2.setStatus("completed");
            status.setCurrentStep(3);

            // 设置MQTT连接信息
            ConnectionStatusVO.MqttConnectionInfo mqttInfo = new ConnectionStatusVO.MqttConnectionInfo();
            mqttInfo.setUsername(credentials.get().getMqttUsername());
            mqttInfo.setClientId(credentials.get().getMqttClientId());
            mqttInfo.setBrokerHost(defaultMqttHost);
            mqttInfo.setBrokerPort(defaultMqttPort);
            mqttInfo.setWsPort(8083);

            // 设置主题
            java.util.List<String> subscribeTopics = java.util.Arrays.asList(
                    "/device/" + deviceId + "/property/down",
                    "/device/" + deviceId + "/command/down"
            );
            mqttInfo.setSubscribeTopics(subscribeTopics);

            java.util.List<String> publishTopics = java.util.Arrays.asList(
                    "/device/" + deviceId + "/property/up",
                    "/device/" + deviceId + "/command/up"
            );
            mqttInfo.setPublishTopics(publishTopics);

            status.setMqttInfo(mqttInfo);
        }

        return status;
    }

    /**
     * 重置设备连接流程
     */
    public void resetConnection(String deviceId) {
        log.info("重置设备连接流程, deviceId={}", deviceId);

        // 删除Redis缓存
        redis.delete(REDIS_KEY_PROVISION_TOKEN + deviceId);
        redis.delete(REDIS_KEY_CREDENTIALS + deviceId);

        // 撤销旧凭证（加入黑名单）
        credentialsRepository.findByDeviceId(deviceId).ifPresent(cred -> {
            credentialsRepository.updateStatus(cred.getId(), DeviceCredentials.STATUS_REVOKED);
            redis.set("credentials:blacklist:" + cred.getId(), "revoked", 7, TimeUnit.DAYS);
        });

        log.info("设备连接流程已重置, deviceId={}", deviceId);
    }
}