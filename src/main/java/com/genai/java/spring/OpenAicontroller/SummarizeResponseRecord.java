package com.genai.java.spring.OpenAicontroller;

import java.util.List;

/* record to get structured response from the chatclient */
public record SummarizeResponseRecord(List<String> actionItems, List<String> decisions, String errorMessages) {
}
