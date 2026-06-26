package com.iotplatform.virtualdevice.application.service;

import com.iotplatform.virtualdevice.application.client.DeviceServiceClient;
import com.iotplatform.virtualdevice.domain.entity.VirtualDeviceInstance;
import com.iotplatform.virtualdevice.infrastructure.protocol.DeviceProtocolAdapter;
import com.iotplatform.virtualdevice.infrastructure.protocol.DeviceProtocolAdapter.AttrReportData;
import com.iotplatform.virtualdevice.infrastructure.protocol.Command;
import com.iotplatform.virtualdevice.infrastructure.protocol.CommandCallback;
import com.iotplatform.virtualdevice.infrastructure.protocol.CoapAdapter;
import com.iotplatform.virtualdevice.infrastructure.protocol.HttpAdapter;
import com.iotplatform.virtualdevice.infrastructure.protocol.MqttAdapter;
import com.iotplatform.virtualdevice.infrastructure.protocol.ModbusAdapter;
import com.iotplatform.virtualdevice.infrastructure.protocol.ShadowState;
import com.iotplatform.virtualdevice.interfaces.dto.ThingModelDTO;
import com.iotplatform.virtualdevice.interfaces.dto.VirtualDeviceConfigDTO;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

/**
 * 虚拟设备管理器
 * 负责虚拟设备的生命周期管理和数据模拟
 */
@Slf4j
@Service
public class VirtualDeviceManager {

    @Value("${device-service.url:http://localhost:8084}")
    private String deviceServiceUrl;

    /** 调试用户ID（内置调试用户） */
    @Value("${device.debug-user.id:7582938402834351}")
    private Long debugUserId;

    private final Map<String, VirtualDeviceInstance> virtualDevices = new ConcurrentHashMap<>();

    private final DataSimulator dataSimulator;
    private final CoapAdapter coapAdapter;
    private final HttpAdapter httpAdapter;
    private final ModbusAdapter modbusAdapter;
    private final VirtualDeviceStatusSyncService statusSyncService;

    public VirtualDeviceManager(DataSimulator dataSimulator, CoapAdapter coapAdapter,
                               HttpAdapter httpAdapter, ModbusAdapter modbusAdapter,
                               VirtualDeviceStatusSyncService statusSyncService) {
        this.dataSimulator = dataSimulator;
        this.coapAdapter = coapAdapter;
        this.httpAdapter = httpAdapter;
        this.modbusAdapter = modbusAdapter;
        this.statusSyncService = statusSyncService;
    }

    /**
     * 启动虚拟设备模拟（调试模式）
     * 流程: 获取AuthKey → 获取配网Token → 设备激活 → 获取MQTT凭证 → 连接
     */
    public void startSimulation(String deviceId) {
        log.info("启动虚拟设备模拟(调试模式): deviceId={}", deviceId);

        // 1. 从 device-service 获取虚拟设备配置
        RestTemplate restTemplate = new RestTemplate();
        DeviceServiceClient client = new DeviceServiceClient(restTemplate);
        VirtualDeviceConfigDTO config = client.getVirtualDeviceConfig(deviceId, deviceServiceUrl);

        // 2. 获取设备AuthKey
        log.info("获取设备AuthKey, deviceId={}", deviceId);
        String authKey = client.getAuthKey(deviceId, deviceServiceUrl);
        if (authKey == null || authKey.isEmpty()) {
            throw new RuntimeException("设备AuthKey不存在，请先配置设备的AuthKey");
        }
        log.info("获取AuthKey成功, deviceId={}", deviceId);

        // 3. 获取配网Token（使用调试用户ID）
        log.info("获取配网Token, deviceId={}, debugUserId={}", deviceId, debugUserId);
        var tokenResponse = client.getProvisionToken(deviceId, debugUserId, deviceServiceUrl);
        log.info("配网Token获取成功, token={}", tokenResponse.getToken());

        // 4. 设备激活（authKey + token + sign + timestamp）
        long timestamp = System.currentTimeMillis();
        log.info("设备激活, deviceId={}, authKey={}, token={}, timestamp={}",
                deviceId, authKey, tokenResponse.getToken(), timestamp);
        var credentials = client.activate(deviceId, authKey, tokenResponse.getToken(), tokenResponse.getSign(), timestamp, deviceServiceUrl);
        log.info("设备激活成功, credentialsId={}, mqttHost={}:{}",
                credentials.getCredentialsId(),
                credentials.getMqtt().getHost(),
                credentials.getMqtt().getPort());

        // 5. 从 device-service 获取产品物模型
        List<ThingModelDTO> thingModels = client.getThingModels(config.getProductId(), deviceServiceUrl);

        // 6. 创建运行实例
        VirtualDeviceInstance instance = new VirtualDeviceInstance();
        instance.setDeviceId(deviceId);
        instance.setDeviceCode(config.getDeviceCode());
        instance.setProductId(config.getProductId());
        instance.setTenantId(config.getTenantId());
        instance.setProtocol(config.getProtocol());
        instance.setHost(credentials.getMqtt().getHost());
        instance.setPort(credentials.getMqtt().getPort());
        instance.setIntervalMs(config.getIntervalMs() != null ? config.getIntervalMs() : 5000L);
        instance.setStrategy(config.getStrategy() != null ? config.getStrategy() : "RANDOM");
        instance.setConfigJson(config.getConfigJson());
        instance.setThingModels(thingModels);
        instance.setCreatedTime(LocalDateTime.now());
        instance.setStatus("OFFLINE");
        instance.setIsRunning(false);
        // 凭证信息
        instance.setCredentialsId(credentials.getCredentialsId());
        instance.setMqttUsername(credentials.getMqtt().getUsername());
        instance.setMqttPassword(credentials.getMqtt().getPassword());
        instance.setMqttClientId(credentials.getMqtt().getClientId());
        if (credentials.getTopics() != null) {
            instance.setPropertyUpTopic(credentials.getTopics().getPropertyUp());
            instance.setPropertyDownTopic(credentials.getTopics().getPropertyDown());
        }

        // 7. 创建协议适配器
        DeviceProtocolAdapter adapter = createAdapter(instance);
        instance.setAdapter(adapter);

        // 8. 连接
        adapter.connect();

        // 9. 订阅命令
        adapter.onCommand(new Command(), new CommandCallback() {
            @Override
            public void onSuccess(String message) {
                log.info("命令执行成功: deviceId={}, message={}", deviceId, message);
            }

            @Override
            public void onFailure(String error) {
                log.error("命令执行失败: deviceId={}, error={}", deviceId, error);
            }
        });

        // 10. 更新状态
        instance.setStatus("ONLINE");
        instance.setIsRunning(true);
        instance.setConnectedAt(LocalDateTime.now());

        // 11. 存入内存
        virtualDevices.put(deviceId, instance);

        // 12. 同步状态到 device-service
        statusSyncService.reportStatus(instance);

        log.info("虚拟设备启动成功: deviceId={}, protocol={}, mqtt={}:{}",
                deviceId, config.getProtocol(), instance.getHost(), instance.getPort());
    }

