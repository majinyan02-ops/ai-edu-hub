package com.eduhub.ai.agent;

import com.eduhub.ai.dto.ChatDTO;
import com.eduhub.ai.enums.AgentTypeEnum;
import com.eduhub.ai.vo.ChatEventVO;
import org.springframework.ai.chat.client.advisor.api.Advisor;
import reactor.core.publisher.Flux;

import java.util.List;
import java.util.Map;

/**
 * 智能体接口
 * 定义所有智能体的统一契约
 */
public interface Agent {

    /** 流式处理对话（SSE） */
    Flux<ChatEventVO> processStream(ChatDTO chatDTO);

    /** 同步处理对话，返回完整文本 */
    String process(ChatDTO chatDTO);

    /** 获取智能体类型 */
    AgentTypeEnum getAgentType();

    /** 停止生成 */
    void stop(String sessionId);

    /** 获取系统提示词 */
    String systemMessage();

    /** 获取系统提示词参数（如占位符替换） */
    Map<String, Object> systemMessageParams();

    /** 获取工具列表（Function Calling） */
    Object[] tools();

    /** 获取顾问列表（RAG、记忆等） */
    List<Advisor> advisors();

    /** 获取工具上下文（传入userId等） */
    Map<String, Object> toolContext();

    /** 获取顾问参数 */
    Map<String, Object> advisorParams();
}
