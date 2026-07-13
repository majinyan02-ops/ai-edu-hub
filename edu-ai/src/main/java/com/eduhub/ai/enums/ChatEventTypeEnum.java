package com.eduhub.ai.enums;

import lombok.Getter;

/**
 * 聊天事件类型枚举
 */
@Getter
public enum ChatEventTypeEnum {

    /** 数据流事件（LLM输出的文本片段） */
    DATA(1001),
    /** 停止生成事件 */
    STOP(1002),
    /** 工具调用参数事件（Function Calling结果回传） */
    PARAM(1003);

    private final int code;

    ChatEventTypeEnum(int code) {
        this.code = code;
    }
}
