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

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Map;

/**
 * 课程咨询智能体
 * 回答用户关于课程内容、难度、适合人群等问题
 */
@Slf4j
@Component
public class ConsultAgent extends AbstractAgent {

    private final SystemPromptConfig promptConfig;
    private final CourseTools courseTools;
    private final VectorStore vectorStore;

    public ConsultAgent(ChatClient.Builder chatClientBuilder, ChatMemory chatMemory,
                        SystemPromptConfig promptConfig, CourseTools courseTools,
                        VectorStore vectorStore) {
        super(chatClientBuilder, chatMemory);
        this.promptConfig = promptConfig;
        this.courseTools = courseTools;
        this.vectorStore = vectorStore;
    }

    @Override
    public AgentTypeEnum getAgentType() {
        return AgentTypeEnum.CONSULT;
    }

    @Override
    public String systemMessage() {
        // 替换 {now} 占位符为当前时间
        return promptConfig.getConsultAgent()
                .replace("{now}", LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss")));
    }

    @Override
    public Object[] tools() {
        return new Object[]{courseTools};
    }

    @Override
    public List<Advisor> advisors() {
        return List.of(new QuestionAnswerAdvisor(vectorStore));
    }
}
