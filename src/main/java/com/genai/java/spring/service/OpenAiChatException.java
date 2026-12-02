package com.genai.java.spring.service;

public class OpenAiChatException extends RuntimeException {

    public OpenAiChatException() {
    }

    public OpenAiChatException(String message) {
        super(message);
    }

    public OpenAiChatException(String message, Throwable cause) {
        super(message, cause);
    }
}
