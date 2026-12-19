package com.spring.spring_ai_demo.controller;

import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.chat.prompt.Prompt;
import org.springframework.ai.chat.prompt.PromptTemplate;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.io.Resource;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.Map;


/*
* - Role Prompting
* - Output Constraints
* - Few-shot Prompting
* - Structured Prompting
* - Prompt Security Awareness
*
* */
@RestController
@RequestMapping("/prompting")
public class PromptingTechniquesController {

    private final ChatClient chatClient;

    @Value("classpath:/prompts/few-shot.st")
    private Resource fewShot;

    public PromptingTechniquesController(ChatClient chatClient) {
        this.chatClient = chatClient;
    }

    @GetMapping("/json-output")
    public String jsonOutput(@RequestParam String dish) {
        return chatClient.prompt()
                .user("Give me approximate nutrition facts for " + dish + ". "
                        + "Respond with ONLY a JSON object, no extra text and no markdown code fences. "
                        + "The JSON object must have exactly these fields: dish (string), calories (number), "
                        + "protein_grams (number), carbs_grams (number), fat_grams (number).")
                .call()
                .content();
    }

    @GetMapping("/few-shot")
    public String fewShotPrompting(@RequestParam String review) {
        PromptTemplate promptTemplate = new PromptTemplate(fewShot);

        Prompt prompt= promptTemplate.create(Map.of(
                "review", review
        ));

        return chatClient.prompt(prompt)
                .call()
                .content();
    }

    @GetMapping("/structured-output")
    public String structuredPrompt(){
        return chatClient.prompt("""
        A customer says: "I ordered a size L but received a size M, and I need it for an event this weekend."

        Work through this step by step:
        1. Identify the customer's core problem.
        2. Identify any time constraint.
        3. Decide the best resolution (replacement, refund, or expedited exchange).
        4. Write a short, friendly reply to the customer based on your decision.

        Only show the final reply from step 4 in your response.
        """)
                .call()
                .content();
    }

    @GetMapping("/chained-blog-post")
    public String chainedBlogPost(@RequestParam String topic) {
        String outline = chatClient.prompt()
                .user("Create a short 3-point outline for a blog post about " + topic + ". "
                        + "Respond with just the 3 points, one per line, no extra commentary.")
                .call()
                .content();

        String blogPost = chatClient.prompt()
                .user(u -> u.text("""
                    Expand the following outline into a short blog post, with roughly one
                    paragraph per point.

                    Outline:
                    {outline}
                    """)
                        .param("outline", outline))
                .call()
                .content();

        return """
            --- Step 1 output: outline ---
            %s

            --- Step 2 output: expanded blog post (built from step 1's output) ---
            %s
            """.formatted(outline, blogPost);
    }


}
