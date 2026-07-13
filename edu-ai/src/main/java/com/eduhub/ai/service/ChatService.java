package com.eduhub.ai.service;

import com.eduhub.ai.dto.ChatDTO;
import com.eduhub.ai.vo.ChatEventVO;
import reactor.core.publisher.Flux;

/**
 * 聊天服务接口
 */
public interface ChatService {

    /** 流式对话（SSE） */
    Flux<ChatEventVO> chat(ChatDTO chatDTO);

    /** 停止生成 */
    void stop(String sessionId);

    /** 非流式对话 */
    String chatText(ChatDTO chatDTO);

    /** 生成会话ID */
    static String getConversationId(Long userId) {
        return "user_" + userId;
    }
}
