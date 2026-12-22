package com.spring.spring_ai_demo.embeddings;

public record EmbeddingResult(
        String text,
        int dimensions,
        float[] vector
) {
}
