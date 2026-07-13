package com.eduhub.ai.config;

import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.stereotype.Component;

/**
 * 系统提示词配置
 * 从 application.yml 加载四个智能体的提示词
 */
@Data
@Component
@ConfigurationProperties(prefix = "tj.ai.prompts")
public class SystemPromptConfig {

    /** 意图路由智能体提示词 */
    private String routeAgent;

    /** 课程推荐智能体提示词 */
    private String recommendAgent;

    /** 课程咨询智能体提示词 */
    private String consultAgent;

    /** 购买引导智能体提示词 */
    private String buyAgent;
}
