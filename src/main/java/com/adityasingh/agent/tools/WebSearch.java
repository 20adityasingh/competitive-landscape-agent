package com.adityasingh.agent.tools;

import com.adityasingh.agent.dto.SearchResponse;
import com.adityasingh.agent.dto.SearchResult;
import com.adityasingh.agent.dto.ToolResult;
import com.adityasingh.agent.limiter.RunLimit;
import com.adityasingh.agent.trace.RunTrace;
import lombok.extern.slf4j.Slf4j;
import org.springframework.ai.tool.annotation.Tool;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.MediaType;
import org.springframework.http.client.SimpleClientHttpRequestFactory;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.RestClientException;
import org.springframework.web.client.RestClientResponseException;

import java.net.SocketTimeoutException;
import java.time.Duration;
import java.util.Map;

@Slf4j
@Component
public class WebSearch {

    private static final int MAX_RESULTS = 5;
    private static final int MAX_QUERY_LENGTH = 400;
    private static final int MAX_SNIPPET_LENGTH = 500;

    private final String apiKey;
    private final String url;
    private final RestClient restClient;
    private final RunLimit runLimit;
    private final long retryDelayMillis;
    private final ToolLogger toolLogger;
    private final RunTrace runTrace;
    private final FailureInjector failureInjector;

    public WebSearch(@Value("${tavily.api-key}") String apiKey,
                     @Value("${tavily.url}") String url,
                     @Value("${tavily.retry-delay-ms:2000}") long retryDelayMillis,
                     RunLimit runLimit, ToolLogger toolLogger, RunTrace runTrace,
                     FailureInjector failureInjector) {
        this.apiKey = apiKey;
        this.url = url;
        this.runLimit = runLimit;
        this.retryDelayMillis = retryDelayMillis;
        this.toolLogger = toolLogger;
        this.runTrace = runTrace;
        this.failureInjector = failureInjector;

        // Without timeouts, a slow server could keep the agent waiting for a very long time
        SimpleClientHttpRequestFactory factory = new SimpleClientHttpRequestFactory();
        factory.setConnectTimeout(Duration.ofSeconds(5));
        factory.setReadTimeout(Duration.ofSeconds(10));
        this.restClient = RestClient.builder().requestFactory(factory).build();
    }

    @Tool(
        name = "webSearch",
        description = "Searches the web and returns up to 5 results, each with a title, URL and short snippet."
    )
    public ToolResult search(String query) {
        return toolLogger.run("webSearch", query, () -> doSearch(query));
    }

    private ToolResult doSearch(String query) {
        // 1. Check the input before spending a credit
        if(query == null || query.isBlank()) {
            return ToolResult.error("Search query cannot be empty.", "INVALID_INPUT");
        }
        if(query.length() > MAX_QUERY_LENGTH) {
            return ToolResult.error("Search query is too long. Use at most " + MAX_QUERY_LENGTH + " characters.", "INVALID_INPUT");
        }
        if(apiKey.isBlank()) {
            return ToolResult.error("TAVILY_API_KEY is not set.", "MISSING_API_KEY");
        }

        if(!runLimit.trySearch()) {
            return ToolResult.error("Search limit reached. Do not call webSearch again in this step. Finish with the information you already have.", "LIMIT_REACHED");
        }


        // 2. Search. A timeout or rate limit is retried once after a pause (backoff)
        ToolResult result = callTavily(query);
        if(!isTemporary(result)) {
            return result;
        }

        log.warn("Search failed with {}. Retrying once after {} ms", result.error(), retryDelayMillis);
        String firstError = result.error();
        pause();
        result = callTavily(query);
        runTrace.addEvent("webSearch failed with " + firstError + "; the application waited "
                + retryDelayMillis + " ms and retried once: " + (result.success() ? "succeeded" : "failed with " + result.error()));

        if("TIMEOUT".equals(result.error())) {
            return ToolResult.error("The search timed out twice. Try a differently worded query.", "TIMEOUT");
        }
        return result;
    }

    private boolean isTemporary(ToolResult result) {
        return "TIMEOUT".equals(result.error()) || "RATE_LIMITED".equals(result.error());
    }

    private void pause() {
        try {
            Thread.sleep(retryDelayMillis);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
    }

    // One request to the search service
    private ToolResult callTavily(String query) {
        if(failureInjector.nextSearchShouldTimeOut()) {
            log.warn("SIMULATED search timeout (failure injection is on)");
            runTrace.addEvent("SIMULATED search timeout (deliberately injected failure)");
            return ToolResult.error("The search took too long to respond.", "TIMEOUT");
        }

        SearchResponse response;
        try {
            response = restClient.post()
                    .uri(url)
                    .header("Authorization", "Bearer " + apiKey)
                    .contentType(MediaType.APPLICATION_JSON)
                    .body(Map.of(
                            "query", query,
                            "search_depth", "basic",
                            "max_results", MAX_RESULTS))
                    .retrieve()
                    .body(SearchResponse.class);
        } catch (RestClientResponseException e) {
            // Tavily replied with an error status
            return httpError(e.getStatusCode().value());
        } catch (RestClientException e) {
            // No reply, or a reply that could not be read
            log.warn("Search request failed: {}", e.getMessage(), e);
            if(isTimeout(e)) {
                return ToolResult.error("The search took too long to respond.", "TIMEOUT");
            }
            return ToolResult.error("The search failed: " + e.getMessage(), "SEARCH_FAILED");
        }

        // 3. Check what came back
        if(response == null || response.results() == null) {
            return ToolResult.error("The search service sent an unexpected reply.", "INVALID_RESPONSE");
        }
        if(response.results().isEmpty()) {
            return ToolResult.error("No results found. Try a different query.", "NO_RESULTS");
        }

        log.info("Search returned {} results", response.results().size());

        // 4. Turn the results into text for the model
        return ToolResult.ok(format(response));
    }

    private ToolResult httpError(int status) {
        return switch (status) {
            case 401 -> ToolResult.error("The search API key was rejected.", "AUTH_ERROR");
            case 429 -> ToolResult.error("Too many searches in a short time. Wait before retrying.", "RATE_LIMITED");
            case 432, 433 -> ToolResult.error("The search usage limit has been reached.", "CREDIT_LIMIT");
            default -> ToolResult.error("Search returned HTTP status " + status, "HTTP_ERROR");
        };
    }

    // A timeout can be wrapped inside other exceptions, so look through all the causes
    private boolean isTimeout(Throwable error) {
        for(Throwable cause = error; cause != null; cause = cause.getCause()) {
            if(cause instanceof SocketTimeoutException) {
                return true;
            }
        }
        return false;
    }

    private String format(SearchResponse response) {
        StringBuilder text = new StringBuilder();
        int number = 1;

        for(SearchResult result : response.results().stream().limit(MAX_RESULTS).toList()) {
            String snippet = result.content() == null ? "" : result.content();
            if(snippet.length() > MAX_SNIPPET_LENGTH) {
                snippet = snippet.substring(0, MAX_SNIPPET_LENGTH) + "...";
            }

            text.append(number++).append(". ").append(result.title()).append('\n')
                    .append("URL: ").append(result.url()).append('\n')
                    .append("Snippet: ").append(snippet).append("\n\n");
        }

        return text.toString().trim();
    }
}