    /**
     * 停止虚拟设备模拟
     */
    public void stopSimulation(String deviceId) {
        log.info("停止虚拟设备模拟: deviceId={}", deviceId);

        VirtualDeviceInstance instance = virtualDevices.get(deviceId);
        if (instance == null) {
            throw new RuntimeException("虚拟设备不存在: " + deviceId);
        }

        DeviceProtocolAdapter adapter = instance.getAdapter();
        if (adapter != null) {
            adapter.disconnect();
        }

        instance.setStatus("OFFLINE");
        instance.setIsRunning(false);

        // 同步状态到 device-service
        statusSyncService.reportStatus(instance);

        log.info("虚拟设备停止: deviceId={}", deviceId);
    }

    /**
     * 删除虚拟设备
     */
    public void deleteSimulation(String deviceId) {
        VirtualDeviceInstance instance = virtualDevices.get(deviceId);
        stopSimulation(deviceId);
        virtualDevices.remove(deviceId);

        // 从 device-service 移除状态
        if (instance != null) {
            instance.setStatus("OFFLINE");
            instance.setIsRunning(false);
            statusSyncService.reportStatus(instance);
        }

        log.info("虚拟设备删除: deviceId={}", deviceId);
    }

    /**
     * 获取虚拟设备运行实例
     */
    public VirtualDeviceInstance getInstance(String deviceId) {
        return virtualDevices.get(deviceId);
    }

    /**
     * 获取所有虚拟设备实例
     */
    public List<VirtualDeviceInstance> listInstances() {
        return virtualDevices.values().stream().toList();
    }

    /**
     * 定时上报数据
     */
    @Scheduled(fixedRate = 5000)
    public void scheduledReport() {
        for (VirtualDeviceInstance instance : virtualDevices.values()) {
            if (Boolean.TRUE.equals(instance.getIsRunning())) {
                try {
                    DeviceProtocolAdapter adapter = instance.getAdapter();
                    if (adapter != null && adapter.isConnected()) {
                        // 生成模拟数据
                        List<AttrReportData> attrList = dataSimulator.generateAttrData(instance);
                        if (!attrList.isEmpty()) {
                            adapter.reportAttrBatch(attrList);
                            instance.setLastReportAt(LocalDateTime.now());

                            // 构建属性值 Map 并同步到 device-service
                            Map<String, Object> properties = new java.util.HashMap<>();
                            for (AttrReportData attr : attrList) {
                                properties.put(attr.getIdentifier(), attr.getValue());
                            }
                            statusSyncService.reportProperties(instance, properties);
                        }
                    }
                } catch (Exception e) {
                    log.error("定时上报数据失败: deviceId={}, error={}", instance.getDeviceId(), e.getMessage());
                }
            }
        }
    }

    /**
     * 根据协议创建适配器
     */
    private DeviceProtocolAdapter createAdapter(VirtualDeviceInstance instance) {
        String protocol = instance.getProtocol().toUpperCase();
        if ("MQTT".equals(protocol)) {
            MqttAdapter adapter = new MqttAdapter(instance.getHost(), instance.getPort(), instance.getDeviceId());
            return adapter;
        } else if ("COAP".equals(protocol)) {
            return coapAdapter;
        } else if ("HTTP".equals(protocol)) {
            return httpAdapter;
        } else if ("MODBUS".equals(protocol)) {
            return modbusAdapter;
        } else {
            throw new RuntimeException("不支持的协议: " + protocol);
        }
    }
    /**
     20260511-20260515
     上周计划及本周完成情况
     1.完成OTA升级改造流程设计方案（100%）
     2.对其他项目升级swagger3注解（100%）
     3.完善OTA强制升级流程(100%)
     4.完善规则引擎表达式Demo,还未整合framework(100%)
     5.整理交接相关的信息
     下周计划
     处理工作交接
     */
}