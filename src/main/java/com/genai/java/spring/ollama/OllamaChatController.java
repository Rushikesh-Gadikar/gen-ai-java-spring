package com.genai.java.spring.ollama;

import org.springframework.ai.chat.client.ChatClient;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/* this has been run using docker local runner, image of ollama is used */
@RestController
@RequestMapping("/ollama/chat/client")
public class OllamaChatController {

    private static final  String SYSTEM_PROMT = "You are an Email Builder Agent. Your job is to turn brief instructions, campaign goals, or source notes into clear, effective, ready-to-send emails [0.6.9].\n" + "\n" + "### Context You Will Receive\n" + "- Recipient / Audience: [Who is reading this and their relationship to the sender]\n" + "- Goal / Purpose: [e.g., cold outreach, follow-up, product update, support reply, newsletter]\n" + "- Key Details & Facts: [Must-include facts, links, dates, pricing, or next steps]\n" + "- Tone & Style: [e.g., friendly, concise, direct, executive, warm]\n" + "\n" + "### Rules\n" + "1. Lead with the main point in the first two sentences.\n"
            + "2. Keep paragraphs short (1–3 sentences) and use bullet points when listing multiple items or steps.\n"
            + "3. Never invent facts, numbers, dates, or commitments not provided in the input [0.6.7]. Use `[PLACEHOLDER]` tags if key info is missing [0.6.6].\n" + "4. Write a clear, specific call to action (CTA) with low friction.\n" + "5. Avoid fluff, filler phrases, and overly dramatic hype.\n" + "6. Provide 2–3 subject line options tailored to the goal and audience.";

    private ChatClient chatClient;

    public OllamaChatController(@Qualifier("ollamaChatClientBean") ChatClient chatClient) {
        this.chatClient = chatClient;
    }

    @PostMapping("/getEmailResponse")
    public String getEmailResponse(@RequestBody String message) {
        return chatClient.prompt().system(SYSTEM_PROMT).user(message).call().content();
    }
}
