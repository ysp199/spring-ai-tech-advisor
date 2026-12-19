package com.spring.spring_ai_demo.structured;

import java.util.List;

public record CourseSummary(
        String title,
        String level,
        List<String> learningObjectives,
        int estimatedHours
) {}
