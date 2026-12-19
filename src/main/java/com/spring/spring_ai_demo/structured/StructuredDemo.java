package com.spring.spring_ai_demo.structured;

import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.chat.prompt.Prompt;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/structured")
public class StructuredDemo {

    private final ChatClient chatClient;

    public StructuredDemo(ChatClient chatClient) {
        this.chatClient = chatClient;
    }

    @GetMapping("/course-summary")
    public CourseSummary courseSummary(@RequestParam String topic){
        String prompt = """
                Create a course summary for a beginner-friendly course on "%s".
                Include a title, the difficulty level, a list of 4-6 learning objectives,
                and the estimated number of hours to complete the course.
                """.formatted(topic);
        return chatClient.prompt()
                .user(prompt)
                .call()
                .entity(CourseSummary.class);

        /*
        * BeanOutputConverter
        * ListOutputConverter
        * MapOutputConverter
        *
        * */
    }


}
