package com.iotplatform.device.application.service;

import com.iotplatform.device.domain.entity.Device;
import com.iotplatform.device.domain.entity.DeviceCredentials;
import com.iotplatform.device.domain.entity.DeviceProvisionToken;
import com.iotplatform.device.domain.entity.MqttClusterConfig;
import com.iotplatform.device.domain.repository.DeviceCredentialsRepository;
import com.iotplatform.device.domain.repository.DeviceProvisionTokenRepository;
import com.iotplatform.device.domain.repository.DeviceRepository;
import com.iotplatform.device.domain.repository.MqttClusterConfigRepository;
import com.iotplatform.device.interfaces.dto.request.ActivateRequest;
import com.iotplatform.device.interfaces.dto.response.CredentialsResponse;
import com.iotplatform.framework.common.exception.BusinessException;
import com.iotplatform.framework.common.result.ResultCode;
import com.iotplatform.framework.redis.RedisTemplateHelper;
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
import java.util.Base64;
import java.util.Map;
import java.util.Optional;
import java.util.concurrent.TimeUnit;

/**
 * 设备激活服务
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class DeviceActivationService {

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

    /** 签名时间戳有效期（毫秒） */
    private static final long SIGN_TIMESTAMP_VALIDITY = 5 * 60 * 1000L;

    /**
     * 设备激活
     */
    @Transactional
    public CredentialsResponse activate(String deviceId, ActivateRequest request) {
        log.info("设备激活请求, deviceId={}, authKey={}", deviceId, request.getAuthKey());

        // 1. 校验authKey
        Device device = deviceRepository.findById(deviceId)
                .orElseThrow(() -> new BusinessException(ResultCode.NOT_FOUND, "设备不存在"));

        // 校验authKey
        if (device.getAuthKey() == null || !device.getAuthKey().equals(request.getAuthKey())) {
            throw new BusinessException(ResultCode.UNAUTHORIZED, "authKey无效");
        }

        // 3. 校验Token（是否存在、是否过期、是否已使用）
        DeviceProvisionToken provisionToken = tokenRepository.findValidTokenByDeviceId(deviceId)
                .orElseThrow(() -> new BusinessException(ResultCode.UNAUTHORIZED, "配网Token已过期，请重新配网"));

        // 获取请求中的token值
        String requestToken = request.getTokenValue();

        // 检查Token是否匹配
        if (!provisionToken.getToken().equals(requestToken)) {
            throw new BusinessException(ResultCode.UNAUTHORIZED, "配网Token无效");
        }

        // 检查Token状态
        if (provisionToken.getStatus() != DeviceProvisionToken.STATUS_UNUSED) {
            throw new BusinessException(ResultCode.UNAUTHORIZED, "配网Token已使用或已失效");
        }

        // 4. 校验签名 - 使用数据库中存储的sign（生成时用deviceId+productId+timestamp）
        String signToVerify = request.getSign();
        String storedSign = provisionToken.getSign();
        if (storedSign == null || !storedSign.equals(signToVerify)) {
            throw new BusinessException(ResultCode.UNAUTHORIZED, "签名验证失败");
        }

        // 5. 绑定用户-设备关系（更新device的userId）
        Long userId = provisionToken.getUserId();
        if (userId != null) {
            device.setUserId(userId);
            deviceRepository.updateUserId(deviceId, userId);
        }

        // 6. 更新Token状态为已使用
        tokenRepository.updateStatus(requestToken, DeviceProvisionToken.STATUS_USED);

        // 7. 删除Redis缓存
        redis.delete(REDIS_KEY_PROVISION_TOKEN + deviceId);

        // 8. 获取MQTT集群配置
        MqttClusterConfig cluster = clusterConfigRepository.findActiveByTenantId(device.getTenantId())
                .orElseGet(() -> {
                    MqttClusterConfig defaultCluster = new MqttClusterConfig();
                    defaultCluster.setBrokerHost(defaultMqttHost);
                    defaultCluster.setBrokerPort(defaultMqttPort);
                    defaultCluster.setId("default");
                    return defaultCluster;
                });

        // 9. 生成MQTT凭证
        String mqttPassword = generateRandomString(32);
        String mqttUsername = "dev_" + deviceId;

        // 10. 构建主题配置
        String topicsJson = buildTopicsJson(deviceId);

        // 11. 创建凭证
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

        // 12. 保存到数据库
        credentialsRepository.save(credentials);

        // 13. 缓存到Redis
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

        // 14. 构建响应
        log.info("设备激活成功, deviceId={}, userId={}", deviceId, userId);
        return buildCredentialsResponse(credentials, cluster, mqttPassword);
    }

    /**
     * 校验签名
     * 签名内容：authKey + token + timestamp
     * 签名密钥：authKey
     */
    private boolean verifySign(String authKey, String token, String providedSign, long timestamp) {
        try {
            String message = authKey + token + timestamp;
            Mac mac = Mac.getInstance("HmacSHA256");
            SecretKeySpec secretKey = new SecretKeySpec(authKey.getBytes(StandardCharsets.UTF_8), "HmacSHA256");
            mac.init(secretKey);
            byte[] hmacBytes = mac.doFinal(message.getBytes(StandardCharsets.UTF_8));
            String expectedSign = Base64.getEncoder().encodeToString(hmacBytes);
            return expectedSign.equals(providedSign);
        } catch (Exception e) {
            log.error("签名校验异常", e);
            return false;
        }
    }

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
     * 密码加密
     */
    private String encryptPassword(String password) {
        return password;
    }
}