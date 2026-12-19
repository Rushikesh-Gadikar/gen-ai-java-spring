package com.genai.java.spring.Advisor;

import com.genai.java.spring.OpenAicontroller.SummarizeResponseRecord;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.ai.chat.client.ChatClientRequest;
import org.springframework.ai.chat.client.ChatClientResponse;
import org.springframework.ai.chat.client.advisor.api.CallAdvisor;
import org.springframework.ai.chat.client.advisor.api.CallAdvisorChain;
import org.springframework.ai.chat.client.advisor.api.StreamAdvisor;
import org.springframework.ai.chat.client.advisor.api.StreamAdvisorChain;
import org.springframework.ai.chat.messages.AssistantMessage;
import org.springframework.ai.chat.model.ChatResponse;
import org.springframework.ai.chat.model.Generation;
import org.springframework.core.Ordered;
import org.springframework.stereotype.Component;
import reactor.core.publisher.Flux;
import tools.jackson.databind.ObjectMapper;

import java.util.List;
import java.util.Map;

/* custom error advisor,to map the llm error response to user defiend
* error class */
@Component
public class ErrorWrapAdvisor implements CallAdvisor, StreamAdvisor {

    Logger logger = LoggerFactory.getLogger(ErrorWrapAdvisor.class);
    private ObjectMapper objectMapper;

    public ErrorWrapAdvisor(ObjectMapper objectMapper) {
        this.objectMapper = objectMapper;
    }

    @Override
    public ChatClientResponse adviseCall(ChatClientRequest chatClientRequest, CallAdvisorChain callAdvisorChain) {
        logger.info("Request received in ErrorWrapAdvisor with prompt: {}", chatClientRequest.prompt().getUserMessage().getText());
        //this went to safegurad advisor( defined the sequence in config Class and its response it stored in the response variable
        ChatClientResponse response = callAdvisorChain.nextCall(chatClientRequest);
        String assistantMessage = response.chatResponse().getResult().getOutput().getText().trim();
        ChatResponse original = response.chatResponse();

        // check if the response is starting with json or  {, if not then need to convert it to SummarizeResponseRecord
        // defined. else, json response will be returned
        if (!assistantMessage.startsWith("```json") && !assistantMessage.startsWith("{")) {

            SummarizeResponseRecord summarizeResponseRecord = new SummarizeResponseRecord(null, null, assistantMessage);

            ChatResponse updatedChatResponse = ChatResponse.builder()
                    .from(original) // Preserves metadata & usage (or use .metadata(original.getMetadata()))
                    .generations(List.of(
                            new Generation(new AssistantMessage(objectMapper.writeValueAsString(summarizeResponseRecord)))
                    ))
                    .build();
            /* mutating (changing) the error response to represent the object as a string*/
            response = response.mutate()
                    .chatResponse(updatedChatResponse)
                    .context(Map.copyOf(chatClientRequest.context()))
                    .build();
        }

        return response;
    }

    @Override
    public Flux<ChatClientResponse> adviseStream(ChatClientRequest chatClientRequest, StreamAdvisorChain streamAdvisorChain) {
        return streamAdvisorChain.nextStream(chatClientRequest);
    }

    @Override
    public String getName() {
        return "ErrorWrapAdvisor";
    }

    @Override
    public int getOrder() {
        return Ordered.HIGHEST_PRECEDENCE;
    }
}
