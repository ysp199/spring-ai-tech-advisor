package com.spring.spring_ai_demo.controller;

import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.chat.messages.Message;
import org.springframework.ai.chat.messages.SystemMessage;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/advisor")
public class TechAdvisorController {

    //SystemMessage
    //UserMessage
    //AssistantMessage
    //Message

    private final ChatClient chatClient;

    public TechAdvisorController(ChatClient chatClient) {
        this.chatClient = chatClient;
    }

    @GetMapping
    public String advice(){
        return chatClient.prompt()
                .user("Explain Spring Boot in simple terms.")
                .call()
                .content();
    }

    @GetMapping("/conversation-history")
    public String conversationHistory(){
        Message systemMessage = new SystemMessage();
    }
}
