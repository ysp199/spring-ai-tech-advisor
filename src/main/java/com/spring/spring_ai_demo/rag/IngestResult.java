package com.spring.spring_ai_demo.rag;

import java.util.List;

public record IngestResult(
        int documentsIndexed,
        List<String> titles
) {

}
