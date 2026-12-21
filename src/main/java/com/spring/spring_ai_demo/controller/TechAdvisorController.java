package com.spring.spring_ai_demo.controller;

import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.session.advisor.SessionAdvisors;
import org.springframework.ai.chat.messages.AssistantMessage;
import org.springframework.ai.chat.messages.Message;
import org.springframework.ai.chat.messages.SystemMessage;
import org.springframework.ai.chat.messages.UserMessage;
import org.springframework.ai.chat.prompt.Prompt;
import org.springframework.ai.chat.prompt.PromptTemplate;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.io.Resource;
import org.springframework.stereotype.Repository;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/advisor")
public class TechAdvisorController {

    //SystemMessage
    //UserMessage
    //AssistantMessage
    //Message

    private final ChatClient chatClient;
    private final ChatClient chatClientWithDefaultPersona;

    @Value("classpath:/prompts/recipe-prompt.st")
    private Resource recipePrompt;

    public TechAdvisorController(ChatClient chatClient, ChatClient.Builder chatClientBuilder
) {        this.chatClient = chatClient;
        this.chatClientWithDefaultPersona = chatClientBuilder.
                defaultSystem("You are a master quiz maker. Create quizzes on any topic.")
                .build();
    }

    @GetMapping
    public String advice(){
        return chatClient.prompt()
                .user("Explain Spring Boot in simple terms.")
                .call()
                .content();
    }

    @GetMapping("/prompt-variable")
    public String promptVariables(@RequestParam String language,
                                  @RequestParam String task){
        PromptTemplate promptTemplate = new PromptTemplate("""
                Write a short {language} code snippet that demonstrates how to {task}.
                Include comments explaining each step.
                """);
        Prompt prompt = promptTemplate.create(Map.of(
                "language", language,
                "task", task
        ));

        return "<pre>" + chatClient
                .prompt(prompt)
                .call()
                .content() + "<pre>";
    }

    @GetMapping("/inline-prompt-template")
    public String inlinePromptTemplate(@RequestParam String language,
                                  @RequestParam String task){
//        PromptTemplate promptTemplate = new PromptTemplate("""
//                Write a short {language} code snippet that demonstrates how to {task}.
//                Include comments explaining each step.
//                """);
//        Prompt prompt = promptTemplate.create(Map.of(
//                "language", language,
//                "task", task
//        ));

        return "<pre>" + chatClient.prompt()
                .user(u -> u.text("""
                Write a short {language} code snippet that demonstrates how to {task}.
                Include comments explaining each step.
                """)
                        .param("language", language)
                        .param("task", task)
                )
                .call()
                .content() + "<pre>";
    }

    @GetMapping("/external-prompt-file")
    public String externalPromptFile(@RequestParam String ingredient){
        PromptTemplate promptTemplate = new PromptTemplate(recipePrompt);
        Prompt prompt = promptTemplate
                .create(
                        Map.of("ingredient", ingredient)
                );
        return "<pre>" + chatClient.prompt(prompt).call().content() + "<pre>";
    }

    @GetMapping("/system-prompt")
    public String systemPrompts(@RequestParam String persona,
                                @RequestParam String question){
        return chatClient.prompt()
                .system("You are a " +persona + " Expert")
                .user(question)
                .call()
                .content();
    }

    @GetMapping("/quiz")
    public String quiz(@RequestParam String topic) {
        return chatClientWithDefaultPersona.prompt()
                .user("Create a quiz about " + topic + ". Include questions and answers.")
                .call()
                .content();
    }

    @GetMapping("/conversation-history")
    public String conversationHistory(@RequestParam String followUpQuestion){
        Message systemMessage = new SystemMessage("You are a helpful Java Tutor");
        Message userMessage = new UserMessage("What is a Java Record?");

        Message priorReply = new AssistantMessage("A Java record is a short way to write a class that only holds data that cannot be changed after creation.");

        Message newUserMessage = new UserMessage(followUpQuestion);

        Prompt prompt = new Prompt(List.of(systemMessage, userMessage, priorReply, newUserMessage));

        return chatClient.prompt(prompt)
                .call()
                .content();
    }


}
