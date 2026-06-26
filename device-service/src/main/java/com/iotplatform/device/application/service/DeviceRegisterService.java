package com.iotplatform.device.application.service;

import com.iotplatform.device.domain.entity.DeviceSecret;
import com.iotplatform.device.domain.entity.Product;
import com.iotplatform.device.domain.repository.DeviceSecretRepository;
import com.iotplatform.device.domain.repository.ProductRepository;
import com.iotplatform.device.interfaces.dto.request.DeviceRegisterRequest;
import com.iotplatform.device.interfaces.dto.response.DeviceRegisterResponse;
import com.iotplatform.framework.common.exception.BusinessException;
import com.iotplatform.framework.common.result.ResultCode;
import com.iotplatform.framework.redis.RedisTemplateHelper;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

/**
 * 一型一密动态注册服务
 * 设备用 ProductSecret 验签后，下发其预注册的 DeviceSecret。
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class DeviceRegisterService {

    private final ProductRepository productRepository;
    private final DeviceSecretRepository deviceSecretRepository;
    private final DeviceKeyService deviceKeyService;
    private final RedisTemplateHelper redis;

    private static final String REDIS_DEVICE_SECRET_KEY = "iot:device:secret:";

    /**
     * 动态注册：验签 ProductSecret → 返回预注册的 DeviceSecret
     */
    public DeviceRegisterResponse register(DeviceRegisterRequest req) {
        Product product = productRepository.findByProductKey(req.getProductKey())
                .orElseThrow(() -> new BusinessException(ResultCode.NOT_FOUND, "ProductKey 不存在"));

        if (product.getProductSecret() == null || product.getProductSecret().isEmpty()) {
            throw new BusinessException(ResultCode.BAD_REQUEST, "产品未开通动态注册");
        }

        // 验签：content = deviceName{dn}productKey{pk}random{r}（字典序）
        String content = "deviceName" + req.getDeviceName()
                + "productKey" + req.getProductKey()
                + "random" + req.getRandom();
        if (!deviceKeyService.verifyHmacSha256(product.getProductSecret(), content, req.getSign())) {
            throw new BusinessException(ResultCode.UNAUTHORIZED, "动态注册签名校验失败");
        }

        // 预注册模式：DeviceName 须已在产线创建
        DeviceSecret secret = deviceSecretRepository
                .findByProductKeyAndDeviceName(req.getProductKey(), req.getDeviceName())
                .orElseThrow(() -> new BusinessException(ResultCode.NOT_FOUND, "设备未预注册: " + req.getDeviceName()));

        // 确保 Redis 已写入（供 Golang 连接验签）
        redis.set(REDIS_DEVICE_SECRET_KEY + req.getDeviceName() + "&" + req.getProductKey(),
                secret.getDeviceSecret());

        log.info("一型一密动态注册成功, productKey={}, deviceName={}", req.getProductKey(), req.getDeviceName());
        return new DeviceRegisterResponse(req.getProductKey(), req.getDeviceName(), secret.getDeviceSecret());
    }
}
