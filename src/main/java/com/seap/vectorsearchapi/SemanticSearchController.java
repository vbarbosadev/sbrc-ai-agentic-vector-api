package com.seap.vectorsearchapi;

import org.springframework.ai.vectorstore.SearchRequest;
import org.springframework.ai.vectorstore.VectorStore;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/search")
public class SemanticSearchController {
    private final VectorStore vectorStore;

    public SemanticSearchController(VectorStore vectorStore) {
        this.vectorStore = vectorStore;
    }

    @GetMapping
    public List<SearchResult> search(@RequestParam String query){
        var results = vectorStore.similaritySearch(
                SearchRequest.builder().query(query)
                        .topK(3)
                        .similarityThreshold(0.5).build()
        );

        return results.stream()
                .map(doc -> {
                    Object distanceObj = doc.getMetadata().get("distance");

                    double score = 0.0;

                    if (distanceObj instanceof Number) {
                        double distanceVal =  ((Number) distanceObj).doubleValue();

                        score = 1.0 - distanceVal;
                    }

                    return new SearchResult(
                            doc.getFormattedContent(),
                            score,
                            doc.getMetadata()
                    );
                }).toList();



    }
}
