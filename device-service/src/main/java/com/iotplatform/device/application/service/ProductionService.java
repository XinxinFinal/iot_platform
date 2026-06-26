package com.iotplatform.device.application.service;

import com.iotplatform.device.domain.entity.Device;
import com.iotplatform.device.domain.entity.DeviceGroup;
import com.iotplatform.device.domain.entity.DeviceSecret;
import com.iotplatform.device.domain.entity.Product;
import com.iotplatform.device.domain.repository.DeviceGroupRepository;
import com.iotplatform.device.domain.repository.DeviceRepository;
import com.iotplatform.device.domain.repository.DeviceSecretRepository;
import com.iotplatform.device.domain.repository.ProductRepository;
import com.iotplatform.device.interfaces.dto.request.BatchCreateDeviceCommand;
import com.iotplatform.device.interfaces.dto.response.DeviceSecretInfoVO;
import com.iotplatform.device.interfaces.dto.response.DeviceVO;
import com.iotplatform.framework.common.exception.BusinessException;
import com.iotplatform.framework.common.result.ResultCode;
import com.iotplatform.framework.redis.RedisTemplateHelper;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.BeanUtils;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;
import java.util.concurrent.atomic.AtomicInteger;

/**
 * 生产管理服务
 *
 * @author IoT Platform
 * @date 2026-05-21
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class ProductionService {

    private final DeviceRepository deviceRepository;
    private final ProductRepository productRepository;
    private final DeviceGroupRepository deviceGroupRepository;
    private final DeviceKeyService deviceKeyService;
    private final DeviceSecretRepository deviceSecretRepository;
    private final RedisTemplateHelper redis;

    /** Golang 验签读取的设备密钥 Redis Key 前缀（value=deviceSecret，key 与 MQTT username 一致） */
    private static final String REDIS_DEVICE_SECRET_KEY = "iot:device:secret:";

    private static final DateTimeFormatter DEVICE_CODE_FORMAT = DateTimeFormatter.ofPattern("yyyyMMddHHmmss");

    /**
     * 批量创建设备
     */
    @Transactional
    public List<DeviceVO> batchCreateDevices(BatchCreateDeviceCommand command) {
        log.info("批量创建设备, productId={}, count={}", command.getProductId(), command.getDevices().size());

        // 验证产品存在
        Product product = productRepository.findById(command.getProductId())
                .orElseThrow(() -> new BusinessException(ResultCode.NOT_FOUND, "产品不存在"));

        // 验证分组（如果指定）
        if (command.getGroupId() != null) {
            deviceGroupRepository.findById(command.getGroupId())
                    .orElseThrow(() -> new BusinessException(ResultCode.NOT_FOUND, "设备分组不存在"));
        }

        // 确保产品已有 ProductKey / ProductSecret（存量产品惰性补全）
        if (product.getProductKey() == null || product.getProductKey().isEmpty()
                || product.getProductSecret() == null || product.getProductSecret().isEmpty()) {
            if (product.getProductKey() == null || product.getProductKey().isEmpty()) {
                product.setProductKey(deviceKeyService.generateProductKey());
            }
            if (product.getProductSecret() == null || product.getProductSecret().isEmpty()) {
                product.setProductSecret(deviceKeyService.generateProductSecret());
            }
            productRepository.update(product);
        }

        List<DeviceVO> result = new ArrayList<>();
        AtomicInteger successCount = new AtomicInteger(0);

        for (BatchCreateDeviceCommand.DeviceItem item : command.getDevices()) {
            try {
                // 检查设备编码是否已存在
                if (deviceRepository.findByDeviceCode(item.getDeviceCode()).isPresent()) {
                    log.warn("设备编码已存在, deviceCode={}", item.getDeviceCode());
                    continue;
                }

                Device device = new Device();
                device.setDeviceName(item.getDeviceName());
                device.setDeviceCode(item.getDeviceCode());
                device.setProductId(command.getProductId());
                device.setTenantId(product.getTenantId());
                device.setStatus("INACTIVE");
                device.setDeviceType(item.getDeviceType() != null ? item.getDeviceType() : command.getDeviceType());
                device.setProtocol(item.getProtocol() != null ? item.getProtocol() : command.getProtocol());
                device.setDescription(item.getDescription());
                device.setIsVirtual(item.getIsVirtual() != null ? item.getIsVirtual() : command.getIsVirtual());

                // 生成设备序列号（烧录用，便于追溯）
                String sn = deviceKeyService.generateSn(product.getProductCode());
                device.setSn(sn);

                Device saved = deviceRepository.save(device);

                // 生成三要素中的 DeviceSecret（一机一密）；DeviceName 用 deviceCode
                String deviceName = saved.getDeviceCode();
                String deviceSecret = deviceKeyService.generateDeviceSecret();

                DeviceSecret secret = new DeviceSecret();
                secret.setDeviceId(saved.getId());
                secret.setProductId(command.getProductId());
                secret.setProductKey(product.getProductKey());
                secret.setDeviceName(deviceName);
                secret.setDeviceSecret(deviceSecret);
                deviceSecretRepository.save(secret);

                // 写 Redis 供 Golang 验签：key = iot:device:secret:{deviceName}&{productKey}（与 MQTT username 一致）
                redis.set(REDIS_DEVICE_SECRET_KEY + deviceName + "&" + product.getProductKey(), deviceSecret);

                result.add(convertToVO(saved));
                successCount.incrementAndGet();
            } catch (Exception e) {
                log.error("创建设备失败, deviceCode={}, error={}", item.getDeviceCode(), e.getMessage());
            }
        }

        log.info("批量创建设备完成, successCount={}", successCount.get());
        return result;
    }

    /**
     * 获取设备模板列表
     */
    @Transactional(readOnly = true)
    public List<DeviceVO> getDeviceTemplates(String productId) {
        log.debug("获取设备模板, productId={}", productId);

        Product product = productRepository.findById(productId)
                .orElseThrow(() -> new BusinessException(ResultCode.NOT_FOUND, "产品不存在"));

        // 返回产品信息作为模板基础
        DeviceVO template = new DeviceVO();
        template.setProductId(product.getId());
        template.setDeviceType(product.getProtocol());
        template.setProtocol(product.getProtocol());

        return List.of(template);
    }

    /**
     * 查询已投产设备
     */
    @Transactional(readOnly = true)
    public List<DeviceVO> listProducedDevices(String productId, String groupId) {
        log.debug("查询已投产设备, productId={}, groupId={}", productId, groupId);

        List<Device> devices = deviceRepository.findByProductId(productId);

        return devices.stream()
                .map(this::convertToVO)
                .toList();
    }

    /**
     * 生成设备编码
     */
    public String generateDeviceCode(String productId) {
        log.debug("生成设备编码, productId={}", productId);

        Product product = productRepository.findById(productId)
                .orElseThrow(() -> new BusinessException(ResultCode.NOT_FOUND, "产品不存在"));

        String timestamp = LocalDateTime.now().format(DEVICE_CODE_FORMAT);
        String prefix = product.getProductCode() != null ? product.getProductCode().toUpperCase() : "DEV";

        // 生成唯一编码：前缀 + 时间戳 + 4位随机数
        int random = (int) (Math.random() * 10000);
        return String.format("%s%s%04d", prefix, timestamp, random);
    }

    /**
     * 生成authKey
     * 格式：ak_ + UUID
     */
    private String generateAuthKey() {
        String uuid = UUID.randomUUID().toString().replace("-", "");
        return "ak_" + uuid;
    }

    /**
     * 批量补充设备AuthKey（针对历史数据）
     */
    @Transactional
    public int batchGenerateAuthKey(List<String> deviceIds) {
        log.info("批量生成设备AuthKey, count={}", deviceIds.size());

        List<String> authKeys = new ArrayList<>();
        for (int i = 0; i < deviceIds.size(); i++) {
            authKeys.add(generateAuthKey());
        }

        deviceRepository.batchUpdateAuthKey(deviceIds, authKeys);
        return deviceIds.size();
    }

    /**
     * 导出设备清单CSV（含 sn，不含密钥材料）
     */
    public String exportDevicesToCsv(String productId) {
        log.info("导出设备CSV, productId={}", productId);

        List<Device> devices = deviceRepository.findByProductId(productId);

        StringBuilder csv = new StringBuilder();
        csv.append("设备ID,设备名称,设备编码,SN,产品ID,状态,设备类型,协议,创建时间\n");

        for (Device device : devices) {
            csv.append(String.format("%s,%s,%s,%s,%s,%s,%s,%s,%s\n",
                    device.getId(),
                    escapeCsv(device.getDeviceName()),
                    escapeCsv(device.getDeviceCode()),
                    escapeCsv(device.getSn()),
                    device.getProductId(),
                    device.getStatus(),
                    device.getDeviceType(),
                    device.getProtocol(),
                    device.getCreatedTime() != null ? device.getCreatedTime().toString() : ""
            ));
        }

        return csv.toString();
    }

    /**
     * 导出烧录包CSV（含敏感密钥材料：rootKey、authKey 私钥）
     * 仅供产线烧录使用，需受控下载。
     */
    public String exportBurnPackageCsv(String productId) {
        log.info("导出烧录包CSV, productId={}", productId);

        List<DeviceSecret> secrets = deviceSecretRepository.findByProductId(productId);

        StringBuilder csv = new StringBuilder();
        csv.append("设备ID,ProductKey,DeviceName,DeviceSecret\n");

        for (DeviceSecret s : secrets) {
            csv.append(String.format("%s,%s,%s,%s\n",
                    s.getDeviceId(),
                    escapeCsv(s.getProductKey()),
                    escapeCsv(s.getDeviceName()),
                    escapeCsv(s.getDeviceSecret())
            ));
        }

        return csv.toString();
    }

    /**
     * 查询产品下设备密钥列表
     */
    public List<DeviceSecretInfoVO> listSecrets(String productId) {
        return deviceSecretRepository.findByProductId(productId).stream()
                .map(DeviceSecretInfoVO::from)
                .toList();
    }

    /**
     * 重置单个设备的 DeviceSecret（密钥泄露后轮转）。
     * 旧密钥立即失效，同步刷新 Golang 验签所用的 Redis 缓存。
     */
    @Transactional(rollbackFor = Exception.class)
    public DeviceSecretInfoVO resetDeviceSecret(String deviceId) {
        DeviceSecret secret = deviceSecretRepository.findByDeviceId(deviceId)
                .orElseThrow(() -> new BusinessException(ResultCode.DEVICE_NOT_FOUND, "设备密钥不存在"));

        String newSecret = deviceKeyService.generateDeviceSecret();
        secret.setDeviceSecret(newSecret);
        deviceSecretRepository.update(secret);

        // 同步刷新 Redis 验签缓存：key = iot:device:secret:{deviceName}&{productKey}
        redis.set(REDIS_DEVICE_SECRET_KEY + secret.getDeviceName() + "&" + secret.getProductKey(), newSecret);

        log.warn("设备密钥已重置, deviceId={}, deviceName={}", deviceId, secret.getDeviceName());
        return DeviceSecretInfoVO.from(secret);
    }

    private String escapeCsv(String value) {
        if (value == null) return "";
        if (value.contains(",") || value.contains("\"") || value.contains("\n")) {
            return "\"" + value.replace("\"", "\"\"") + "\"";
        }
        return value;
    }

    private DeviceVO convertToVO(Device device) {
        DeviceVO vo = new DeviceVO();
        BeanUtils.copyProperties(device, vo);
        if (device.getLastOnlineTime() != null) {
            vo.setLastOnlineTime(device.getLastOnlineTime().toString());
        }
        if (device.getCreatedTime() != null) {
            vo.setCreatedTime(device.getCreatedTime().toString());
        }
        return vo;
    }
}