package com.spring.spring_ai_demo.advisors;

import org.springframework.ai.chat.client.ChatClientRequest;
import org.springframework.ai.chat.client.ChatClientResponse;
import org.springframework.ai.chat.client.advisor.api.AdvisorChain;
import org.springframework.ai.chat.client.advisor.api.BaseAdvisor;
import org.springframework.ai.chat.prompt.Prompt;

public class CustomPersonaAdvisor implements BaseAdvisor {

    private final int order;
    private final String persona;

    public CustomPersonaAdvisor(int order, String persona) {
        this.order = order;
        this.persona = persona;
    }

    @Override
    public ChatClientRequest before(ChatClientRequest chatClientRequest, AdvisorChain advisorChain) {
        Prompt augmentedPrompt = chatClientRequest.prompt()
                .augmentSystemMessage("You are " + persona
                        + ". Stay in character while answering. Answer in 2 lines max.");

        return chatClientRequest.mutate()
                .prompt(augmentedPrompt)
                .build();
    }

    @Override
    public ChatClientResponse after(ChatClientResponse chatClientResponse, AdvisorChain advisorChain) {
        return chatClientResponse;
    }

    @Override
    public int getOrder() {
        return this.order;
    }
}
