package com.iotplatform.aidiagnosis.application.service;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.iotplatform.aidiagnosis.application.ai.AiChatClientFactory;
import com.iotplatform.aidiagnosis.application.ai.AiModelConfigProvider;
import com.iotplatform.aidiagnosis.domain.entity.DiagnosisMessage;
import com.iotplatform.aidiagnosis.domain.entity.DiagnosisSession;
import com.iotplatform.aidiagnosis.domain.repository.DiagnosisMessageRepository;
import com.iotplatform.aidiagnosis.domain.repository.DiagnosisSessionRepository;
import com.iotplatform.aidiagnosis.infrastructure.feign.dto.ActiveAiModelDTO;
import com.iotplatform.aidiagnosis.infrastructure.feign.dto.DeviceDataResponse;
import com.iotplatform.aidiagnosis.infrastructure.feign.dto.DeviceEventDTO;
import com.iotplatform.aidiagnosis.infrastructure.feign.dto.DeviceVO;
import com.iotplatform.aidiagnosis.infrastructure.feign.dto.ThingModelVO;
import com.iotplatform.aidiagnosis.interfaces.dto.request.DiagnosisChatCommand;
import com.iotplatform.aidiagnosis.interfaces.dto.response.CitationVO;
import com.iotplatform.aidiagnosis.interfaces.dto.response.DiagnosisChatResponse;
import com.iotplatform.aidiagnosis.interfaces.dto.response.DiagnosisMessageVO;
import com.iotplatform.aidiagnosis.interfaces.dto.response.DiagnosisSessionVO;
import com.iotplatform.framework.common.exception.BusinessException;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.ai.chat.messages.Message;
import org.springframework.ai.chat.messages.SystemMessage;
import org.springframework.ai.chat.messages.UserMessage;
import org.springframework.ai.chat.model.ChatModel;
import org.springframework.ai.chat.model.ChatResponse;
import org.springframework.ai.chat.prompt.Prompt;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.CollectionUtils;
import org.springframework.util.StringUtils;

import java.util.ArrayList;
import java.util.List;

