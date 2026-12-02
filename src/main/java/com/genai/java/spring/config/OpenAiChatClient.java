package com.genai.java.spring.config;

import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.openai.OpenAiChatModel;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class OpenAiChatClient {

    @Bean("openAiChatClientBean")
    public ChatClient getChatClient(OpenAiChatModel OpenAiChatModel){
        return ChatClient.builder(OpenAiChatModel).build();
    }
}
