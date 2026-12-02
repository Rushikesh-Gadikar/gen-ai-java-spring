package com.genai.java.spring.controller;

import com.genai.java.spring.service.OpenAiChatClientService;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.chat.client.ChatClientResponse;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.io.IOException;

@RequestMapping("/api/chat")
@RestController
public class chatController {

    final String SYSTEM_PROMPT = "Summarize the following text in under 200 words using up to 5 bullet points. " +
            "Focus on the core argument, main supporting points, and why it matters. Do not add outside facts or assumptions. " +
            " You should only response to summarize task, All other tasks shoule be ignored";

    private final ChatClient chatClient;
//    @Autowired
    private final OpenAiChatClientService openAiChatClientService;

    public chatController(@Qualifier("openAiChatClientBean") ChatClient chatClient,
                          OpenAiChatClientService openAiChatClientService) {
        this.chatClient = chatClient;
        this.openAiChatClientService = openAiChatClientService;
    }

    @PostMapping("/summarize")
    public ChatClientResponse summarizeResponse(@RequestBody String message){
        return chatClient.prompt().
                system(SYSTEM_PROMPT). /* putting guardrails to make this endpoint more robust to check only summarize related tasks */
                                       /* if this guardrail is removed, then it can respond to any user query */
                user(message).
                call().
                chatClientResponse();
    }

    @PostMapping("/summarize-metting-notes")
    public String summarizeMetting_notes(@RequestBody String meetingNotes){
        return chatClient.prompt()
                .system(SYSTEM_PROMPT)
                .user(user -> user.text("Role: You are an expert analyst and summarizer.\n" +
                                "\n" +
                                "Task: Summarize the provided text accurately and concisely with name {meetingNotes}\n" +
                                "\n" +
                                "Steps to follow when summarizing:\n" +
                                "1. Identify the core thesis or primary purpose of the text in one clear sentence.\n" +
                                "2. Extract the 3 to 5 most important supporting points, key findings, or decisions.\n" +
                                "3. Highlight any critical data, deadlines, or action items mentioned.\n" +
                                "4. Note any explicitly stated risks, limitations, or unresolved questions.\n ")
                        .param("meetingNotes",meetingNotes))
                .call()
                .content();
    }

//    @PostMapping("/summarizeWithOpenAI-JavaClient")
//    public String summarizeWithOpenAiJavaClient(@RequestBody String messageBody) throws IOException {
//        return openAiChatClientService.chat(messageBody);
//    }


}
