package com.adityasingh.agent.dto;

// One search result. "content" is Tavily's name for the short snippet
public record SearchResult(
        String title,
        String url,
        String content
) {
}
