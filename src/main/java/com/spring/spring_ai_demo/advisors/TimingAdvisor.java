package com.spring.spring_ai_demo.advisors;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.ai.chat.client.ChatClientRequest;
import org.springframework.ai.chat.client.ChatClientResponse;
import org.springframework.ai.chat.client.advisor.api.CallAdvisor;
import org.springframework.ai.chat.client.advisor.api.CallAdvisorChain;
import org.springframework.ai.chat.client.advisor.api.StreamAdvisor;
import org.springframework.ai.chat.client.advisor.api.StreamAdvisorChain;
import reactor.core.publisher.Flux;

public class TimingAdvisor implements CallAdvisor, StreamAdvisor {

    private final int order;
    private static final Logger logger = LoggerFactory.getLogger(TimingAdvisor.class);

    public TimingAdvisor(int order) {
        this.order = order;
    }

    @Override
    public ChatClientResponse adviseCall(ChatClientRequest chatClientRequest,
                                         CallAdvisorChain callAdvisorChain) {
        long start = System.currentTimeMillis();
        ChatClientResponse clientResponse = callAdvisorChain.nextCall(chatClientRequest);
        logger.info("[TimeingAdvisor] call tool {} ms", System.currentTimeMillis() - start);
        return clientResponse;
    }

    @Override
    public String getName() {
        return "TimingAdvisor";
    }

    @Override
    public int getOrder() {
        return this.order;
    }

    @Override
    public Flux<ChatClientResponse> adviseStream(ChatClientRequest chatClientRequest,
                                                 StreamAdvisorChain streamAdvisorChain) {
        long start = System.currentTimeMillis();
        return streamAdvisorChain
                .nextStream(chatClientRequest)
                .doOnComplete(() -> {
                    logger.info("[TimingAdvisor] stream took {} ms", System.currentTimeMillis() - start);
                });


    }
}
