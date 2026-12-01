package com.adityasingh.agent.dto;

import java.util.List;

// The part of Tavily's JSON reply that we use. Other fields are ignored
public record SearchResponse(
        List<SearchResult> results
) {
}