/**
 * AI 售后智能诊断服务
 *
 * @author IoT Platform
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class DiagnosisService {

    private static final TypeReference<List<CitationVO>> CITATION_TYPE = new TypeReference<>() { };

    private final DiagnosisSessionRepository sessionRepository;
    private final DiagnosisMessageRepository messageRepository;
    private final KnowledgeRetrievalService retrievalService;
    private final DeviceDiagnosisContextService contextService;
    private final AiModelConfigProvider modelConfigProvider;
    private final AiChatClientFactory chatClientFactory;
    private final ObjectMapper objectMapper;

    @Transactional(rollbackFor = Exception.class)
    public DiagnosisChatResponse chat(DiagnosisChatCommand command) {
        Long tenantId = command.getTenantId() == null ? 1L : command.getTenantId();
        DiagnosisSession session = resolveSession(command, tenantId);

        DiagnosisMessage userMessage = new DiagnosisMessage();
        userMessage.setSessionId(session.getId());
        userMessage.setRole("USER");
        userMessage.setContent(command.getQuestion());
        userMessage.setTenantId(tenantId);
        messageRepository.save(userMessage);

        List<RetrievedKnowledgeChunk> knowledge = retrievalService.retrieve(command.getQuestion(), tenantId);
        DeviceDiagnosisContext deviceContext = contextService.buildContext(session.getId(), session.getDeviceKey(), tenantId);
        if (deviceContext.getDevice() != null && !StringUtils.hasText(session.getDeviceId())) {
            session.setDeviceId(deviceContext.getDevice().getId());
            sessionRepository.update(session);
        }

        ActiveAiModelDTO chatModelConfig = modelConfigProvider.requireActiveModel(AiModelConfigProvider.MODEL_TYPE_CHAT);
        ChatModel chatModel = chatClientFactory.build(chatModelConfig);
        String answer = callModel(chatModel, session, command.getQuestion(), knowledge, deviceContext);

        List<CitationVO> citations = toCitations(knowledge);
        DiagnosisMessage assistantMessage = new DiagnosisMessage();
        assistantMessage.setSessionId(session.getId());
        assistantMessage.setRole("ASSISTANT");
        assistantMessage.setContent(answer);
        assistantMessage.setCitations(toJson(citations));
        assistantMessage.setToolSummary(buildToolSummary(deviceContext));
        assistantMessage.setTenantId(tenantId);
        messageRepository.save(assistantMessage);

        return DiagnosisChatResponse.builder()
                .sessionId(session.getId())
                .answer(answer)
                .citations(citations)
                .rawModel(chatModelConfig.getModel())
                .deviceId(deviceContext.getDevice() == null ? null : deviceContext.getDevice().getId())
                .build();
    }

    public List<DiagnosisSessionVO> listSessions(Long tenantId, int limit) {
        return sessionRepository.findLatest(tenantId == null ? 1L : tenantId, limit).stream()
                .map(this::toSessionVO)
                .toList();
    }

    public List<DiagnosisMessageVO> listMessages(Long sessionId, int limit) {
        return messageRepository.findBySessionId(sessionId, limit).stream()
                .map(this::toMessageVO)
                .toList();
    }

    private DiagnosisSession resolveSession(DiagnosisChatCommand command, Long tenantId) {
        if (command.getSessionId() != null) {
            DiagnosisSession session = sessionRepository.findById(command.getSessionId());
            if (session == null) {
                throw new BusinessException("诊断会话不存在: " + command.getSessionId());
            }
            if (StringUtils.hasText(command.getDeviceKey()) && !command.getDeviceKey().equals(session.getDeviceKey())) {
                session.setDeviceKey(command.getDeviceKey());
                sessionRepository.update(session);
            }
            return session;
        }

        DiagnosisSession session = new DiagnosisSession();
        session.setTitle(buildSessionTitle(command.getQuestion()));
        session.setDeviceKey(command.getDeviceKey());
        session.setTenantId(tenantId);
        return sessionRepository.save(session);
    }

    private String callModel(ChatModel chatModel, DiagnosisSession session, String question,
                             List<RetrievedKnowledgeChunk> knowledge,
                             DeviceDiagnosisContext deviceContext) {
        try {
            List<Message> messages = new ArrayList<>();
            messages.add(new SystemMessage(buildSystemPrompt()));
            messages.add(new UserMessage(buildUserPrompt(session, question, knowledge, deviceContext)));
            ChatResponse response = chatModel.call(new Prompt(messages));
            return response.getResult().getOutput().getText();
        } catch (Exception e) {
            log.error("AI 诊断问答失败: sessionId={}, error={}", session.getId(), e.getMessage(), e);
            throw new BusinessException("AI 诊断问答失败: " + e.getMessage());
        }
    }

    private String buildSystemPrompt() {
        return """
                你是 IoT 售后智能诊断助手，面向售后工程师。
                你的任务是把知识库证据、设备实时上下文和用户问题结合起来，给出可执行排查结论。
                规则：
                1. 优先引用知识库证据，不能编造错误码、工单或设备数据。
                2. 如果设备上下文缺失，明确说明缺失项，并给出下一步采集建议。
                3. 回答结构固定为：可能原因、证据、排查步骤、处理建议、是否需要升级。
                4. 如果无法确认根因，给出按优先级排序的排查路径，不要假装已经确定。
                5. 保持专业、简洁，适合一线售后直接执行。
                """;
    }

    private String buildUserPrompt(DiagnosisSession session, String question,
                                   List<RetrievedKnowledgeChunk> knowledge,
                                   DeviceDiagnosisContext deviceContext) {
        StringBuilder sb = new StringBuilder();
        sb.append("会话ID：").append(session.getId()).append("\n");
        sb.append("设备标识：").append(session.getDeviceKey() == null ? "未提供" : session.getDeviceKey()).append("\n\n");
        sb.append("【用户问题】\n").append(question).append("\n\n");
        sb.append("【知识库证据】\n").append(formatKnowledge(knowledge)).append("\n");
        sb.append("【设备上下文】\n").append(formatDeviceContext(deviceContext)).append("\n");
        return sb.toString();
    }

    private String formatKnowledge(List<RetrievedKnowledgeChunk> knowledge) {
        if (CollectionUtils.isEmpty(knowledge)) {
            return "未检索到高相关知识片段。";
        }
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < knowledge.size(); i++) {
            RetrievedKnowledgeChunk item = knowledge.get(i);
            sb.append(i + 1)
                    .append(". [chunkId=").append(item.getChunkId())
                    .append(", score=").append(String.format("%.3f", item.getScore()))
                    .append("] ").append(item.getTitle()).append("\n")
                    .append(item.getContent()).append("\n\n");
        }
        return sb.toString();
    }

    private String formatDeviceContext(DeviceDiagnosisContext context) {
        if (context == null || context.getDevice() == null) {
            return "未解析到设备。当前仅支持设备ID或设备编码查询；如需按SN查询，需要 device-service 增加 SN 查询接口。";
        }
        DeviceVO device = context.getDevice();
        StringBuilder sb = new StringBuilder();
        sb.append("设备：")
                .append(device.getDeviceName()).append(" / ").append(device.getDeviceCode())
                .append(" / 状态=").append(device.getStatus())
                .append(" / 产品=").append(device.getProductId())
                .append(" / 最后在线=").append(device.getLastOnlineTime())
                .append("\n");

        sb.append("物模型：\n");
        if (CollectionUtils.isEmpty(context.getThingModels())) {
            sb.append("- 未获取到物模型功能点\n");
        } else {
            for (ThingModelVO item : context.getThingModels().stream().limit(30).toList()) {
                sb.append("- ").append(item.getIdentifier()).append("(").append(item.getName()).append(")")
                        .append(" type=").append(item.getDataType());
                if (StringUtils.hasText(item.getUnit())) {
                    sb.append(" unit=").append(item.getUnit());
                }
                sb.append("\n");
            }
        }

        sb.append("最近运行数据：\n");
        if (CollectionUtils.isEmpty(context.getLatestData())) {
            sb.append("- 无最近运行数据\n");
        } else {
            for (DeviceDataResponse data : context.getLatestData().stream().limit(12).toList()) {
                sb.append("- ").append(data.getEventTime()).append(" ")
                        .append(data.getDataType()).append("=")
                        .append(data.getDataValue())
                        .append(data.getUnit() == null ? "" : data.getUnit())
                        .append("\n");
            }
        }

        sb.append("最近事件：\n");
        if (CollectionUtils.isEmpty(context.getLatestEvents())) {
            sb.append("- 无最近事件\n");
        } else {
            for (DeviceEventDTO event : context.getLatestEvents().stream().limit(12).toList()) {
                sb.append("- ").append(event.getEventTime()).append(" ")
                        .append(event.getSeverity()).append(" ")
                        .append(event.getEventCode()).append(" ")
                        .append(event.getEventName()).append(" ")
                        .append(event.getEventData()).append("\n");
            }
        }
        return sb.toString();
    }

    private List<CitationVO> toCitations(List<RetrievedKnowledgeChunk> knowledge) {
        if (CollectionUtils.isEmpty(knowledge)) {
            return List.of();
        }
        return knowledge.stream()
                .map(item -> CitationVO.builder()
                        .chunkId(item.getChunkId())
                        .documentId(item.getDocumentId())
                        .title(item.getTitle())
                        .content(item.getContent().length() > 240 ? item.getContent().substring(0, 240) : item.getContent())
                        .score(item.getScore())
                        .build())
                .toList();
    }

    private String buildToolSummary(DeviceDiagnosisContext context) {
        if (context == null || context.getDevice() == null) {
            return "未解析到设备上下文";
        }
        return "已查询设备、物模型、最近运行数据和最近事件";
    }

    private String buildSessionTitle(String question) {
        String title = question == null ? "售后诊断会话" : question.trim();
        return title.length() > 30 ? title.substring(0, 30) : title;
    }

    private DiagnosisSessionVO toSessionVO(DiagnosisSession session) {
        return DiagnosisSessionVO.builder()
                .id(session.getId())
                .title(session.getTitle())
                .deviceKey(session.getDeviceKey())
                .deviceId(session.getDeviceId())
                .createdTime(session.getCreatedTime())
                .updatedTime(session.getUpdatedTime())
                .build();
    }

    private DiagnosisMessageVO toMessageVO(DiagnosisMessage message) {
        return DiagnosisMessageVO.builder()
                .id(message.getId())
                .role(message.getRole())
                .content(message.getContent())
                .citations(parseCitations(message.getCitations()))
                .toolSummary(message.getToolSummary())
                .createdTime(message.getCreatedTime())
                .build();
    }

    private List<CitationVO> parseCitations(String citations) {
        if (!StringUtils.hasText(citations)) {
            return List.of();
        }
        try {
            return objectMapper.readValue(citations, CITATION_TYPE);
        } catch (Exception e) {
            return List.of();
        }
    }

    private String toJson(Object value) {
        try {
            return objectMapper.writeValueAsString(value);
        } catch (Exception e) {
            return "[]";
        }
    }
}
