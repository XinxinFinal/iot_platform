package com.iotplatform.ruleengine.application.ai;

import com.iotplatform.ruleengine.domain.entity.SceneAction;
import com.iotplatform.ruleengine.domain.entity.SceneTrigger;
import com.iotplatform.ruleengine.infrastructure.feign.dto.DeviceVO;
import com.iotplatform.ruleengine.infrastructure.feign.dto.ThingModelVO;
import com.iotplatform.ruleengine.interfaces.dto.SceneRequest;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.function.Function;
import java.util.stream.Collectors;

/**
 * AI 草稿校验器（安全边界）。
 * <p>
 * 仅放行物模型清单内的功能点；deviceId 一律强制为入参；
 * 校验不过的项进入 unresolved/warnings，不进草稿。
 *
 * @author IoT Platform
 */
@Slf4j
@Component
public class SceneDraftValidator {

    private static final Set<String> VALID_OPERATORS = Set.of(">", ">=", "<", "<=", "==", "!=");

    /** 校验结果 */
    public static class Result {
        public SceneRequest request;
        public boolean valid;
        public final List<String> warnings = new ArrayList<>();
        public final List<String> unresolved = new ArrayList<>();
    }

    public Result validate(SceneAiDraft draft, DeviceVO device, List<ThingModelVO> thingModels, String sceneName) {
        Result r = new Result();
        Map<String, ThingModelVO> tmMap = thingModels.stream()
                .filter(t -> t.getIdentifier() != null)
                .collect(Collectors.toMap(ThingModelVO::getIdentifier, Function.identity(), (a, b) -> a));

        if (draft != null && draft.getUnresolved() != null) {
            r.unresolved.addAll(draft.getUnresolved());
        }

        SceneRequest req = new SceneRequest();
        req.setSceneName(sceneName);
        req.setSceneType("AUTO");
        req.setMatchType("ANY".equalsIgnoreCase(draft != null ? draft.getMatchType() : null) ? "ANY" : "ALL");
        req.setEnabled(false);

        req.setTriggers(buildTriggers(draft, device, tmMap, r));
        req.setActions(buildActions(draft, device, tmMap, r));

        r.request = req;
        r.valid = !req.getTriggers().isEmpty() && !req.getActions().isEmpty();
        return r;
    }

    private List<SceneTrigger> buildTriggers(SceneAiDraft draft, DeviceVO device,
                                             Map<String, ThingModelVO> tmMap, Result r) {
        List<SceneTrigger> list = new ArrayList<>();
        if (draft == null || draft.getTriggers() == null) {
            return list;
        }
        for (SceneAiDraft.DraftItem item : draft.getTriggers()) {
            ThingModelVO tm = tmMap.get(item.getIdentifier());
            if (tm == null) {
                r.unresolved.add("触发功能点未识别: " + item.getIdentifier());
                continue;
            }
            String op = normalizeOperator(item.getOperator());
            if (op == null) {
                r.warnings.add(tm.getName() + " 的比较符非法(" + item.getOperator() + ")，已默认为 ==");
                op = "==";
            }
            Object value = normalizeValue(item.getValue(), tm, r);
            if (value == null) {
                continue;
            }
            SceneTrigger t = new SceneTrigger();
            t.setType("DEVICE_PROPERTY");
            t.setDeviceId(device.getId());
            t.setProductId(device.getProductId());
            t.setIdentifier(tm.getIdentifier());
            t.setOperator(op);
            t.setValue(value);
            t.setDeviceName(device.getDeviceName());
            t.setIdentifierName(tm.getName());
            t.setUnit(tm.getUnit());
            list.add(t);
        }
        return list;
    }

    private List<SceneAction> buildActions(SceneAiDraft draft, DeviceVO device,
                                           Map<String, ThingModelVO> tmMap, Result r) {
        List<SceneAction> list = new ArrayList<>();
        if (draft == null || draft.getActions() == null) {
            return list;
        }
        int order = 1;
        for (SceneAiDraft.DraftItem item : draft.getActions()) {
            ThingModelVO tm = tmMap.get(item.getIdentifier());
            if (tm == null) {
                r.unresolved.add("动作功能点未识别: " + item.getIdentifier());
                continue;
            }
            if ("UP_ONLY".equalsIgnoreCase(tm.getDataTransferType())) {
                r.warnings.add(tm.getName() + " 为只上报属性，不可下发控制，已忽略");
                continue;
            }
            Object value = normalizeValue(item.getValue(), tm, r);
            if (value == null) {
                continue;
            }
            SceneAction a = new SceneAction();
            a.setType("DEVICE_CONTROL");
            a.setDeviceId(device.getId());
            a.setCommandType("PROPERTY");
            a.setIdentifier(tm.getIdentifier());
            a.setValue(value);
            a.setOrder(order++);
            a.setDeviceName(device.getDeviceName());
            a.setIdentifierName(tm.getName());
            a.setUnit(tm.getUnit());
            list.add(a);
        }
        return list;
    }

    private String normalizeOperator(String op) {
        if (op == null) {
            return null;
        }
        String trimmed = op.trim();
        return VALID_OPERATORS.contains(trimmed) ? trimmed : null;
    }

    /** 按数据类型校验/转换值；不合法返回 null 并记录 */
    private Object normalizeValue(Object value, ThingModelVO tm, Result r) {
        if (value == null) {
            r.warnings.add(tm.getName() + " 缺少取值，已忽略");
            return null;
        }
        String dataType = tm.getDataType() == null ? "" : tm.getDataType().toLowerCase();
        String s = String.valueOf(value).trim();
        switch (dataType) {
            case "int":
            case "integer":
            case "long":
                try {
                    return Long.parseLong(s);
                } catch (NumberFormatException e) {
                    r.warnings.add(tm.getName() + " 期望整数，实际(" + s + ")，已忽略");
                    return null;
                }
            case "float":
            case "double":
            case "decimal":
                try {
                    return Double.parseDouble(s);
                } catch (NumberFormatException e) {
                    r.warnings.add(tm.getName() + " 期望数值，实际(" + s + ")，已忽略");
                    return null;
                }
            case "bool":
            case "boolean":
                if ("true".equalsIgnoreCase(s) || "1".equals(s) || "false".equalsIgnoreCase(s) || "0".equals(s)) {
                    return "true".equalsIgnoreCase(s) || "1".equals(s);
                }
                r.warnings.add(tm.getName() + " 期望布尔，实际(" + s + ")，已忽略");
                return null;
            case "enum":
                // 枚举候选存于 enumValues(JSON)，宽松校验：值非空即放行，由前端复核
                return s;
            default:
                return s;
        }
    }
}
