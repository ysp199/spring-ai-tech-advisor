package com.spring.spring_ai_demo.dto;

import org.springframework.ai.session.Session;

import java.time.Instant;
import java.util.List;
import java.util.Map;

public record SessionDto(
        String id,
        Map<String, Object> metadata,
        Instant createdAt,
        Instant expiresAt) {

    public static SessionDto from(Session session) {
        return new SessionDto(
                session.id(),
                session.metadata(),
                session.createdAt(),
                session.expiresAt()
        );
    }
}

