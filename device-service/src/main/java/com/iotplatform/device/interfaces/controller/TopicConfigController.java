package com.iotplatform.device.interfaces.controller;

import com.iotplatform.device.application.service.TopicConfigService;
import com.iotplatform.device.domain.enums.TopicType;
import com.iotplatform.device.interfaces.dto.request.SyncTopicRequest;
import com.iotplatform.device.interfaces.dto.response.TopicConfigVO;
import com.iotplatform.framework.common.result.Result;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * Topic配置控制器
 */
@Slf4j
@RestController
@RequestMapping("/api/v1")
@RequiredArgsConstructor
public class TopicConfigController {

    private final TopicConfigService topicConfigService;

    /**
     * 获取设备的完整Topic配置（产品模板 + 本地同步状态）
     */
    @GetMapping("/devices/{deviceId}/topic-config")
    public Result<List<TopicConfigVO>> getDeviceTopicConfig(@PathVariable("deviceId") String deviceId) {
        log.info("获取设备Topic配置: deviceId={}", deviceId);
        List<TopicConfigVO> result = topicConfigService.getDeviceTopicConfig(deviceId);
        return Result.success(result);
    }

    /**
     * 获取产品的Topic模板列表
     */
    @GetMapping("/products/{productId}/topic-templates")
    public Result<List<TopicConfigVO>> getProductTopicTemplates(@PathVariable("productId") String productId) {
        log.info("获取产品Topic模板: productId={}", productId);
        List<TopicConfigVO> result = topicConfigService.getProductTopicTemplates(productId);
        return Result.success(result);
    }

    /**
     * 同步产品Topic到设备本地
     */
    @PostMapping("/devices/{deviceId}/sync-topic")
    public Result<List<TopicConfigVO>> syncProductTopics(@PathVariable("deviceId") String deviceId,
                                                         @RequestBody SyncTopicRequest request) {
        log.info("同步产品Topic到设备: deviceId={}, topicTypes={}", deviceId, request.getTopicTypes());
        List<TopicConfigVO> result = topicConfigService.syncProductTopicsToDevice(deviceId, request.getTopicTypes());
        return Result.success(result);
    }

    /**
     * 获取设备本地Topic配置
     */
    @GetMapping("/devices/{deviceId}/local-topic-config")
    public Result<List<TopicConfigVO>> getDeviceLocalTopics(@PathVariable("deviceId") String deviceId) {
        log.info("获取设备本地Topic配置: deviceId={}", deviceId);
        List<TopicConfigVO> result = topicConfigService.getDeviceLocalTopics(deviceId);
        return Result.success(result);
    }
}