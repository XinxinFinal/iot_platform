package com.iotplatform.virtualdevice.application.service;

import com.iotplatform.framework.common.exception.BusinessException;
import com.iotplatform.framework.common.message.IoTMessage;
import com.iotplatform.framework.common.message.IoTMessageMethod;
import com.iotplatform.framework.common.message.PropertyPostParams;
import com.iotplatform.framework.common.util.JsonUtils;
import com.iotplatform.framework.redis.RedisTemplateHelper;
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
import com.iotplatform.virtualdevice.infrastructure.protocol.ThingModelCallback;
import com.iotplatform.virtualdevice.interfaces.dto.ConnectParamsVO;
import com.iotplatform.virtualdevice.interfaces.dto.SendCommandRequest;
import com.iotplatform.virtualdevice.interfaces.dto.ThingModelDTO;
import com.iotplatform.virtualdevice.interfaces.dto.VirtualDeviceConfigDTO;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.TimeUnit;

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

    /** Redis中存储虚拟设备实例的前缀 */
    private static final String REDIS_KEY_VIRTUAL_DEVICE = "virtual:device:";

    /** Redis中存储活跃设备ID集合的Key */
    private static final String REDIS_KEY_ACTIVE_DEVICES = "virtual:active:devices";

    /** 虚拟设备实例过期时间（天） */
    @Value("${virtual.device.ttl:7}")
    private Integer deviceTtlDays;

    private final DataSimulator dataSimulator;
    private final CoapAdapter coapAdapter;
    private final HttpAdapter httpAdapter;
    private final ModbusAdapter modbusAdapter;
    private final VirtualDeviceStatusSyncService statusSyncService;
    private final RedisTemplateHelper redis;
    private final DeviceMessageRecorder messageRecorder;

    /** 进程内活动连接注册表（adapter 不可序列化，不能存入 Redis） */
    private final Map<String, DeviceProtocolAdapter> activeAdapters = new ConcurrentHashMap<>();

    /** RestTemplate 复用，避免每次请求新建 */
    private final RestTemplate restTemplate = new RestTemplate();

    public VirtualDeviceManager(DataSimulator dataSimulator, CoapAdapter coapAdapter,
                               HttpAdapter httpAdapter, ModbusAdapter modbusAdapter,
                               VirtualDeviceStatusSyncService statusSyncService,
                               RedisTemplateHelper redis, DeviceMessageRecorder messageRecorder) {
        this.dataSimulator = dataSimulator;
        this.coapAdapter = coapAdapter;
        this.httpAdapter = httpAdapter;
        this.modbusAdapter = modbusAdapter;
        this.statusSyncService = statusSyncService;
        this.redis = redis;
        this.messageRecorder = messageRecorder;
    }

    /**
     * 获取虚拟设备实例（从Redis）
     */
    public VirtualDeviceInstance getInstance(String deviceId) {
        String key = REDIS_KEY_VIRTUAL_DEVICE + deviceId;
        try {
            return redis.getObject(key, VirtualDeviceInstance.class);
        } catch (Exception e) {
            log.error("获取虚拟设备实例失败, deviceId={}, error={}", deviceId, e.getMessage());
            // 删除损坏的实例
            redis.delete(key);
            redis.setRemove(REDIS_KEY_ACTIVE_DEVICES, deviceId);
            return null;
        }
    }

    /**
     * 保存虚拟设备实例（到Redis）
     */
    public void saveInstance(String deviceId, VirtualDeviceInstance instance) {
        String key = REDIS_KEY_VIRTUAL_DEVICE + deviceId;
        redis.setObject(key, instance, deviceTtlDays, TimeUnit.DAYS);
        // 将设备ID添加到活跃设备集合
        redis.setAdd(REDIS_KEY_ACTIVE_DEVICES, deviceId);
    }

    /**
     * 删除虚拟设备实例（从Redis）
     */
    public void deleteInstance(String deviceId) {
        String key = REDIS_KEY_VIRTUAL_DEVICE + deviceId;
        redis.delete(key);
        // 从活跃设备集合中移除
        redis.setRemove(REDIS_KEY_ACTIVE_DEVICES, deviceId);
    }

    /**
     * 获取所有虚拟设备实例（从Redis）
     */
    public List<VirtualDeviceInstance> listInstances() {
        List<VirtualDeviceInstance> instances = new ArrayList<>();
        // 从活跃设备集合中获取所有设备ID
        Set<String> deviceIds = redis.setMembers(REDIS_KEY_ACTIVE_DEVICES);
        if (deviceIds != null) {
            for (String deviceId : deviceIds) {
                VirtualDeviceInstance instance = getInstance(deviceId);
                if (instance != null) {
                    instances.add(instance);
                }
            }
        }
        return instances;
    }

    /**
     * 启动虚拟设备模拟（调试模式）
     * 流程: 获取AuthKey → 使用传入的配网Token激活 → 获取MQTT凭证 → 连接
     * 注意：如果该设备已经在VirtualDeviceInstance中存储了凭证，则直接连接，不重新激活
     *
     * @param deviceId 设备ID
     * @param token 配网Token（由前端传入，不再内部生成）
     * @param sign 签名（由前端传入）
     */
    public void startSimulation(String deviceId, String token, String sign) {
        log.info("启动虚拟设备模拟(调试模式): deviceId={}, token={}", deviceId, token);

        // 1. 获取已有的虚拟设备实例
        VirtualDeviceInstance instance = getInstance(deviceId);
        if (instance == null) {
            throw new BusinessException("虚拟设备实例不存在，请先执行设备激活: " + deviceId);
        }

        // 1.1 连接前重新拉取最新三要素，校正可能已被重置的 DeviceSecret（避免用陈旧快照连接失败）
        applyLatestSecret(instance);

        // 2. 先从数据库获取本地Topic配置并填充到当前实例（廉价校验，fail-fast，避免连接泄漏）
        syncTopicConfigToInstance(instance);

        // 3. 创建或复用协议适配器（进程内注册表管理，adapter 不存 Redis）
        //    三要素(阿里鉴权) > 旧凭证(兼容)
        DeviceProtocolAdapter adapter = activeAdapters.computeIfAbsent(deviceId, id -> {
            log.info("创建协议适配器: deviceId={}, protocol={}, mqtt={}:{}",
                    id, instance.getProtocol(), instance.getHost(), instance.getPort());
            if (instance.getProductKey() != null && !instance.getProductKey().isEmpty()) {
                return MqttAdapter.fromInstanceAlibaba(instance);
            }
            return MqttAdapter.fromInstance(instance);
        });

        // 4. 连接MQTT（失败则清理坏 adapter，避免下次复用死连接，并如实上抛）
        try {
            adapter.connect();
        } catch (Exception e) {
            activeAdapters.remove(deviceId);
            instance.setStatus("OFFLINE");
            instance.setIsRunning(false);
            saveInstance(deviceId, instance);
            log.error("虚拟设备连接失败: deviceId={}, error={}", deviceId, e.getMessage());
            throw new BusinessException("设备连接失败（鉴权未通过或 Broker 不可达）: " + e.getMessage());
        }

        // 5. 订阅命令下发Topic（此时 instance 已包含最新 Topic 配置）
        subscribeTopics(adapter, instance);

        // 6. 更新状态并保存（一次性保存，含Topic配置）
        instance.setStatus("ONLINE");
        instance.setIsRunning(true);
        instance.setConnectedAt(LocalDateTime.now());
        saveInstance(deviceId, instance);

        // 7. 同步状态到 device-service
        statusSyncService.reportStatus(instance);

        log.info("虚拟设备启动成功: deviceId={}, protocol={}", deviceId, instance.getProtocol());
    }

    /**
     * 停止虚拟设备模拟
     */
    public void stopSimulation(String deviceId) {
        log.info("停止虚拟设备模拟: deviceId={}", deviceId);

        DeviceProtocolAdapter adapter = activeAdapters.remove(deviceId);
        if (adapter != null) {
            adapter.disconnect();
        }

        VirtualDeviceInstance instance = getInstance(deviceId);
        if (instance == null) {
            // 幂等：Redis 实例已不存在（TTL 过期或服务重启），视为已停止，
            // 仅回写 device-service 为 OFFLINE 以纠正残留的 ONLINE 状态。
            log.warn("虚拟设备实例不存在，按已停止处理并纠正远端状态: deviceId={}", deviceId);
            redis.setRemove(REDIS_KEY_ACTIVE_DEVICES, deviceId);
            VirtualDeviceInstance offline = new VirtualDeviceInstance();
            offline.setDeviceId(deviceId);
            offline.setStatus("OFFLINE");
            offline.setIsRunning(false);
            statusSyncService.reportStatus(offline);
            return;
        }

        instance.setStatus("OFFLINE");
        instance.setIsRunning(false);
        saveInstance(deviceId, instance);

        // 同步状态到 device-service
        statusSyncService.reportStatus(instance);

        log.info("虚拟设备停止: deviceId={}", deviceId);
    }

    /**
     * 刷新设备密钥（密钥在生产端被重置后调用）。
     * 重新拉取最新三要素覆盖实例；若设备在线则断开并用新密钥重连，保证 MQTT 鉴权一致。
     *
     * @return 面向用户的状态提示
     */
    public String refreshSecret(String deviceId) {
        log.info("刷新虚拟设备密钥: deviceId={}", deviceId);

        VirtualDeviceInstance instance = getInstance(deviceId);
        if (instance == null) {
            // 未激活的设备没有缓存的旧密钥，无需刷新；下次激活/启动会自动拉取最新密钥
            log.info("虚拟设备未激活，无需刷新密钥: deviceId={}", deviceId);
            return "设备未激活，下次激活将自动使用最新密钥";
        }

        applyLatestSecret(instance);

        // 在线则用新密钥重连
        boolean online = Boolean.TRUE.equals(instance.getIsRunning());
        if (online) {
            DeviceProtocolAdapter old = activeAdapters.remove(deviceId);
            if (old != null) {
                old.disconnect();
            }
            DeviceProtocolAdapter adapter = (instance.getProductKey() != null && !instance.getProductKey().isEmpty())
                    ? MqttAdapter.fromInstanceAlibaba(instance)
                    : MqttAdapter.fromInstance(instance);
            activeAdapters.put(deviceId, adapter);
            adapter.connect();
            subscribeTopics(adapter, instance);
            instance.setConnectedAt(LocalDateTime.now());
        }

        saveInstance(deviceId, instance);
        log.info("虚拟设备密钥刷新完成: deviceId={}, reconnected={}", deviceId, online);
        return online ? "已使用最新密钥重连" : "密钥已刷新（设备当前离线）";
    }

    /**
     * 计算 MQTT 鉴权参数预览（模拟设备用三要素本地派生 username/clientId/password）。
     * 需设备已读取身份（实例存在）。
     */
    public ConnectParamsVO buildConnectParams(String deviceId) {
        VirtualDeviceInstance instance = getInstance(deviceId);
        if (instance == null) {
            throw new BusinessException("虚拟设备实例不存在，请先读取设备身份: " + deviceId);
        }
        if (instance.getProductKey() == null || instance.getDeviceSecret() == null) {
            throw new BusinessException("设备三要素不完整，请重新读取设备身份: " + deviceId);
        }

        MqttAdapter.AlibabaParams p = MqttAdapter.buildAlibabaParams(instance);

        ConnectParamsVO vo = new ConnectParamsVO();
        vo.setProductKey(instance.getProductKey());
        vo.setDeviceName(instance.getDeviceName());
        vo.setDeviceSecretMasked(maskSecret(instance.getDeviceSecret()));
        vo.setUsername(p.username);
        vo.setClientId(p.clientId);
        vo.setPassword(p.password);
        vo.setSecuremode("3");
        vo.setSignMethod("hmacsha256");
        vo.setHost(instance.getHost());
        vo.setPort(instance.getPort());
        vo.setPropertyUpTopic(instance.getPropertyUpTopic());
        vo.setCommandDownTopic(instance.getCommandDownTopic());
        return vo;
    }

    /**
     * DeviceSecret 脱敏：仅保留后4位
     */
    private String maskSecret(String secret) {
        if (secret == null || secret.isEmpty()) {
            return "";
        }
        if (secret.length() <= 4) {
            return "****";
        }
        return "****" + secret.substring(secret.length() - 4);
    }

    /**
     * 从 device-service 重新拉取最新三要素并覆盖到实例（不落库连接，仅更新密钥相关字段）。
     */
    private void applyLatestSecret(VirtualDeviceInstance instance) {
        String url = String.format("%s/api/v1/devices/%s/secret", deviceServiceUrl, instance.getDeviceId());
        try {
            @SuppressWarnings("unchecked")
            Map<String, Object> response = restTemplate.getForObject(url, Map.class);
            if (response == null || !"200".equals(String.valueOf(response.get("code")))) {
                throw new BusinessException("获取设备密钥失败: " + response);
            }
            @SuppressWarnings("unchecked")
            Map<String, Object> data = (Map<String, Object>) response.get("data");
            instance.setProductKey(String.valueOf(data.get("productKey")));
            instance.setDeviceName(String.valueOf(data.get("deviceName")));
            instance.setDeviceSecret(String.valueOf(data.get("deviceSecret")));
            if (data.get("brokerHost") != null) {
                instance.setHost(String.valueOf(data.get("brokerHost")));
            }
            if (data.get("brokerPort") != null) {
                instance.setPort(Integer.parseInt(String.valueOf(data.get("brokerPort"))));
            }
        } catch (BusinessException e) {
            throw e;
        } catch (Exception e) {
            log.error("拉取最新密钥失败, deviceId={}, error={}", instance.getDeviceId(), e.getMessage());
            throw new BusinessException("拉取最新密钥失败: " + e.getMessage());
        }
    }

    /**
     * 切换设备上报模式（AUTO 自动定时 / MANUAL 仅手动触发）
     */
    public void setReportMode(String deviceId, String mode, Integer intervalSeconds) {
        VirtualDeviceInstance instance = getInstance(deviceId);
        if (instance == null) {
            throw new BusinessException("虚拟设备实例不存在: " + deviceId);
        }
        instance.setReportMode(mode);
        if (intervalSeconds != null && intervalSeconds > 0) {
            instance.setReportIntervalSeconds(intervalSeconds);
        }
        saveInstance(deviceId, instance);
        log.info("设备上报模式已切换: deviceId={}, mode={}, interval={}s", deviceId, mode,
                instance.getReportIntervalSeconds());
    }

    /**
     * 手动批量上报属性（一次性，不走自动循环）
     */
    public String batchReportAttrs(String deviceId, Map<String, Object> properties) {
        VirtualDeviceInstance instance = getInstance(deviceId);
        if (instance == null) {
            throw new BusinessException("虚拟设备实例不存在: " + deviceId);
        }
        DeviceProtocolAdapter adapter = activeAdapters.get(deviceId);
        if (adapter == null || !adapter.isConnected()) {
            throw new BusinessException("设备未在线，无法上报");
        }

        List<DeviceProtocolAdapter.AttrReportData> attrList = new ArrayList<>();
        for (Map.Entry<String, Object> entry : properties.entrySet()) {
            attrList.add(new DeviceProtocolAdapter.AttrReportData(entry.getKey(), entry.getValue(), "GOOD"));
        }

        String payload = adapter.reportAttrBatch(attrList);
        instance.setLastReportAt(LocalDateTime.now());
        saveInstance(deviceId, instance);

        // 同步属性值到 device-service
        statusSyncService.reportProperties(instance, properties);

        // 记日志
        if (payload != null) {
            messageRecorder.record(deviceId, DeviceMessageRecorder.DIRECTION_UP,
                    instance.getPropertyUpTopic(), IoTMessageMethod.PROPERTY_POST, payload);
        }
        return payload;
    }

    /**
     * 手动下发指令（调试用）
     * 平台侧模拟下发：将指令发布到设备订阅的下行Topic，设备回环接收后由订阅回调记入消息日志。
     *
     * @return 实际下发的完整报文(IoTMessage JSON)
     */
    public String sendDownlink(String deviceId, SendCommandRequest request) {
        VirtualDeviceInstance instance = getInstance(deviceId);
        if (instance == null) {
            throw new BusinessException("虚拟设备实例不存在: " + deviceId);
        }
        DeviceProtocolAdapter adapter = activeAdapters.get(deviceId);
        if (adapter == null || !adapter.isConnected()) {
            throw new BusinessException("虚拟设备未运行，请先启动设备后再下发");
        }

        String identifier = request.getIdentifier();
        if (identifier == null || identifier.isEmpty()) {
            throw new BusinessException("物模型标识符不能为空");
        }

        String type = request.getType();
        String topic;
        String payload;
        Map<String, Object> downProperties = null;
        if ("PROPERTY".equalsIgnoreCase(type)) {
            topic = instance.getPropertyDownTopic();
            if (topic == null || topic.isEmpty()) {
                throw new BusinessException("属性下发Topic未配置");
            }
            Map<String, Object> properties = new LinkedHashMap<>();
            properties.put(identifier, request.getValue());
            downProperties = properties;
            IoTMessage<PropertyPostParams> message =
                    IoTMessage.request(IoTMessageMethod.PROPERTY_SET, PropertyPostParams.of(properties));
            payload = JsonUtils.toJson(message);
        } else if ("SERVICE".equalsIgnoreCase(type)) {
            topic = instance.getCommandDownTopic();
            if (topic == null || topic.isEmpty()) {
                throw new BusinessException("命令下发Topic未配置");
            }
            Map<String, Object> commandParams = new LinkedHashMap<>();
            commandParams.put("identifier", identifier);
            commandParams.put("params", request.getParams());
            IoTMessage<Map<String, Object>> message =
                    IoTMessage.request(IoTMessageMethod.COMMAND_INVOKE, commandParams);
            payload = JsonUtils.toJson(message);
        } else {
            throw new BusinessException("不支持的下发类型: " + type);
        }

        adapter.publishDownlink(topic, payload);
        log.info("手动下发指令: deviceId={}, type={}, identifier={}, topic={}", deviceId, type, identifier, topic);

        // 属性下发：同步到设备影子，使调试面板即时反映下发后的属性值（模拟设备接受并回报）
        if (downProperties != null) {
            statusSyncService.reportProperties(instance, downProperties);
        }
        return payload;
    }

    /**
     * 手动上报数据（调试用）
     * 模拟设备按功能点上报：通过协议适配器真实上报到平台，并记录上行报文、同步属性值。
     *
     * @return 实际上报的完整报文(IoTMessage JSON)
     */
    public String reportData(String deviceId, Map<String, Object> properties) {
        if (properties == null || properties.isEmpty()) {
            throw new BusinessException("上报数据不能为空");
        }
        VirtualDeviceInstance instance = getInstance(deviceId);
        if (instance == null) {
            throw new BusinessException("虚拟设备实例不存在: " + deviceId);
        }
        DeviceProtocolAdapter adapter = activeAdapters.get(deviceId);
        if (adapter == null || !adapter.isConnected()) {
            throw new BusinessException("虚拟设备未运行，请先启动设备后再上报");
        }

        List<AttrReportData> attrList = new ArrayList<>();
        for (Map.Entry<String, Object> entry : properties.entrySet()) {
            attrList.add(new AttrReportData(entry.getKey(), entry.getValue(), "GOOD"));
        }

        String reportedPayload = adapter.reportAttrBatch(attrList);
        instance.setLastReportAt(LocalDateTime.now());
        saveInstance(deviceId, instance);

        // 同步属性值到 device-service
        statusSyncService.reportProperties(instance, properties);

        // 记录上行报文
        if (reportedPayload != null) {
            messageRecorder.record(deviceId, DeviceMessageRecorder.DIRECTION_UP,
                    instance.getPropertyUpTopic(), IoTMessageMethod.PROPERTY_POST, reportedPayload);
        }
        log.info("手动上报数据: deviceId={}, count={}", deviceId, attrList.size());
        return reportedPayload;
    }

    /**
     * 删除虚拟设备
     */
    public void deleteSimulation(String deviceId) {
        VirtualDeviceInstance instance = getInstance(deviceId);
        stopSimulation(deviceId);
        deleteInstance(deviceId);

        // 从 device-service 移除状态
        if (instance != null) {
            instance.setStatus("OFFLINE");
            instance.setIsRunning(false);
            statusSyncService.reportStatus(instance);
        }

        log.info("虚拟设备删除: deviceId={}", deviceId);
    }

    /**
     * 定时上报数据（仅对 AUTO 模式的设备，按各自间隔触发）
     */
    @Scheduled(fixedRate = 1000)
    public void scheduledReport() {
        long now = System.currentTimeMillis();
        List<VirtualDeviceInstance> instances = listInstances();
        for (VirtualDeviceInstance instance : instances) {
            if (!"AUTO".equals(instance.getReportMode())) continue;
            if (!Boolean.TRUE.equals(instance.getIsRunning())) continue;

            // 按各设备自身间隔判断是否需上报
            int intervalSec = instance.getReportIntervalSeconds() != null ? instance.getReportIntervalSeconds() : 5;
            long intervalMs = intervalSec * 1000L;
            if (instance.getLastReportAt() != null) {
                long lastMs = instance.getLastReportAt()
                        .atZone(java.time.ZoneId.systemDefault()).toInstant().toEpochMilli();
                if (now - lastMs < intervalMs) continue;
            }

            try {
                DeviceProtocolAdapter adapter = activeAdapters.get(instance.getDeviceId());
                if (adapter != null && adapter.isConnected()) {
                    List<AttrReportData> attrList = dataSimulator.generateAttrData(instance);
                    if (!attrList.isEmpty()) {
                        String reportedPayload = adapter.reportAttrBatch(attrList);
                        instance.setLastReportAt(LocalDateTime.now());
                        saveInstance(instance.getDeviceId(), instance);

                        Map<String, Object> properties = new java.util.HashMap<>();
                        for (AttrReportData attr : attrList) {
                            properties.put(attr.getIdentifier(), attr.getValue());
                        }
                        statusSyncService.reportProperties(instance, properties);

                        if (reportedPayload != null) {
                            messageRecorder.record(instance.getDeviceId(), DeviceMessageRecorder.DIRECTION_UP,
                                    instance.getPropertyUpTopic(), IoTMessageMethod.PROPERTY_POST, reportedPayload);
                        }
                    }
                }
            } catch (Exception e) {
                log.error("定时上报数据失败: deviceId={}, error={}", instance.getDeviceId(), e.getMessage());
            }
        }
    }

    /**
     * 订阅本地配置的Topic
     */
    private void subscribeTopics(DeviceProtocolAdapter adapter, VirtualDeviceInstance instance) {
        log.info("订阅本地Topic配置: deviceId={}, topicConfig={}", instance.getDeviceId(), instance.getTopicConfig());

        // 订阅物模型推送Topic（如果配置了）
        String thingModelTopic = instance.getThingModelPushTopic();
        if (thingModelTopic != null && !thingModelTopic.isEmpty()) {
            adapter.onThingModel(thingModelTopic, new ThingModelCallback() {
                @Override
                public void onThingModelReceived(List<ThingModelDTO> thingModels, String rawPayload) {
                    log.info("收到物模型数据: deviceId={}, count={}", instance.getDeviceId(), thingModels.size());
                    instance.setThingModels(thingModels);
                    saveInstance(instance.getDeviceId(), instance);
                    // 记录收到的完整物模型消息（下行）
                    messageRecorder.record(instance.getDeviceId(), DeviceMessageRecorder.DIRECTION_DOWN,
                            thingModelTopic, IoTMessageMethod.THING_MODEL_PUSH, rawPayload);
                }
            });
            log.info("订阅物模型Topic: {}", thingModelTopic);
        } else {
            log.info("物模型Topic未配置，跳过订阅");
        }

        // 订阅命令下发Topic（如果配置了）
        String commandDownTopic = instance.getCommandDownTopic();
        if (commandDownTopic != null && !commandDownTopic.isEmpty()) {
            adapter.onCommand(commandDownTopic, new Command(), new CommandCallback() {
                @Override
                public void onSuccess(String message) {
                    log.info("命令执行成功: deviceId={}, message={}", instance.getDeviceId(), message);
                    // 记录收到的命令消息（下行）
                    messageRecorder.record(instance.getDeviceId(), DeviceMessageRecorder.DIRECTION_DOWN,
                            commandDownTopic, IoTMessageMethod.COMMAND_INVOKE, message);
                }
                @Override
                public void onFailure(String error) {
                    log.error("命令执行失败: deviceId={}, error={}", instance.getDeviceId(), error);
                }
            });
            log.info("订阅命令Topic: {}", commandDownTopic);
        } else {
            log.info("命令Topic未配置，跳过订阅");
        }

        // 订阅属性下发Topic（如果配置了）
        String propertyDownTopic = instance.getPropertyDownTopic();
        if (propertyDownTopic != null && !propertyDownTopic.isEmpty()) {
            adapter.subscribe(propertyDownTopic, (topic, payload) -> {
                log.info("收到属性下发: deviceId={}, topic={}, payload={}",
                        instance.getDeviceId(), topic, payload);
                messageRecorder.record(instance.getDeviceId(), DeviceMessageRecorder.DIRECTION_DOWN,
                        topic, IoTMessageMethod.PROPERTY_SET, payload);
            });
            log.info("订阅属性下发Topic: {}", propertyDownTopic);
        } else {
            log.info("属性下发Topic未配置，跳过订阅");
        }

        // 订阅影子更新Topic（如果配置了）
        String shadowUpdateTopic = instance.getShadowUpdateTopic();
        if (shadowUpdateTopic != null && !shadowUpdateTopic.isEmpty()) {
            adapter.subscribe(shadowUpdateTopic, (topic, payload) -> {
                log.info("收到影子更新: deviceId={}, topic={}, payload={}",
                        instance.getDeviceId(), topic, payload);
                messageRecorder.record(instance.getDeviceId(), DeviceMessageRecorder.DIRECTION_DOWN,
                        topic, IoTMessageMethod.SHADOW_GET, payload);
            });
            log.info("订阅影子更新Topic: {}", shadowUpdateTopic);
        } else {
            log.info("影子更新Topic未配置，跳过订阅");
        }
    }

    /**
     * 从device-service获取本地Topic配置并填充到传入的实例对象
     * 注意：仅操作传入的 instance（不重新加载/保存），由调用方统一保存，保证对象一致性
     */
    private void syncTopicConfigToInstance(VirtualDeviceInstance instance) {
        String deviceId = instance.getDeviceId();
        log.info("从产品同步Topic配置: deviceId={}", deviceId);

        // 调用API直接从virtual_device_topic表查询本地Topic配置
        String url = String.format("%s/api/v1/devices/%s/local-topic-config", deviceServiceUrl, deviceId);
        log.info("查询本地Topic配置: url={}", url);

        @SuppressWarnings("unchecked")
        Map<String, Object> response = restTemplate.getForObject(url, Map.class);
        if (response == null || !"200".equals(String.valueOf(response.get("code")))) {
            throw new BusinessException("查询设备Topic配置失败: " + deviceId);
        }

        @SuppressWarnings("unchecked")
        List<Map<String, Object>> localTopics = (List<Map<String, Object>>) response.get("data");
        if (localTopics == null || localTopics.isEmpty()) {
            log.warn("设备无可用Topic配置: deviceId={}", deviceId);
            throw new BusinessException("设备无可用Topic配置，请先从产品同步: " + deviceId);
        }

        // 填充Topic配置到实例（不在此处保存，由调用方统一保存）
        for (Map<String, Object> topic : localTopics) {
            instance.setTopic(String.valueOf(topic.get("type")), String.valueOf(topic.get("value")));
        }
        log.info("Topic配置同步完成: deviceId={}, topics={}", deviceId, localTopics.size());
    }
}