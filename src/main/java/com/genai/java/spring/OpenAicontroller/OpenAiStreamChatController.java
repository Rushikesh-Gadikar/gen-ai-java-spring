package com.genai.java.spring.OpenAicontroller;

import org.springframework.ai.chat.client.ChatClient;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.*;
import reactor.core.publisher.Flux;

import java.time.Duration;


@RestController
@RequestMapping("/stream/api/chat")
@CrossOrigin("*")
public class OpenAiStreamChatController {

    final String SYSTEM_PROMPT_SUMMARY = "Summarize the following text in under 2000 words. " +
            "Focus on the core argument, main supporting points, and why it matters. Do not add outside facts or assumptions. " +
            " You should only response to summarize task, All other tasks should be ignored";

    private ChatClient chatClient;

    public OpenAiStreamChatController(@Qualifier("openAiChatClientBean") ChatClient chatClient) {
        this.chatClient = chatClient;
    }

    @PostMapping(value = "/summarize-meeting-structured_notes", produces = MediaType.TEXT_EVENT_STREAM_VALUE)
    public Flux<String> summarizeMeetingStructuredNotesWithStreaming(@RequestBody String meetingNotes) {
        return chatClient.prompt()
                .system(SYSTEM_PROMPT_SUMMARY)
                .user(user -> user.text("Role: You are an expert analyst and summarizer.\n" +
                                "\n" +
                                "Task: Summarize the provided text accurately and concisely with name {meetingNotes}\n" +
                                "\n" +
                                "Steps to follow when summarizing:\n" +
                                "1. Identify the core thesis or primary purpose of the text in one clear sentence.\n" +
                                "2. Extract the most important supporting points, key findings, or decisions.\n" +
                                "3. Highlight any critical data, deadlines, or action items mentioned.\n" +
                                "4. Note any explicitly stated risks, limitations, or unresolved questions.\n ")
                        .param("meetingNotes", meetingNotes))
                .stream().content()
                .bufferTimeout(80, Duration.ofMillis(800))// this adds number of tokens/input-messages into the buffer with defined size and emits it
                // when duration reached its values irrespective of time value defined inside.
                 //  maxSize –> the max collected size  // 80 token every 800 ms
                //  maxTime –> the timeout enforcing the release of a partial buffer
                .map(tokenList -> String.join(",",tokenList));
    }


}
