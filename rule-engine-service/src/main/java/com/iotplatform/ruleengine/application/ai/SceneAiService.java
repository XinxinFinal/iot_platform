package com.iotplatform.ruleengine.application.ai;

import com.iotplatform.framework.common.exception.BusinessException;
import com.iotplatform.framework.common.result.Result;
import com.iotplatform.ruleengine.infrastructure.feign.AuthAiConfigClient;
import com.iotplatform.ruleengine.infrastructure.feign.DeviceMetaClient;
import com.iotplatform.ruleengine.infrastructure.feign.dto.ActiveAiModelDTO;
import com.iotplatform.ruleengine.infrastructure.feign.dto.DeviceVO;
import com.iotplatform.ruleengine.infrastructure.feign.dto.ThingModelVO;
import com.iotplatform.ruleengine.interfaces.dto.SceneAiGenerateResponse;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.ai.chat.messages.Message;
import org.springframework.ai.chat.messages.SystemMessage;
import org.springframework.ai.chat.messages.UserMessage;
import org.springframework.ai.chat.model.ChatModel;
import org.springframework.ai.chat.model.ChatResponse;
import org.springframework.ai.chat.prompt.Prompt;
import org.springframework.ai.converter.BeanOutputConverter;
import org.springframework.stereotype.Service;
import org.springframework.util.CollectionUtils;

import java.util.List;

/**
 * 自然语言生成场景联动规则编排服务。
 * <p>
 * 流程：接地(设备+物模型) → 取启用模型 → 动态构建客户端 → 结构化输出 → 校验 → 草稿。
 *
 * @author IoT Platform
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class SceneAiService {

    private final AuthAiConfigClient authAiConfigClient;
    private final DeviceMetaClient deviceMetaClient;
    private final AiModelClientFactory clientFactory;
    private final SceneDraftValidator validator;

    public SceneAiGenerateResponse generate(String deviceId, String text) {
        // 1. 接地：设备 + 物模型
        DeviceVO device = unwrap(deviceMetaClient.getDevice(deviceId), "设备不存在: " + deviceId);
        if (device.getProductId() == null || device.getProductId().isEmpty()) {
            throw new BusinessException("设备未关联产品，无法解析功能点: " + deviceId);
        }
        List<ThingModelVO> thingModels = unwrap(
                deviceMetaClient.listThingModels(device.getProductId(), "PROPERTY"),
                "查询物模型失败");
        if (CollectionUtils.isEmpty(thingModels)) {
            throw new BusinessException("设备物模型为空，无法生成规则");
        }

        // 2. 取当前启用模型
        ActiveAiModelDTO model = unwrap(authAiConfigClient.getActiveModel(), null);
        if (model == null) {
            throw new BusinessException("未配置可用的 AI 模型，请在「系统管理-模型配置」中启用一个模型");
        }

        // 3. 构建客户端 + 结构化输出
        ChatModel chatModel = clientFactory.build(model);
        BeanOutputConverter<SceneAiDraft> converter = new BeanOutputConverter<>(SceneAiDraft.class);

        String systemText = buildSystemPrompt(device, thingModels);
        String userText = "用户需求：" + text + "\n\n" + converter.getFormat();

        SceneAiDraft draft;
        try {
            List<Message> messages = List.of(new SystemMessage(systemText), new UserMessage(userText));
            ChatResponse response = chatModel.call(new Prompt(messages));
            String content = response.getResult().getOutput().getText();
            log.info("AI 原始返回: {}", content);
            draft = converter.convert(content);
        } catch (Exception e) {
            log.error("AI 生成失败: deviceId={}, error={}", deviceId, e.getMessage(), e);
            throw new BusinessException("AI 生成失败: " + e.getMessage());
        }

        // 4. 校验 → 草稿
        String sceneName = text.length() > 20 ? text.substring(0, 20) : text;
        SceneDraftValidator.Result vr = validator.validate(draft, device, thingModels, sceneName);

        return SceneAiGenerateResponse.builder()
                .draft(vr.request)
                .valid(vr.valid)
                .warnings(vr.warnings)
                .unresolved(vr.unresolved)
                .rawModel(model.getModel())
                .build();
    }

    private String buildSystemPrompt(DeviceVO device, List<ThingModelVO> thingModels) {
        StringBuilder sb = new StringBuilder();
        sb.append("你是 IoT 场景联动规则解析器。请把用户的自然语言转成「触发条件 + 执行动作」的结构。\n");
        sb.append("规则：\n");
        sb.append("1. 只能使用下面【可用功能点】里的 identifier，绝不允许编造；无法对应的词放入 unresolved 数组。\n");
        sb.append("2. triggers 是触发条件(IF)，actions 是执行动作(THEN)，都只针对当前这一个设备。\n");
        sb.append("3. operator 只能是 > >= < <= == != 之一；动作(actions)是赋值，operator 可省略。\n");
        sb.append("4. 数值类型(int/float)的 value 用数字；枚举(enum)的 value 用候选值之一；布尔用 true/false。\n");
        sb.append("5. matchType: 多个触发条件需全部满足填 ALL，任一满足填 ANY。\n\n");
        sb.append("设备：").append(device.getDeviceName()).append("\n");
        sb.append("【可用功能点】\n");
        for (ThingModelVO t : thingModels) {
            sb.append("- ").append(t.getIdentifier())
                    .append(" (").append(t.getName()).append(")")
                    .append(" 类型=").append(t.getDataType());
            if (t.getUnit() != null && !t.getUnit().isEmpty()) {
                sb.append(" 单位=").append(t.getUnit());
            }
            if ("enum".equalsIgnoreCase(t.getDataType()) && t.getEnumValues() != null && !t.getEnumValues().isEmpty()) {
                sb.append(" 候选=").append(t.getEnumValues());
            }
            sb.append("\n");
        }
        return sb.toString();
    }

    private <T> T unwrap(Result<T> result, String errorMsg) {
        if (result == null) {
            throw new BusinessException(errorMsg != null ? errorMsg : "远程调用失败");
        }
        if (result.getCode() != 200) {
            throw new BusinessException(errorMsg != null ? errorMsg : result.getMessage());
        }
        return result.getData();
    }
}
