package com.eduhub.ai.vo;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * 聊天事件 VO，用于 SSE 流式输出
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class ChatEventVO {

    /** 事件数据（文本片段、工具参数等） */
    private Object eventData;

    /** 事件类型（1001-数据, 1002-停止, 1003-参数） */
    private int eventType;
}
