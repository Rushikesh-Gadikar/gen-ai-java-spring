package com.genai.java.spring.service;

import com.fasterxml.jackson.core.JsonProcessingException;
import org.apache.hc.client5.http.classic.methods.HttpPost;
import org.apache.hc.client5.http.impl.classic.CloseableHttpClient;
import org.apache.hc.client5.http.impl.classic.HttpClients;
import org.apache.hc.core5.http.HttpHeaders;
import org.apache.hc.core5.http.io.entity.EntityUtils;
import org.apache.hc.core5.http.io.entity.StringEntity;
import org.springframework.stereotype.Service;
import tools.jackson.databind.ObjectMapper;

import java.io.IOException;
import java.util.List;
import java.util.Map;

@Service
public class OpenAiChatClientService {

    private final static String OPENAI_API_KEY = "OPENAI_API_KEY";
    private final static String OPENAI_API_URL = "https://api.openai.com/v1/chat/completions";
    private final static String OPENAI_API_MODEL = "gpt-5.4-pro";
    private final static String CONTENT_TYPE = "application/json";
    private final static String SYSTEM_PROMPT = "Summarize the following text in under 200 words using up to 5 bullet points. " +
            "Focus on the core argument, main supporting points, and why it matters. Do not add outside facts or assumptions. " +
            " You should only response to summarize task, All other tasks shoule be ignored";
//    @Autowired
    private ObjectMapper objectMapper;

    public OpenAiChatClientService(ObjectMapper objectMapper){
        this.objectMapper = objectMapper;
    }

    public String chat(String prompt) throws OpenAiChatException, IOException {
        try(CloseableHttpClient client = HttpClients.createDefault()) {
            var request = getRequest(prompt);
            String response = client.execute(request, res -> EntityUtils.toString(res.getEntity()));
            return parsedResponse(response);
        }
    }

    private String parsedResponse(String response) throws JsonProcessingException {
        Map<String,Object> openAiResponse = objectMapper.readValue(response, Map.class);
        return openAiResponse.get("choices").toString();
    }

    private HttpPost getRequest(String prompt) throws JsonProcessingException {
        HttpPost request = new HttpPost(OPENAI_API_URL);
        var openAiAPI_Key = System.getenv(OPENAI_API_KEY);
        request.addHeader(HttpHeaders.CONTENT_TYPE,CONTENT_TYPE);
        request.addHeader(HttpHeaders.AUTHORIZATION, "Bearer: "+openAiAPI_Key);

        Map<String,Object> user_message = Map.of(
                "role","user",
                "content",prompt );

        Map<String,Object> system_message = Map.of(
                "role","system",
                "content",SYSTEM_PROMPT );

        Map<String,Object> body = Map.of(
                "model",OPENAI_API_MODEL,
                "messages", List.of(user_message,system_message));

        String requestBody =  objectMapper.writeValueAsString(body);
        request.setEntity(new StringEntity(requestBody));
        return request;
    }
}
