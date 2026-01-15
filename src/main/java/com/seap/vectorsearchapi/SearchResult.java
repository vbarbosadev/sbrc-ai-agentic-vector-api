package com.seap.vectorsearchapi;

import java.util.Map;

public record SearchResult(
        String content,
        Double score,
        Map<String, Object> metadata
) {}
