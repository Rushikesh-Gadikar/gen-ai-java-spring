package com.genai.java.spring.config;

import aQute.bnd.annotation.baseline.BaselineIgnore;
import org.springframework.ai.chat.client.ChatClient;
//import org.springframework.ai.google.genai.GoogleGenAiChatModel;
//import org.springframework.ai.huggingface.HuggingfaceChatModel;
import org.springframework.ai.ollama.OllamaChatModel;
import org.springframework.ai.openai.OpenAiChatModel;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class AiProviderConfig {

    /*this can be upgraded to use different beanns of different AI models
    need to add required dependency and create bean of required type*/

    /* now here , 2 beans are presnet in the config class . and if @Qualifier is removed from the controller
    * request body for requestmapping methods, it will create conflict, as it will find two beans which are
    * returing chatClient */

//    @Bean("openAiChatClientBean")
    @Bean("openAiChatClientBean")
//    @ConditionalOnProperty(prefix = "app.ai",name = "provider",havingValue = "openAi",matchIfMissing = true)
    public ChatClient getChatClient(OpenAiChatModel OpenAiChatModel){
        return ChatClient.builder(OpenAiChatModel).build();
    }

    @Bean("ollamaChatClientBean")
//    @ConditionalOnProperty(prefix = "app.ai",name = "provider",havingValue = "openAi",matchIfMissing = true)
    public ChatClient getOllamaClient(OllamaChatModel ollamaChatModel){
        return ChatClient.builder(ollamaChatModel).build();
    }

//    @Bean("HuggingfaceChatClientBean")
////    @ConditionalOnProperty(prefix = "app.ai",name = "provider",havingValue = "openAi",matchIfMissing = true)
//    public ChatClient getHuggingFaceClient(HuggingfaceChatModel huggingfaceChatModel){
//        return ChatClient.builder(huggingfaceChatModel).build();
//    }

    /*spring AI cannot initialize the Google GenAI client without connection credentials. */
//     @Bean("HuggingfaceChatClientBean")
////    @ConditionalOnProperty(prefix = "app.ai",name = "provider",havingValue = "vertexAi",matchIfMissing = true)
//    public ChatClient getVertexAiChatClient(GoogleGenAiChatMo vertexAiGeminiChatModel){
//        return ChatClient.builder(vertexAiGeminiChatModel).build();
//    }
}
