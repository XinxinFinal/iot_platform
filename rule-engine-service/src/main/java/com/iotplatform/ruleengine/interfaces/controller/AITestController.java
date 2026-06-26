//package com.iotplatform.ruleengine.interfaces.controller;
//
//import lombok.RequiredArgsConstructor;
//import lombok.extern.slf4j.Slf4j;
//import org.checkerframework.checker.units.qual.A;
//import org.springframework.ai.anthropic.AnthropicChatModel;
//import org.springframework.ai.anthropic.AnthropicChatOptions;
//import org.springframework.ai.anthropic.api.AnthropicApi;
//import org.springframework.ai.chat.client.ChatClient;
//import org.springframework.ai.chat.messages.UserMessage;
//import org.springframework.ai.chat.model.ChatResponse;
//import org.springframework.ai.chat.prompt.ChatOptions;
//import org.springframework.ai.chat.prompt.Prompt;
//import org.springframework.beans.factory.annotation.Autowired;
//import org.springframework.http.MediaType;
//import org.springframework.web.bind.annotation.GetMapping;
//import org.springframework.web.bind.annotation.RequestMapping;
//import org.springframework.web.bind.annotation.RequestParam;
//import org.springframework.web.bind.annotation.RestController;
//import reactor.core.publisher.Flux;
//
//@Slf4j
//@RestController
//@RequestMapping("/api/test/scenes")
//public class AITestController {
//
//    // 注入你配置好的 AnthropicChatModel（建议在 @Configuration 类中注册为 Bean）
//    private final AnthropicChatModel chatModel;
//
//    public AITestController(AnthropicChatModel chatModel) {
//        this.chatModel = chatModel;
//    }
//
//    /**
//     * MiniMax 流式大模型交互接口
//     * 必须指定 produces = MediaType.TEXT_EVENT_STREAM_VALUE
//     */
//    @GetMapping(value = "/minimax-stream", produces = MediaType.TEXT_EVENT_STREAM_VALUE)
//    public Flux<String> streamMiniMax(@RequestParam("prompt") String prompt) {
//
//        // 1. 组装 Prompt
//        Prompt inputPrompt = new Prompt(new UserMessage(prompt));
//
//        // 2. 调用 chatModel.stream() 返回的是 Flux<ChatResponse>
//        Flux<ChatResponse> responseFlux = chatModel.stream(inputPrompt);
//
//        // 3. 核心流式操作：利用 Reactor 的 map 算子，从响应流中实时提取文本内容
//        return responseFlux
//                .map(chatResponse -> {
//                    // 安全校验：防止大模型返回空响应或结束标识导致空指针
//                    if (chatResponse.getResult() != null && chatResponse.getResult().getOutput() != null) {
//                        String content = chatResponse.getResult().getOutput().getContent();
//                        return content != null ? content : "";
//                    }
//                    return "";
//                })
//                .filter(content -> !content.isEmpty()); // 过滤掉空字符串，保证推送质量
//    }
//}
