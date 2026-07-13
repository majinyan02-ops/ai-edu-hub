package com.eduhub.ai.dto;

import lombok.Data;

/**
 * 聊天请求 DTO
 */
@Data
public class ChatDTO {

    /** 用户输入的问题 */
    private String question;

    /** 会话ID，用于关联对话历史 */
    private String sessionId;
}
