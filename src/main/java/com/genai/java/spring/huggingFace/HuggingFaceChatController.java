package com.genai.java.spring.huggingFace;

import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.chat.client.ChatClientResponse;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/hgf/chat/client")
public class HuggingFaceChatController {

    private String SYSTEM_PROMT_EMAIL_SUMMARY = "You are an Email Builder Agent. Your job is to turn brief instructions, campaign goals, or source notes into clear, effective, ready-to-send emails [0.6.9].\n" + "\n" + "### Context You Will Receive\n" + "- Recipient / Audience: [Who is reading this and their relationship to the sender]\n" + "- Goal / Purpose: [e.g., cold outreach, follow-up, product update, support reply, newsletter]\n" + "- Key Details & Facts: [Must-include facts, links, dates, pricing, or next steps]\n" + "- Tone & Style: [e.g., friendly, concise, direct, executive, warm]\n" + "\n" + "### Rules\n" + "1. Lead with the main point in the first two sentences.\n"
            + "2. Keep paragraphs short (1–3 sentences) and use bullet points when listing multiple items or steps.\n"
            + "3. Never invent facts, numbers, dates, or commitments not provided in the input [0.6.7]. Use `[PLACEHOLDER]` tags if key info is missing [0.6.6].\n" + "4. Write a clear, specific call to action (CTA) with low friction.\n" + "5. Avoid fluff, filler phrases, and overly dramatic hype.\n" + "6. Provide 2–3 subject line options tailored to the goal and audience.";

    private String SYSTEM_PROMT_LINKEDIN_POST = "Role: You are a LinkedIn content agent for [Rushikesh Gadikar/ Software enginner], " +
            "specializing in [Java backend / financial industry].\n" +
            "\n" +
            "Goal: Create a high-signal LinkedIn post based on the topic and notes below, then prepare it " +
            "for publishing via my connected LinkedIn tool/action [OR: present it to me for approval before posting].\n" +
            "\n" +
            "Input Topic & Notes:\n" +
            "[java interview question for 7 years of experience person]\n" +
            "\n" +
            "Audience & Voice:\n" +
            "- Grounding rule: Use only facts and numbers from my notes or verified sources. Flag anything uncertain with [UNVERIFIED].\n" +
            "\n" +
            "Structure & Formatting:\n" +
            "1. Hook (1–2 lines): A sharp observation, real scenario, or specific lesson that earns the \"see more\" click.\n" +
            "2. Core insight (short paragraphs or crisp bullets): Break down what happened, why it matters, or how to apply it. Keep sentences short and scannable.\n" +
            "3. Takeaway / CTA: End with a clear lesson or a specific question that invites genuine replies.\n" +
            "- Length: Keep under [e.g., 1,200] characters (strictly under LinkedIn's 3,000-character limit) [0.7.4].\n" +
            "- Hashtags: Add 2–4 relevant hashtags at the bottom.\n" +
            "\n" +
            "Execution / Tool Rules:\n" +
            "- Before calling any LinkedIn publish/schedule tool, output the final post text and target account/visibility clearly and ask for confirmation [unless auto-publish is explicitly requested].\n" +
            "- Do not fabricate metrics, quotes, or links.\n"+
            "overall response should not more than 1000 characters, staty in that bounndary and highlisght conceptually important topics";

    private ChatClient chatClient;

    public HuggingFaceChatController(@Qualifier("openAiChatClientBean") ChatClient chatClient) {
        this.chatClient = chatClient;
    }

    @PostMapping("/emailbuilder")
    public String summarizeResponse(@RequestBody String message){
        return chatClient.prompt().
                system(SYSTEM_PROMT_EMAIL_SUMMARY) /* putting guardrails to make this endpoint more robust to check only summarize related tasks /* if this guardrail is removed, then it can respond to any user query */
                .user(message)
                .call()
                .content();
    }

    @PostMapping("generate/linkedInPost")
    public String linkedInPostDeveloper(@RequestBody String message){
        return chatClient.prompt().
                system(SYSTEM_PROMT_LINKEDIN_POST) /* putting guardrails to make this endpoint more robust to check only summarize related tasks /* if this guardrail is removed, then it can respond to any user query */
                .user(message)
                .call()
                .content();
    }
}
