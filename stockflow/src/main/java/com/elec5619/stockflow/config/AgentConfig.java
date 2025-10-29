package com.elec5619.stockflow.config;


import com.elec5619.stockflow.tool.RedisChatMemoryStore;
import com.fasterxml.jackson.databind.ObjectMapper;
import dev.langchain4j.memory.chat.ChatMemoryProvider;
import dev.langchain4j.memory.chat.MessageWindowChatMemory;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.data.redis.core.StringRedisTemplate;

import java.time.Duration;


@Configuration
class AgentConfig {
    @Bean
    RedisChatMemoryStore chatMemoryStore(StringRedisTemplate redis, ObjectMapper mapper) {
        return new RedisChatMemoryStore(
                redis,
                mapper,
                "hf:chat:",
                Duration.ofDays(7)
        );
    }

    @Bean
    ChatMemoryProvider chatMemoryProvider(RedisChatMemoryStore store) {
        return memoryId -> MessageWindowChatMemory.builder()
                .id(memoryId.toString())
                .maxMessages(30)
                .chatMemoryStore(store)
                .build();
    }

}