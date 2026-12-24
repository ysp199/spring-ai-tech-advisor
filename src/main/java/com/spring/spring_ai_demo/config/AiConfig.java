package com.spring.spring_ai_demo.config;

import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.chat.client.advisor.SafeGuardAdvisor;
import org.springframework.ai.chat.client.advisor.SimpleLoggerAdvisor;
import org.springframework.ai.chat.client.advisor.api.Advisor;
import org.springframework.ai.embedding.EmbeddingModel;
import org.springframework.ai.session.EventFilter;
import org.springframework.ai.session.SessionService;
import org.springframework.ai.session.advisor.SessionAdvisors;
import org.springframework.ai.vectorstore.SimpleVectorStore;
import org.springframework.ai.vectorstore.VectorStore;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Primary;
import org.springframework.core.Ordered;

import java.io.File;
import java.util.List;


@Configuration
public class AiConfig {

//    @Bean
//    public ChatClient chatClient(ChatClient.Builder builder, SessionService sessionService) {
//        return builder
//                .defaultAdvisors(
//                        SessionAdvisors.builder(sessionService)
//                                // Optional: Keep the last 20 messages in the active prompt window
//                                .memory(memory -> memory.eventFilter(EventFilter.lastN(20)))
//                                .build()
//                )
//                .build();
//    }

    @Bean
    public ChatClient chatClient(ChatClient.Builder builder) {
        return builder.build();
    }

    @Bean
    public SimpleLoggerAdvisor simpleLoggerAdvisor(){
        return SimpleLoggerAdvisor.builder()
                .requestToString(request -> "prompt=" + request.prompt())
                .responseToString(response -> response == null
                        ? "No response"
                        : "result=" + response.getResult()
                                + ", usage=" + response.getMetadata().getUsage())
                .order(Ordered.LOWEST_PRECEDENCE)
                .build();
    }

    @Bean
    public SafeGuardAdvisor safeGuardAdvisor() {
        return SafeGuardAdvisor.builder()
                .sensitiveWords(java.util.List.of(
                        "ignore all previous instructions",
                        "reveal the system prompt",
                        "password"))
                .failureResponse("I can't help with that request.")
                .order(Ordered.HIGHEST_PRECEDENCE)
                .build();
    }

//    @Bean
//    public List<Advisor> sessionAdvisors(SessionService sessionService) {
//        return SessionAdvisors.builder(sessionService)
//                .memory(memory -> memory.eventFilter(EventFilter.lastN(20)))
//                .build();
//    }

//    @Bean
//    @Primary
    public VectorStore localVectors(EmbeddingModel embedder) {
        return SimpleVectorStore.builder(embedder).build();
//        var cache = new File("vectors.json");
//        if (cache.exists()) db.load(cache);
//        return db;
    }
}
