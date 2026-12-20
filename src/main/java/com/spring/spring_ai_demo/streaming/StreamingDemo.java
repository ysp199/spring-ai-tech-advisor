package com.spring.spring_ai_demo.streaming;

import org.springframework.ai.chat.client.ChatClient;
import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import reactor.core.publisher.Flux;

@RestController
@RequestMapping("/api/streaming")
public class StreamingDemo {

    private final ChatClient chatClient;

    public StreamingDemo(ChatClient chatClient) {
        this.chatClient = chatClient;
    }

    @GetMapping(value = "/stream", produces = MediaType.TEXT_EVENT_STREAM_VALUE)
    public Flux<String> funFacts(@RequestParam String topic){
        String prompt = """
                Write 5 fun fatcs about %s, one per line.
                """.formatted(topic);
        return chatClient.prompt()
                .user(prompt)
                .stream()
                .content();
    }
}
