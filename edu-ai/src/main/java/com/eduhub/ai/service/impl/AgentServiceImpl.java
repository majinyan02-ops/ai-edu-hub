package com.eduhub.ai.service.impl;

import com.eduhub.ai.agent.Agent;
import com.eduhub.ai.agent.BuyAgent;
import com.eduhub.ai.agent.ConsultAgent;
import com.eduhub.ai.agent.RecommendAgent;
import com.eduhub.ai.agent.RouteAgent;
import com.eduhub.ai.dto.ChatDTO;
import com.eduhub.ai.enums.AgentTypeEnum;
import com.eduhub.ai.enums.ChatEventTypeEnum;
import com.eduhub.ai.service.ChatService;
import com.eduhub.ai.vo.ChatEventVO;
import jakarta.annotation.PostConstruct;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import reactor.core.publisher.Flux;

import java.util.Map;

/**
 * 智能体编排器（AgentServiceImpl）
 * 核心流程：意图路由 → 选择智能体 → 流式输出
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class AgentServiceImpl implements ChatService {

    private final RouteAgent routeAgent;
    private final RecommendAgent recommendAgent;
    private final ConsultAgent consultAgent;
    private final BuyAgent buyAgent;

    /** 智能体类型 → 智能体实例映射 */
    private Map<AgentTypeEnum, Agent> agentMap;

    @PostConstruct
    public void init() {
        agentMap = Map.of(
                AgentTypeEnum.ROUTE, routeAgent,
                AgentTypeEnum.RECOMMEND, recommendAgent,
                AgentTypeEnum.CONSULT, consultAgent,
                AgentTypeEnum.BUY, buyAgent
        );
    }

    @Override
    public Flux<ChatEventVO> chat(ChatDTO chatDTO) {
        // 1. 调用路由智能体，同步获取意图分类结果
        String intent = routeAgent.process(chatDTO);
        log.info("意图识别结果: intent={}, question={}", intent, chatDTO.getQuestion());

        // 2. 解析意图，选择对应智能体
        Agent targetAgent = parseIntent(intent);

        // 3. 调用目标智能体的流式处理
        return targetAgent.processStream(chatDTO);
    }

    @Override
    public void stop(String sessionId) {
        // 通知所有智能体停止生成
        agentMap.values().forEach(agent -> agent.stop(sessionId));
    }

    @Override
    public String chatText(ChatDTO chatDTO) {
        String intent = routeAgent.process(chatDTO);
        Agent targetAgent = parseIntent(intent);
        return targetAgent.process(chatDTO);
    }

    /**
     * 解析意图字符串，返回对应智能体
     * 如果意图不匹配任何智能体，返回 RouteAgent（直接回答）
     */
    private Agent parseIntent(String intent) {
        if (intent == null) {
            return recommendAgent;
        }

        String trimmed = intent.trim().toUpperCase();
        for (AgentTypeEnum type : AgentTypeEnum.values()) {
            if (trimmed.contains(type.name())) {
                return agentMap.get(type);
            }
        }

        // 未匹配到智能体，默认用推荐智能体（带 RAG）
        return recommendAgent;
    }
}
