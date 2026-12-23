package com.spring.spring_ai_demo.embeddings;

public record DocumentResult(
        String id,
        String text,
        double score
) {
}
