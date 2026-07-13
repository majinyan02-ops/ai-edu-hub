package com.eduhub.ai.config;

import org.springframework.stereotype.Component;

import java.util.concurrent.ConcurrentHashMap;

/**
 * 工具调用结果持有器
 * 按 requestId 存储 Function Calling 的调用结果，供 SSE 事件回传给前端
 */
@Component
public class ToolResultHolder {

    private final ConcurrentHashMap<String, Object> holder = new ConcurrentHashMap<>();

    public void put(String requestId, Object data) {
        holder.put(requestId, data);
    }

    public Object get(String requestId) {
        return holder.get(requestId);
    }

    public Object remove(String requestId) {
        return holder.remove(requestId);
    }
}
