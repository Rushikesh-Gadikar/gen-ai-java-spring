package com.genai.java.spring.config;

import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.openai.OpenAiChatModel;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class OpenAiChatClient {

    /*this can be upgraded to use different beanns of different AI models
    need to add required dependency and create bean of required type*/

    @Bean("openAiChatClientBean")
    public ChatClient getChatClient(OpenAiChatModel OpenAiChatModel){
        return ChatClient.builder(OpenAiChatModel).build();
    }
}
