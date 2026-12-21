package com.spring.spring_ai_demo.advisors;

import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.chat.client.advisor.SafeGuardAdvisor;
import org.springframework.ai.chat.client.advisor.SimpleLoggerAdvisor;
import org.springframework.ai.chat.memory.ChatMemoryRepository;
import org.springframework.ai.chat.memory.MessageWindowChatMemory;
import org.springframework.ai.session.InMemorySessionRepository;
import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import reactor.core.publisher.Flux;

@RestController
@RequestMapping("/api/advisors")
public class AdvisorsDemo {

    private final ChatClient chatClient;
    private final SimpleLoggerAdvisor loggerAdvisor;
    private final SafeGuardAdvisor safeGuardAdvisor;

    public AdvisorsDemo(ChatClient chatClient, SimpleLoggerAdvisor loggerAdvisor,
                        SafeGuardAdvisor safeGuardAdvisor) {
        this.chatClient = chatClient;
        this.loggerAdvisor = loggerAdvisor;
        this.safeGuardAdvisor = safeGuardAdvisor;
    }

    @GetMapping("/logging")
    public String simpleLoggerAdvisor(@RequestParam String topic){
        return chatClient.prompt()
                .user("""
                        Tell me a fun fact about %s in two lines only."""
                        .formatted(topic))
                .advisors(loggerAdvisor)
                .call()
                .content();
    }

    @GetMapping("/safeguard")
    public String safeguardAdvisor(@RequestParam String topic){
        return chatClient.prompt()
                .user("""
                        Tell me a fun fact about %s in two lines only."""
                        .formatted(topic))
                .advisors(safeGuardAdvisor)
                .call()
                .content();
    }

    @GetMapping("/custom-persona")
    public String customPersonaAdvisor(@RequestParam String persona,
                                       @RequestParam String question){
        return chatClient.prompt()
                .user(question)
                .advisors(new CustomPersonaAdvisor(0, persona))
                .call()
                .content();
    }

    @GetMapping("/disclaimer-advisor")
    public String disclaimerAdvisor(@RequestParam String question){
        return chatClient.prompt()
                .user(question)
                .advisors(new DisclaimerAdvisor(0))
                .call()
                .content();
    }

    @GetMapping(value = "/timing-advisor")
    public Flux<String> timingAdvisor(@RequestParam String question){
        return chatClient.prompt()
                .user(question)
                .advisors(new TimingAdvisor(0))
//                .call()
                .stream()
                .content();
    }

    @GetMapping("/chained")
    public String chainedAdvisors(@RequestParam String persona,
                                       @RequestParam String question){
        return chatClient.prompt()
                .user(question)
                .advisors(
                        new TimingAdvisor(0),
                        new CustomPersonaAdvisor(1, persona),
                        new SimpleLoggerAdvisor(-1),
                        new DisclaimerAdvisor(3)

                )
                .call()
                .content();
    }

    @GetMapping("/stream")
    public Flux<String> streamChainedAdvisors(@RequestParam String persona,
                                  @RequestParam String question){
        return chatClient.prompt()
                .user(question)
                .advisors(
                        new TimingAdvisor(0),
                        new CustomPersonaAdvisor(1, persona),
                        new SimpleLoggerAdvisor(-1),
                        new DisclaimerAdvisor(3)

                )
                .stream()
                .content();
    }




    //ChatMemoryRepository -> SessionMemory
    //MessageWindowChatMemory
    //ChatMemoryDemo
    //InMemoryChatMemoryRepository


}
