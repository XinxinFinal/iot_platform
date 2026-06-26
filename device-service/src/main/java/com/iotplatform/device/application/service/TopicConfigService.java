package com.iotplatform.device.application.service;

import com.iotplatform.device.domain.entity.Device;
import com.iotplatform.device.domain.entity.ProductTopicConfig;
import com.iotplatform.device.domain.entity.VirtualDeviceTopic;
import com.iotplatform.device.domain.enums.TopicType;
import com.iotplatform.device.domain.repository.DeviceRepository;
import com.iotplatform.device.domain.repository.ProductTopicConfigRepository;
import com.iotplatform.device.domain.repository.VirtualDeviceTopicRepository;
import com.iotplatform.device.interfaces.dto.response.TopicConfigVO;
import com.iotplatform.framework.common.exception.BusinessException;
import com.iotplatform.framework.common.result.ResultCode;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

/**
 * Topic配置服务
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class TopicConfigService {

    private final ProductTopicConfigRepository productTopicConfigRepository;
    private final VirtualDeviceTopicRepository virtualDeviceTopicRepository;
    private final DeviceRepository deviceRepository;

    /**
     * 获取产品的Topic模板列表
     * 如果产品没有配置，则使用默认模板
     */
    public List<TopicConfigVO> getProductTopicTemplates(String productId) {
        List<ProductTopicConfig> configs = productTopicConfigRepository.findByProductId(productId);

        // 如果产品没有配置，使用默认模板
        if (configs.isEmpty()) {
            configs = productTopicConfigRepository.findByProductId("DEFAULT");
        }

        return configs.stream()
                .map(c -> {
                    TopicConfigVO vo = new TopicConfigVO();
                    vo.setType(c.getTopicType());
                    vo.setValue(c.getTemplate());
                    vo.setSynced(false);
                    return vo;
                })
                .collect(Collectors.toList());
    }

    /**
     * 获取设备的本地Topic配置
     */
    public List<TopicConfigVO> getDeviceLocalTopics(String deviceId) {
        List<VirtualDeviceTopic> topics = virtualDeviceTopicRepository.findByDeviceId(deviceId);
        return topics.stream()
                .map(t -> {
                    TopicConfigVO vo = new TopicConfigVO();
                    vo.setType(t.getTopicType());
                    vo.setValue(t.getTopicValue());
                    vo.setSynced(true);
                    return vo;
                })
                .collect(Collectors.toList());
    }

    /**
     * 同步产品Topic到设备本地
     */
    @Transactional
    public List<TopicConfigVO> syncProductTopicsToDevice(String deviceId, List<TopicType> topicTypes) {
        log.info("同步Topic到设备: deviceId={}, topicTypes={}", deviceId, topicTypes);

        // 1. 获取设备信息
        Device device = deviceRepository.findById(deviceId)
                .orElseThrow(() -> new BusinessException(ResultCode.NOT_FOUND, "设备不存在"));

        String productId = device.getProductId();

        // 2. 获取产品Topic模板
        List<ProductTopicConfig> productConfigs = productTopicConfigRepository.findByProductId(productId);

        // 如果产品没有配置，使用默认模板
        if (productConfigs.isEmpty()) {
            productConfigs = productTopicConfigRepository.findByProductId("DEFAULT");
        }

        // 3. 构建deviceId替换后的Topic列表
        List<VirtualDeviceTopic> topicsToSave = new ArrayList<>();
        List<TopicConfigVO> result = new ArrayList<>();

        for (TopicType topicType : topicTypes) {
            ProductTopicConfig productConfig = productConfigs.stream()
                    .filter(c -> c.getTopicType() == topicType)
                    .findFirst()
                    .orElse(null);

            if (productConfig != null) {
                // 替换 {deviceId} 为实际值
                String topicValue = productConfig.getTemplate().replace("{deviceId}", deviceId);

                VirtualDeviceTopic topic = new VirtualDeviceTopic();
                topic.setDeviceId(deviceId);
                topic.setProductId(productId);
                topic.setTopicType(topicType);
                topic.setTopicValue(topicValue);
                topicsToSave.add(topic);

                TopicConfigVO vo = new TopicConfigVO();
                vo.setType(topicType);
                vo.setValue(topicValue);
                vo.setSynced(true);
                result.add(vo);

                log.info("Topic同步: type={}, value={}", topicType, topicValue);
            }
        }

        // 4. 保存到数据库
        virtualDeviceTopicRepository.saveBatch(topicsToSave);

        return result;
    }

    /**
     * 获取设备的完整Topic配置（产品模板 + 本地已同步）
     */
    public List<TopicConfigVO> getDeviceTopicConfig(String deviceId) {
        Device device = deviceRepository.findById(deviceId)
                .orElseThrow(() -> new BusinessException(ResultCode.NOT_FOUND, "设备不存在"));

        String productId = device.getProductId();

        // 获取产品模板
        List<ProductTopicConfig> productConfigs = productTopicConfigRepository.findByProductId(productId);

        // 如果产品没有配置，使用默认模板
        if (productConfigs.isEmpty()) {
            productConfigs = productTopicConfigRepository.findByProductId("DEFAULT");
        }

        // 获取本地配置
        List<VirtualDeviceTopic> localConfigs = virtualDeviceTopicRepository.findByDeviceId(deviceId);

        // 合并结果
        List<TopicConfigVO> result = new ArrayList<>();
        for (ProductTopicConfig pc : productConfigs) {
            TopicConfigVO vo = new TopicConfigVO();
            vo.setType(pc.getTopicType());
            vo.setValue(pc.getTemplate()); // 产品模板展示用
            // 检查是否已同步
            boolean synced = localConfigs.stream()
                    .anyMatch(lc -> lc.getTopicType() == pc.getTopicType());
            vo.setSynced(synced);
            result.add(vo);
        }

        return result;
    }
}