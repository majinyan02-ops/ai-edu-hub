package com.eduhub.ai.agent;

import com.eduhub.ai.config.SystemPromptConfig;
import com.eduhub.ai.enums.AgentTypeEnum;
import lombok.extern.slf4j.Slf4j;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.chat.memory.ChatMemory;
import org.springframework.stereotype.Component;

/**
 * 意图路由智能体
 * 负责分析用户输入，判断意图并路由到对应智能体
 */
@Slf4j
@Component
public class RouteAgent extends AbstractAgent {

    private final SystemPromptConfig promptConfig;

    public RouteAgent(ChatClient.Builder chatClientBuilder, ChatMemory chatMemory,
                      SystemPromptConfig promptConfig) {
        super(chatClientBuilder, chatMemory);
        this.promptConfig = promptConfig;
    }

    @Override
    public AgentTypeEnum getAgentType() {
        return AgentTypeEnum.ROUTE;
    }

    @Override
    public String systemMessage() {
        return promptConfig.getRouteAgent();
    }
}
