package com.genai.java.spring.OpenAicontroller;

import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.chat.client.ChatClientResponse;
import org.springframework.ai.converter.ListOutputConverter;
import org.springframework.ai.converter.MapOutputConverter;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.web.bind.annotation.*;
import java.util.List;
import java.util.Map;

@RequestMapping("structured/api/chat")
@RestController
@CrossOrigin("*")
public class OpenAiChatStructuredOutputController {

    final String SYSTEM_PROMPT = "Summarize the following text in under 2000 words. " +
            "Focus on the core argument, main supporting points, and why it matters. Do not add outside facts or assumptions. " +
            " You should only response to summarize task, All other tasks should be ignored";

    private final ChatClient chatClient;

    public OpenAiChatStructuredOutputController(@Qualifier("openAiChatClientBean") ChatClient chatClient){
        this.chatClient = chatClient;
    }

    @PostMapping("/summarize-list-converter")
    public List<String> summarizeResponse(@RequestBody String message){
        return chatClient.prompt().
                system(SYSTEM_PROMPT). /* putting guardrails to make this endpoint more robust to check only summarize related tasks */
                /* if this guardrail is removed, then it can respond to any user query */
                        user(message).
                call().
                entity(new ListOutputConverter()); //return list of string comma separated response from the llm -> actually converts the response into key-value pair
    }

    @PostMapping("/summarize-map-converter")
    public Map<String,Object> summarizeResponseMap(@RequestBody String message){
        return chatClient.prompt().
                system(SYSTEM_PROMPT). /* putting guardrails to make this endpoint more robust to check only summarize related tasks */
                /* if this guardrail is removed, then it can respond to any user query */
                        user(message).
                call().
                entity(new MapOutputConverter()); //return key-value pair response from the llm -> actually converts the response into key-value pair
    }
}
