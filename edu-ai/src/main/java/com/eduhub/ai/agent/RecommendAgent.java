package com.eduhub.ai.agent;

import com.eduhub.ai.config.SystemPromptConfig;
import com.eduhub.ai.enums.AgentTypeEnum;
import com.eduhub.ai.tools.CourseTools;
import lombok.extern.slf4j.Slf4j;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.chat.client.advisor.api.Advisor;
import org.springframework.ai.chat.client.advisor.vectorstore.QuestionAnswerAdvisor;
import org.springframework.ai.chat.memory.ChatMemory;
import org.springframework.ai.vectorstore.VectorStore;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Map;

/**
 * 课程推荐智能体
 * 基于 RAG（向量检索 + LLM）推荐课程
 */
@Slf4j
@Component
public class RecommendAgent extends AbstractAgent {

    private final SystemPromptConfig promptConfig;
    private final CourseTools courseTools;
    private final VectorStore vectorStore;

    public RecommendAgent(ChatClient.Builder chatClientBuilder, ChatMemory chatMemory,
                          SystemPromptConfig promptConfig, CourseTools courseTools,
                          VectorStore vectorStore) {
        super(chatClientBuilder, chatMemory);
        this.promptConfig = promptConfig;
        this.courseTools = courseTools;
        this.vectorStore = vectorStore;
    }

    @Override
    public AgentTypeEnum getAgentType() {
        return AgentTypeEnum.RECOMMEND;
    }

    @Override
    public String systemMessage() {
        return promptConfig.getRecommendAgent();
    }

    @Override
    public Object[] tools() {
        return new Object[]{courseTools};
    }

    @Override
    public List<Advisor> advisors() {
        return List.of(new QuestionAnswerAdvisor(vectorStore));
    }

    @Override
    public Map<String, Object> advisorParams() {
        return Map.of();
    }

    @Override
    public Map<String, Object> toolContext() {
        // 传递用户ID等上下文信息给工具
        return Map.of("requestId", generateRequestId());
    }
}
