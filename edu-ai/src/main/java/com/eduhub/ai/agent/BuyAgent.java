package com.eduhub.ai.agent;

import com.eduhub.ai.config.SystemPromptConfig;
import com.eduhub.ai.enums.AgentTypeEnum;
import com.eduhub.ai.tools.OrderTools;
import lombok.extern.slf4j.Slf4j;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.chat.memory.ChatMemory;
import org.springframework.stereotype.Component;

import java.util.Map;

/**
 * 购买引导智能体
 * 引导用户完成课程购买流程
 */
@Slf4j
@Component
public class BuyAgent extends AbstractAgent {

    private final SystemPromptConfig promptConfig;
    private final OrderTools orderTools;

    public BuyAgent(ChatClient.Builder chatClientBuilder, ChatMemory chatMemory,
                    SystemPromptConfig promptConfig, OrderTools orderTools) {
        super(chatClientBuilder, chatMemory);
        this.promptConfig = promptConfig;
        this.orderTools = orderTools;
    }

    @Override
    public AgentTypeEnum getAgentType() {
        return AgentTypeEnum.BUY;
    }

    @Override
    public String systemMessage() {
        return promptConfig.getBuyAgent();
    }

    @Override
    public Object[] tools() {
        return new Object[]{orderTools};
    }

    @Override
    public Map<String, Object> toolContext() {
        return Map.of("requestId", generateRequestId());
    }
}
