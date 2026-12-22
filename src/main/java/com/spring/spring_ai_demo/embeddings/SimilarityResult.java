package com.spring.spring_ai_demo.embeddings;

public record SimilarityResult(
        String text1,
        String text2,
        double similarity
) {
}
