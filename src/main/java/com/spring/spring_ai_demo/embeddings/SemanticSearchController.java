package com.spring.spring_ai_demo.embeddings;

import jakarta.annotation.PostConstruct;
import org.springframework.ai.document.Document;
import org.springframework.ai.embedding.EmbeddingModel;
import org.springframework.ai.vectorstore.SimpleVectorStore;
import org.springframework.ai.vectorstore.VectorStore;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/semantic-search")
public class SemanticSearchController {

    private final EmbeddingModel embeddingModel;
    private final VectorStore vectorStore;

    public SemanticSearchController(EmbeddingModel embeddingModel, VectorStore vectorStore) {
        this.embeddingModel = embeddingModel;
        this.vectorStore = vectorStore;
    }
    @PostConstruct
    void seed(){
        vectorStore.add(List.of(
                new Document("Spring AI provides a unified Java API for interacting with AI language models"),
                new Document("ChatClient is the main interface for sending prompts and receiving responses from AI"),
                new Document("Advisors in Spring AI intercept and modify prompts and responses in a chain"),
                new Document("VectorStore stores document embeddings for semantic similarity search"),
                new Document("EmbeddingModel converts text into high-dimensional numerical vectors called embeddings"),
                new Document("RAG stands for Retrieval Augmented Generation: retrieve relevant docs, then generate an answer"),
                new Document("ChatMemory stores conversation history to enable multi-turn conversations"),
                new Document("PromptTemplate allows parameterized prompt construction with named variables"),
                new Document("Structured output maps AI responses directly into Java records using entity()"),
                new Document("Streaming responses use Flux to deliver tokens to the client as they are generated"),
                new Document("SimpleVectorStore is an in-memory vector store backed by a ConcurrentHashMap"),
                new Document("Cosine similarity measures the angle between two vectors: 1.0 means identical, 0.0 means unrelated")
        ));
    }

    @GetMapping("/embed")
    public EmbeddingResult embed(@RequestParam String text){
        float[] vector = embeddingModel.embed(text);
        return new EmbeddingResult(text, vector.length, vector);
    }

    @GetMapping("/similarity")
    public SimilarityResult similarity(@RequestParam String text1, @RequestParam String text2) {
        float[] vector1 = embeddingModel.embed("search_query: " + text1);
        float[] vector2 = embeddingModel.embed("search_document: " + text2);
        double similarity = SimpleVectorStore.EmbeddingMath.cosineSimilarity(vector1, vector2);
        return new SimilarityResult(text1, text2, similarity);
    }

}
