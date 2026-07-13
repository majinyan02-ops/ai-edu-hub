package com.eduhub.ai.controller;

import com.eduhub.ai.dto.ChatDTO;
import com.eduhub.ai.service.ChatService;
import com.eduhub.ai.vo.ChatEventVO;
import com.eduhub.common.annotations.NoWrapper;
import com.eduhub.common.domain.R;
import com.eduhub.common.utils.UserContext;
import lombok.RequiredArgsConstructor;
import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.*;
import reactor.core.publisher.Flux;

/**
 * 聊天控制器
 * 提供 SSE 流式对话、停止生成、非流式对话等接口
 */
@RestController
@RequestMapping("/chat")
@RequiredArgsConstructor
public class ChatController {

    private final ChatService chatService;

    /**
     * SSE 流式对话
     * 使用 @NoWrapper 避免自动包装为 R，直接返回 Flux
     */
    @PostMapping(produces = MediaType.TEXT_EVENT_STREAM_VALUE)
    @NoWrapper
    public Flux<ChatEventVO> chat(@RequestBody ChatDTO chatDTO) {
        // 设置用户上下文到 ThreadLocal
        Long userId = UserContext.getUser();
        if (userId != null) {
            String conversationId = ChatService.getConversationId(userId);
            chatDTO.setSessionId(conversationId);
        }
        return chatService.chat(chatDTO);
    }

    /** 停止生成 */
    @PostMapping("/stop")
    public R<Void> stop(@RequestParam String sessionId) {
        chatService.stop(sessionId);
        return R.ok();
    }

    /** 非流式对话 */
    @PostMapping("/text")
    public R<String> chatText(@RequestBody ChatDTO chatDTO) {
        Long userId = UserContext.getUser();
        if (userId != null) {
            chatDTO.setSessionId(ChatService.getConversationId(userId));
        }
        String result = chatService.chatText(chatDTO);
        return R.ok(result);
    }
}
