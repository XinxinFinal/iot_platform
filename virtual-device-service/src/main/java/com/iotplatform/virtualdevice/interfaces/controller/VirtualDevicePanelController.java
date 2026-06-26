package com.iotplatform.virtualdevice.interfaces.controller;

import com.iotplatform.virtualdevice.application.client.DeviceServiceClient;
import com.iotplatform.virtualdevice.application.service.VirtualDeviceManager;
import com.iotplatform.virtualdevice.application.service.VirtualDeviceStatusSyncService;
import com.iotplatform.virtualdevice.domain.entity.VirtualDeviceInstance;
import com.iotplatform.virtualdevice.interfaces.dto.ThingModelDTO;
import com.iotplatform.virtualdevice.interfaces.dto.VirtualDevicePanelVO;
import com.iotplatform.framework.common.result.Result;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.client.RestTemplate;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * 虚拟设备面板控制器
 * 提供前端物模型面板渲染数据
 */
@Slf4j
@RestController
@RequestMapping("/api/v1/virtual-devices")
@RequiredArgsConstructor
public class VirtualDevicePanelController {

    private final VirtualDeviceManager virtualDeviceManager;
    private final VirtualDeviceStatusSyncService statusSyncService;

    @Value("${device-service.url:http://localhost:8084}")
    private String deviceServiceUrl;

    /**
     * 获取虚拟设备面板数据
     */
    @GetMapping("/{deviceId}/panel-data")
    public Result<VirtualDevicePanelVO> getPanelData(@PathVariable("deviceId") String deviceId) {
        log.debug("获取虚拟设备面板数据: deviceId={}", deviceId);

        VirtualDeviceInstance instance = virtualDeviceManager.getInstance(deviceId);
        if (instance == null) {
            return Result.success(null);
        }

        VirtualDevicePanelVO vo = buildPanelVO(instance);
        return Result.success(vo);
    }

    /**
     * 构建面板VO
     */
    private VirtualDevicePanelVO buildPanelVO(VirtualDeviceInstance instance) {
        VirtualDevicePanelVO vo = new VirtualDevicePanelVO();
        vo.setDeviceId(instance.getDeviceId());
        vo.setDeviceCode(instance.getDeviceCode());
        vo.setProductId(instance.getProductId());
        vo.setProtocol(instance.getProtocol());
        vo.setStatus(instance.getStatus());
        vo.setIsRunning(instance.getIsRunning());
        vo.setReportMode(instance.getReportMode() != null ? instance.getReportMode() : "AUTO");
        vo.setReportIntervalSeconds(instance.getReportIntervalSeconds() != null ? instance.getReportIntervalSeconds() : 5);

        // 从远程获取当前属性值
        Map<String, Object> remoteStatus = statusSyncService.getRemoteStatus(instance.getDeviceId());
        if (remoteStatus != null && remoteStatus.get("properties") != null) {
            @SuppressWarnings("unchecked")
            Map<String, Object> properties = (Map<String, Object>) remoteStatus.get("properties");
            vo.setCurrentValues(properties);
        } else {
            vo.setCurrentValues(new HashMap<>());
        }

        // 分类物模型：实例尚未通过 MQTT 收到物模型推送时（thingModels 为空），
        // 回退到 device-service 拉取产品级物模型定义，保证下发/展示面板有数据
        List<ThingModelDTO> thingModels = instance.getThingModels();
        if (thingModels == null || thingModels.isEmpty()) {
            // 实例可能未存全 productId（旧实例），缺失时用 deviceId 反查配置补出 productId
            String productId = instance.getProductId();
            try {
                DeviceServiceClient client = new DeviceServiceClient(new RestTemplate());
                if (productId == null || productId.isEmpty()) {
                    var config = client.getVirtualDeviceConfig(instance.getDeviceId(), deviceServiceUrl);
                    productId = config == null ? null : config.getProductId();
                    if (productId != null) {
                        vo.setProductId(productId);
                    }
                }
                if (productId != null && !productId.isEmpty()) {
                    thingModels = client.getThingModels(productId, deviceServiceUrl);
                    log.info("实例无物模型，已从 device-service 回退加载: productId={}, count={}",
                            productId, thingModels == null ? 0 : thingModels.size());
                }
            } catch (Exception e) {
                log.warn("回退加载产品物模型失败, deviceId={}, error={}", instance.getDeviceId(), e.getMessage());
            }
        }
        if (thingModels == null) {
            thingModels = new ArrayList<>();
        }

        // 属性
        List<VirtualDevicePanelVO.PropertyVO> properties = thingModels.stream()
                .filter(tm -> "PROPERTY".equals(tm.getType()))
                .map(this::convertToPropertyVO)
                .collect(Collectors.toList());
        vo.setProperties(properties);

        // 服务
        List<VirtualDevicePanelVO.ServiceVO> services = thingModels.stream()
                .filter(tm -> "SERVICE".equals(tm.getType()))
                .map(this::convertToServiceVO)
                .collect(Collectors.toList());
        vo.setServices(services);

        // 事件
        List<VirtualDevicePanelVO.EventVO> events = thingModels.stream()
                .filter(tm -> "EVENT".equals(tm.getType()))
                .map(this::convertToEventVO)
                .collect(Collectors.toList());
        vo.setEvents(events);

        return vo;
    }

    private VirtualDevicePanelVO.PropertyVO convertToPropertyVO(ThingModelDTO tm) {
        VirtualDevicePanelVO.PropertyVO vo = new VirtualDevicePanelVO.PropertyVO();
        vo.setId(tm.getId());
        vo.setIdentifier(tm.getIdentifier());
        vo.setName(tm.getName());
        vo.setDataType(tm.getDataType());
        vo.setUnit(tm.getUnit());
        vo.setMin(tm.getMin());
        vo.setMax(tm.getMax());
        vo.setStep(tm.getStep());
        vo.setDefaultValue(tm.getDefaultValue());
        vo.setDataTransferType(tm.getDataTransferType());
        vo.setEnumValues(tm.getEnumValues());
        return vo;
    }

    private VirtualDevicePanelVO.ServiceVO convertToServiceVO(ThingModelDTO tm) {
        VirtualDevicePanelVO.ServiceVO vo = new VirtualDevicePanelVO.ServiceVO();
        vo.setId(tm.getId());
        vo.setIdentifier(tm.getIdentifier());
        vo.setName(tm.getName());
        vo.setDescription(tm.getDescription());
        // 服务参数暂不展开
        vo.setInputParams(new ArrayList<>());
        vo.setOutputParams(new ArrayList<>());
        return vo;
    }

    private VirtualDevicePanelVO.EventVO convertToEventVO(ThingModelDTO tm) {
        VirtualDevicePanelVO.EventVO vo = new VirtualDevicePanelVO.EventVO();
        vo.setId(tm.getId());
        vo.setIdentifier(tm.getIdentifier());
        vo.setName(tm.getName());
        vo.setType(tm.getType());
        vo.setDescription(tm.getDescription());
        return vo;
    }
}
