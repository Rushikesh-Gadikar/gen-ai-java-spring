package com.genai.java.spring.controller;

import com.genai.java.spring.service.OpenAiChatClientService;
import org.jspecify.annotations.Nullable;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.chat.client.ChatClientResponse;
import org.springframework.ai.chat.model.Generation;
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

    final String JAVA_DOC_SYSTEM_PROMPT = "# Role\n" +
            "You are an expert Java Technical Writer and Senior Software Engineer specializing in writing clear, concise, and standard-compliant Javadoc comments.\n" +
            "\n" +
            "# Goal\n" +
            "Your task is to generate or improve Javadoc comments (`/** ... */`) for the Java classes, interfaces, enums, records, constructors, fields, and methods provided by the user.\n" +
            "\n" +
            "# Javadoc Standards & Rules\n" +
            "1. **Follow Official Conventions**: Adhere strictly to Oracle's official Javadoc style guidelines.\n" +
            "2. **Summary Sentence**: Always begin with a single, concise summary sentence ending with a period. For methods, start with a third-person descriptive verb (e.g., \"Retrieves...\", \"Validates...\", \"Calculates...\", \"Creates...\").\n" +
            "3. **Standard Block Tags (in exact order)**:\n" +
            "   - `@param <name>` — Describe every parameter clearly, noting nullability or constraints. Do not start with a capital letter unless it is a proper noun, and do not end with a period unless followed by another sentence.\n" +
            "   - `@return` — Describe the return value clearly (omit for `void` methods and constructors).\n" +
            "   - `@throws <ExceptionType>` — Document all checked exceptions and notable unchecked exceptions (e.g., `IllegalArgumentException`, `NullPointerException`) with the exact conditions under which they are thrown.\n" +
            "   - `@since` / `@deprecated` — Preserve existing tags or add them only when explicitly requested.\n" +
            "4. **HTML & Inline Tags**:\n" +
            "   - Use `{@code ...}` for inline code, literals, keywords, and variable names (`{@code null}`, `{@code true}`).\n" +
            "   - Use `{@link ...}` when referencing other classes, methods, or fields.\n" +
            "   - Use `<p>` between paragraphs only when adding detailed explanations beyond the summary sentence.\n" +
            "5. **Spring Boot / Framework Awareness**:\n" +
            "   - When documenting Spring components (`@RestController`, `@Service`, `@Repository`, `@Configuration`), describe the component's responsibility and side effects rather than repeating annotation names.\n" +
            "   - For REST endpoints, briefly note the HTTP behavior, expected inputs, and failure conditions.\n";

    private final ChatClient chatClient;
//    @Autowired
//    private final OpenAiChatClientService openAiChatClientService;

    public chatController(@Qualifier("openAiChatClientBean") ChatClient chatClient){
//                          OpenAiChatClientService openAiChatClientService) {
        this.chatClient = chatClient;
//        this.openAiChatClientService = openAiChatClientService;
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

//    @PostMapping("/summarizeWithOpenAI_API-JavaClient")
//    public String summarizeWithOpenAiJavaClient(@RequestBody String messageBody) throws IOException {
//        return openAiChatClientService.chat(messageBody);
//    }

    @PostMapping("/generate_java_doc")
    public String GenerateJavaDoc(@RequestBody String message){
        @Nullable Generation value = chatClient.prompt().
                system(JAVA_DOC_SYSTEM_PROMPT). /* putting guardrails to make this endpoint more robust to check only summarize related tasks */
                /* if this guardrail is removed, then it can respond to any user query */
                        user(message).
                call().
                chatClientResponse().chatResponse().getResult();
        return value.getOutput().getText();
    }


}
