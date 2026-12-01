package com.adityasingh.agent.config;

import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.chat.client.advisor.SimpleLoggerAdvisor;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class AIConfig {

    @Bean
    public ChatClient chatClient(ChatClient.Builder chatClientBuilder, ModelCallLimitAdvisor modelCallLimitAdvisor) {
        return chatClientBuilder
                .defaultAdvisors(new SimpleLoggerAdvisor(), modelCallLimitAdvisor)
                .build();
    }
}
