package com.eduhub.ai.agent;

import com.eduhub.ai.config.ToolResultHolder;
import com.eduhub.ai.dto.ChatDTO;
import com.eduhub.ai.vo.ChatEventVO;
import com.eduhub.ai.enums.ChatEventTypeEnum;
import lombok.extern.slf4j.Slf4j;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.chat.client.advisor.api.Advisor;
import org.springframework.ai.chat.memory.ChatMemory;
import org.springframework.ai.chat.model.ChatResponse;
import org.springframework.ai.chat.messages.AssistantMessage;
import reactor.core.publisher.Flux;

import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

/**
 * 智能体抽象基类
 * 提供 SSE 流式输出的通用实现
 * protected允许子类覆盖这个方法
 */
@Slf4j
public abstract class AbstractAgent implements Agent {

    /** 生成状态管理：requestId → 是否继续生成 */
    // ConcurrentHashMap 是线程安全的 HashMap 实现，用于存储 requestId 对应的生成状态
    protected static final ConcurrentHashMap<String, Boolean> GENERATE_STATUS = new ConcurrentHashMap<>();
    // 这里使用build是因为processStream每次调用的请求可能需要不同的配置，所以需要在每次调用时构建新的 ChatClient 实例
    protected final ChatClient.Builder chatClientBuilder;
    protected final ChatMemory chatMemory;

    protected AbstractAgent(ChatClient.Builder chatClientBuilder, ChatMemory chatMemory) {
        this.chatClientBuilder = chatClientBuilder;
        this.chatMemory = chatMemory;
    }

    @Override
    public Flux<ChatEventVO> processStream(ChatDTO chatDTO) {
        // 生成唯一请求ID 用于标识当前对话，避免与其他对话冲突
        String requestId = generateRequestId();
        String conversationId = chatDTO.getSessionId();

        // 标记开始生成
        GENERATE_STATUS.put(requestId, true);

        // 获取会话历史消息
        String memoryId = getConversationId(conversationId);

        // 构建 ChatClient 流式请求
        ChatClient chatClient = chatClientBuilder.build();
        Flux<ChatResponse> flux = chatClient.prompt()
                .system(systemMessage())
                .user(chatDTO.getQuestion())
                .advisors(a -> a.param(ChatMemory.CONVERSATION_ID, memoryId))   //根据memoryid自动读写对话历史，实现多轮对话
                .advisors(advisors().toArray(new Advisor[0]))   //子类自定义的顾问
                .tools(tools())
                .stream()
                .chatResponse();

        return flux
                // 仅在 GENERATE_STATUS 为 true 时继续
                .takeWhile(response -> Boolean.TRUE.equals(GENERATE_STATUS.get(requestId)))
                // 将 ChatResponse 转换为 ChatEventVO，过滤掉 Tool Call 的 JSON 中间状态
                .map(response -> {
                    var output = response.getResult().getOutput();
                    String text = output.getText();
                    // 过滤空文本（千问调用工具时的流式 chunk）
                    if (text == null || text.isBlank()) {
                        return null;
                    }
                    // 过滤 JSON 格式的 Tool Call 中间态
                    String trimmed = text.trim();
                    if (trimmed.startsWith("{") && (trimmed.contains("\"function\"") || trimmed.contains("\"toolCalls\""))) {
                        return null;
                    }
                    return new ChatEventVO(text, ChatEventTypeEnum.DATA.getCode());
                })
                .filter(vo -> vo != null)
                // 异常处理：清理状态
                .doOnError(e -> {
                    log.error("AI 流式处理异常: requestId={}", requestId, e);
                    GENERATE_STATUS.remove(requestId);
                })
                // 完成处理：检查工具调用结果，发送停止事件
                .doOnComplete(() -> {
                    GENERATE_STATUS.remove(requestId);
                    log.info("AI 流式输出完成: requestId={}", requestId);
                })
                // 取消处理：保存部分输出到记忆
                .doOnCancel(() -> {
                    GENERATE_STATUS.remove(requestId);
                    log.info("AI 流式输出取消: requestId={}", requestId);
                });
    }

    @Override
    public String process(ChatDTO chatDTO) {
        String conversationId = chatDTO.getSessionId();
        String memoryId = getConversationId(conversationId);

        ChatClient chatClient = chatClientBuilder.build();
        return chatClient.prompt()
                .system(systemMessage())
                .user(chatDTO.getQuestion())
                .advisors(a -> a.param(ChatMemory.CONVERSATION_ID, memoryId))
                .advisors(advisors().toArray(new Advisor[0]))
                .tools(tools())
                .call()
                .content();
    }

    @Override
    public void stop(String sessionId) {
        // 设置所有匹配的 requestId 为停止状态
        GENERATE_STATUS.entrySet().removeIf(entry -> entry.setValue(false));
    }

    /**
     * 生成唯一的 requestId
     */
    protected String generateRequestId() {
        return java.util.UUID.randomUUID().toString().replace("-", "");
    }

    /**
     * 生成会话ID（用于 ChatMemory）
     */
    protected String getConversationId(String sessionId) {
        return sessionId != null ? sessionId : "default";
    }

    @Override
    public Map<String, Object> systemMessageParams() {
        return Map.of();
    }

    @Override
    public Object[] tools() {
        return new Object[0];
    }

    @Override
    public List<Advisor> advisors() {
        return List.of();
    }

    @Override
    public Map<String, Object> toolContext() {
        return Map.of();
    }

    @Override
    public Map<String, Object> advisorParams() {
        return Map.of();
    }
}
