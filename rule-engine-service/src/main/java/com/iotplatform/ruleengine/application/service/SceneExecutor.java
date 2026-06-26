package com.iotplatform.ruleengine.application.service;

import com.iotplatform.framework.common.util.IdGenerator;
import com.iotplatform.framework.common.util.JsonUtils;
import com.iotplatform.ruleengine.application.client.DeviceCommandClient;
import com.iotplatform.ruleengine.application.client.NotificationClient;
import com.iotplatform.ruleengine.application.event.SceneChangedEvent;
import com.iotplatform.ruleengine.domain.entity.Scene;
import com.iotplatform.ruleengine.domain.entity.SceneAction;
import com.iotplatform.ruleengine.domain.entity.SceneCondition;
import com.iotplatform.ruleengine.domain.entity.SceneLog;
import com.iotplatform.ruleengine.domain.entity.SceneTrigger;
import com.iotplatform.ruleengine.domain.repository.SceneLogRepository;
import com.iotplatform.ruleengine.domain.repository.SceneRepository;
import com.iotplatform.ruleengine.interfaces.dto.DeviceData;
import jakarta.annotation.PostConstruct;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.context.event.EventListener;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.TimeUnit;

/**
 * 场景联动执行引擎
 * <p>
 * - 维护「设备+功能点 → 场景」的内存触发索引，设备上报时只匹配相关场景；
 * - 维护设备最新值缓存，用于多触发(ALL/ANY)与生效条件求值；
 * - 三段执行：触发命中 → 生效条件校验 → 顺序执行动作（Phase 1 仅 DEVICE_CONTROL）。
 *
 * @author IoT Platform
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class SceneExecutor {

    private final SceneRepository sceneRepository;
    private final SceneLogRepository sceneLogRepository;
    private final DeviceCommandClient deviceCommandClient;
    private final NotificationClient notificationClient;
    private final StringRedisTemplate stringRedisTemplate;

    /** 触发索引：deviceId#identifier → 场景列表 */
    private volatile Map<String, List<Scene>> triggerIndex = new ConcurrentHashMap<>();

    /** 设备最新值缓存：deviceId#identifier → 值 */
    private final Map<String, String> latestValues = new ConcurrentHashMap<>();

    @PostConstruct
    public void init() {
        reloadIndex();
    }

    /** 场景变更后重建索引 */
    @EventListener
    public void onSceneChanged(SceneChangedEvent event) {
        reloadIndex();
    }

    /** 重建触发索引 */
    public void reloadIndex() {
        Map<String, List<Scene>> index = new ConcurrentHashMap<>();
        List<Scene> scenes = sceneRepository.findAllEnabled();
        for (Scene scene : scenes) {
            if (!"AUTO".equalsIgnoreCase(scene.getSceneType()) || scene.getTriggers() == null) {
                continue;
            }
            for (SceneTrigger trigger : scene.getTriggers()) {
                if ("DEVICE_PROPERTY".equalsIgnoreCase(trigger.getType()) && trigger.getDeviceId() != null) {
                    String key = key(trigger.getDeviceId(), trigger.getIdentifier());
                    index.computeIfAbsent(key, k -> new ArrayList<>()).add(scene);
                }
            }
        }
        this.triggerIndex = index;
        log.info("场景触发索引已重建: 启用场景={}, 索引键={}", scenes.size(), index.size());
    }

    /**
     * 设备数据驱动的场景匹配（Kafka 消费调用）
     */
    public void executeRules(DeviceData data) {
        // 更新最新值缓存
        latestValues.put(key(data.getDeviceId(), data.getDataType()), data.getDataValue());

        List<Scene> candidates = triggerIndex.get(key(data.getDeviceId(), data.getDataType()));
        if (candidates == null || candidates.isEmpty()) {
            return;
        }
        for (Scene scene : candidates) {
            try {
                if (matchTriggers(scene) && matchConditions(scene)) {
                    runActions(scene, "DEVICE", data, JsonUtils.toJson(data));
                }
            } catch (Exception e) {
                log.error("场景执行异常: sceneId={}, error={}", scene.getId(), e.getMessage(), e);
                saveLog(scene, "DEVICE", data.getDeviceId(), JsonUtils.toJson(data), "failed", e.getMessage());
            }
        }
    }

    /**
     * 手动执行场景（一键执行 / 测试），跳过触发，仍校验生效条件
     */
    public void executeManually(String sceneId) {
        Scene scene = sceneRepository.findById(sceneId);
        if (scene == null) {
            throw new RuntimeException("场景不存在: " + sceneId);
        }
        try {
            if (matchConditions(scene)) {
                runActions(scene, "MANUAL", null, null);
            } else {
                saveLog(scene, "MANUAL", null, null, "skipped", "生效条件不满足");
            }
        } catch (Exception e) {
            log.error("场景手动执行异常: sceneId={}, error={}", sceneId, e.getMessage(), e);
            saveLog(scene, "MANUAL", null, null, "failed", e.getMessage());
            throw new RuntimeException("场景执行失败: " + e.getMessage(), e);
        }
    }

    /** 触发求值（ALL/ANY），基于最新值缓存 */
    private boolean matchTriggers(Scene scene) {
        List<SceneTrigger> triggers = scene.getTriggers();
        if (triggers == null || triggers.isEmpty()) {
            return false;
        }
        boolean all = !"ANY".equalsIgnoreCase(scene.getMatchType());
        for (SceneTrigger t : triggers) {
            if (!"DEVICE_PROPERTY".equalsIgnoreCase(t.getType())) {
                continue;
            }
            String actual = latestValues.get(key(t.getDeviceId(), t.getIdentifier()));
            boolean ok = satisfied(actual, t.getOperator(), t.getValue());
            if (all && !ok) {
                return false;
            }
            if (!all && ok) {
                return true;
            }
        }
        return all;
    }

    /** 生效条件求值（AND）。未知值宽松放行（Phase 1） */
    private boolean matchConditions(Scene scene) {
        List<SceneCondition> conditions = scene.getConditions();
        if (conditions == null || conditions.isEmpty()) {
            return true;
        }
        for (SceneCondition c : conditions) {
            if (!"DEVICE_STATUS".equalsIgnoreCase(c.getType())) {
                // TIME_RANGE 等 Phase 3，暂放行
                continue;
            }
            String actual = latestValues.get(key(c.getDeviceId(), c.getIdentifier()));
            if (actual == null) {
                log.debug("生效条件设备值未知，宽松放行: deviceId={}, identifier={}", c.getDeviceId(), c.getIdentifier());
                continue;
            }
            if (!satisfied(actual, c.getOperator(), c.getValue())) {
                return false;
            }
        }
        return true;
    }

    /** 顺序执行动作 */
    private void runActions(Scene scene, String source, DeviceData triggerData, String dataJson) {
        List<SceneAction> actions = scene.getActions();
        String deviceId = triggerData == null ? null : triggerData.getDeviceId();
        if (actions == null || actions.isEmpty()) {
            saveLog(scene, source, deviceId, dataJson, "skipped", "无执行动作");
            return;
        }
        List<SceneAction> sorted = new ArrayList<>(actions);
        sorted.sort(Comparator.comparingInt(a -> a.getOrder() == null ? 0 : a.getOrder()));

        int done = 0;
        for (int i = 0; i < sorted.size(); i++) {
            SceneAction action = sorted.get(i);
            if ("DEVICE_CONTROL".equalsIgnoreCase(action.getType())) {
                deviceCommandClient.sendCommand(
                        action.getDeviceId(), action.getCommandType(), action.getIdentifier(),
                        action.getValue(), action.getParams());
                done++;
            } else if ("ALARM".equalsIgnoreCase(action.getType())) {
                if (sendSceneNotification(scene, action, source, triggerData, i, true)) {
                    done++;
                }
            } else if ("NOTIFY".equalsIgnoreCase(action.getType())) {
                if (sendSceneNotification(scene, action, source, triggerData, i, false)) {
                    done++;
                }
            } else {
                log.info("动作类型暂未支持(Phase 2): type={}, sceneId={}", action.getType(), scene.getId());
            }
        }
        saveLog(scene, source, deviceId, dataJson, "success", "执行动作 " + done + " 个");
        log.info("场景执行成功: sceneId={}, sceneName={}, 动作={}", scene.getId(), scene.getSceneName(), done);
    }

    // ===== 工具 =====

    private boolean sendSceneNotification(Scene scene, SceneAction action, String source,
                                          DeviceData triggerData, int actionIndex, boolean alarm) {
        Map<String, Object> config = action.getConfig();
        long cooldownSeconds = getLong(config, "cooldownSeconds", alarm ? 300L : 60L);
        if (cooldownSeconds > 0 && !acquireCooldown(scene, action, triggerData, actionIndex, cooldownSeconds)) {
            log.info("场景{}动作处于冷却期: sceneId={}, actionIndex={}",
                    alarm ? "告警" : "通知", scene.getId(), actionIndex);
            return false;
        }

        Map<String, Object> command = notificationClient.newCommand();
        command.put("title", renderTemplate(getString(config, "title", alarm ? "场景告警" : "场景通知"), scene, triggerData));
        command.put("content", renderTemplate(getString(config, "content", defaultNotificationContent(scene, triggerData, alarm)), scene, triggerData));
        command.put("type", getString(config, "type", "IN_APP"));
        command.put("category", alarm ? "ALARM" : getString(config, "category", "NOTICE"));
        command.put("level", getString(config, "level", alarm ? "WARNING" : "INFO"));
        command.put("recipient", getString(config, "recipient", "admin"));
        command.put("tenantId", scene.getTenantId() == null ? 1L : scene.getTenantId());
        command.put("deviceId", triggerData == null ? getString(config, "deviceId", null) : triggerData.getDeviceId());
        command.put("ruleId", scene.getId());
        command.put("sourceType", "SCENE");
        command.put("sourceId", scene.getId());
        command.put("alarmStatus", alarm ? "ACTIVE" : null);
        command.put("triggerValue", triggerData == null ? null : triggerData.getDataValue());
        notificationClient.createNotification(command);
        return true;
    }

    private boolean acquireCooldown(Scene scene, SceneAction action, DeviceData triggerData,
                                    int actionIndex, long cooldownSeconds) {
        String devicePart = triggerData == null ? "manual" : triggerData.getDeviceId();
        Integer order = action.getOrder();
        String key = "scene:alarm:cooldown:" + scene.getId() + ":" + devicePart + ":"
                + (order == null ? actionIndex + 1 : order);
        Boolean acquired = stringRedisTemplate.opsForValue()
                .setIfAbsent(key, "1", cooldownSeconds, TimeUnit.SECONDS);
        return Boolean.TRUE.equals(acquired);
    }

    private String defaultNotificationContent(Scene scene, DeviceData triggerData, boolean alarm) {
        if (triggerData == null) {
            return scene.getSceneName() + " 已手动执行" + (alarm ? "并触发告警" : "并发送通知");
        }
        return String.format("%s 触发%s：设备 %s 的 %s 当前值为 %s%s",
                scene.getSceneName(),
                alarm ? "告警" : "通知",
                triggerData.getDeviceId(),
                triggerData.getDataType(),
                triggerData.getDataValue(),
                triggerData.getUnit() == null ? "" : triggerData.getUnit());
    }

    private String renderTemplate(String template, Scene scene, DeviceData data) {
        if (template == null) {
            return null;
        }
        String value = template
                .replace("${sceneName}", scene.getSceneName() == null ? "" : scene.getSceneName())
                .replace("${sceneId}", scene.getId() == null ? "" : scene.getId());
        if (data == null) {
            return value
                    .replace("${deviceId}", "")
                    .replace("${identifier}", "")
                    .replace("${value}", "")
                    .replace("${unit}", "");
        }
        return value
                .replace("${deviceId}", data.getDeviceId() == null ? "" : data.getDeviceId())
                .replace("${identifier}", data.getDataType() == null ? "" : data.getDataType())
                .replace("${value}", data.getDataValue() == null ? "" : data.getDataValue())
                .replace("${unit}", data.getUnit() == null ? "" : data.getUnit());
    }

    private String getString(Map<String, Object> config, String key, String defaultValue) {
        if (config == null || !config.containsKey(key) || config.get(key) == null) {
            return defaultValue;
        }
        String value = String.valueOf(config.get(key));
        return StringUtils.hasText(value) ? value.trim() : defaultValue;
    }

    private long getLong(Map<String, Object> config, String key, long defaultValue) {
        if (config == null || !config.containsKey(key) || config.get(key) == null) {
            return defaultValue;
        }
        try {
            return Long.parseLong(String.valueOf(config.get(key)));
        } catch (NumberFormatException e) {
            return defaultValue;
        }
    }

    private String key(String deviceId, String identifier) {
        return deviceId + "#" + identifier;
    }

    /** 比较：actual(字符串) 与 expected(Object) 按 operator 求值 */
    private boolean satisfied(String actual, String operator, Object expected) {
        if (actual == null) {
            return false;
        }
        String op = (operator == null || operator.isEmpty()) ? "==" : operator.toLowerCase(Locale.ROOT);
        switch (op) {
            case ">":
            case ">=":
            case "<":
            case "<=": {
                Double a = toDouble(actual);
                Double b = toDouble(expected == null ? null : String.valueOf(expected));
                if (a == null || b == null) {
                    return false;
                }
                switch (op) {
                    case ">": return a > b;
                    case ">=": return a >= b;
                    case "<": return a < b;
                    default: return a <= b;
                }
            }
            case "!=":
                return !valueEquals(actual, expected);
            case "==":
            default:
                return valueEquals(actual, expected);
        }
    }

    /** 相等比较：优先数值，否则字符串（忽略大小写，兼容 bool） */
    private boolean valueEquals(String actual, Object expected) {
        if (expected == null) {
            return false;
        }
        String exp = String.valueOf(expected);
        Double a = toDouble(actual);
        Double b = toDouble(exp);
        if (a != null && b != null) {
            return a.doubleValue() == b.doubleValue();
        }
        return actual.equalsIgnoreCase(exp);
    }

    private Double toDouble(String s) {
        if (s == null || s.isEmpty()) {
            return null;
        }
        try {
            return Double.parseDouble(s);
        } catch (NumberFormatException e) {
            return null;
        }
    }

    private void saveLog(Scene scene, String source, String deviceId, String dataJson, String result, String message) {
        try {
            SceneLog log = new SceneLog();
            log.setId(IdGenerator.nextIdStr());
            log.setSceneId(scene.getId());
            log.setSceneName(scene.getSceneName());
            log.setTriggerSource(source);
            log.setDeviceId(deviceId);
            log.setDataJson(dataJson);
            log.setResult(result);
            log.setMessage(message);
            log.setExecuteTime(LocalDateTime.now());
            log.setCreatedTime(LocalDateTime.now());
            sceneLogRepository.save(log);
        } catch (Exception e) {
            SceneExecutor.log.warn("保存场景日志失败: sceneId={}, error={}", scene.getId(), e.getMessage());
        }
    }
}
