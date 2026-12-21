package com.spring.spring_ai_demo.dto;

import java.util.List;

public record SessionDetails(SessionDto session, List<MessageDto> messages) {}
