package com.eduhub.ai.config;

import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.chat.memory.ChatMemory;
import org.springframework.ai.chat.memory.MessageWindowChatMemory;
import org.springframework.ai.embedding.EmbeddingModel;
import org.springframework.ai.vectorstore.VectorStore;
import org.springframework.ai.vectorstore.redis.RedisVectorStore;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import redis.clients.jedis.JedisPooled;

/**
 * Spring AI 配置
 * 构建 ChatClient，配置记忆、日志等默认 Advisor
 */
@Configuration
public class SpringAiConfig {

    /**
     * ChatClient 构建器
     * 各智能体通过此 Builder 构建自己的 ChatClient 实例
     */
    @Bean
    public ChatClient.Builder chatClientBuilder(org.springframework.ai.chat.model.ChatModel chatModel,
                                                 ChatMemory chatMemory) {
        return ChatClient.builder(chatModel)
                .defaultAdvisors(
                        new org.springframework.ai.chat.client.advisor.SimpleLoggerAdvisor(),
                        org.springframework.ai.chat.client.advisor.MessageChatMemoryAdvisor.builder(chatMemory).build()
                );
    }

    /**
     * 会话记忆：基于消息窗口，最多保留 100 条消息
     */
    @Bean
    public ChatMemory chatMemory() {
        return MessageWindowChatMemory.builder()
                .maxMessages(100)
                .build();
    }

    /**
     * Redis VectorStore — 手动注册，规避 Lettuce/Jedis 自动配置冲突
     */
    @Bean
    public VectorStore vectorStore(EmbeddingModel embeddingModel,
                                   @Value("${spring.data.redis.host:localhost}") String host,
                                   @Value("${spring.data.redis.port:6379}") int port,
                                   @Value("${spring.ai.vector.redis.index:course-embedding}") String index,
                                   @Value("${spring.ai.vector.redis.prefix:course:}") String prefix) {
        JedisPooled jedisPooled = new JedisPooled(host, port);
        return RedisVectorStore.builder(jedisPooled, embeddingModel)
                .indexName(index)
                .prefix(prefix)
                .initializeSchema(false)
                .build();
    }
}
