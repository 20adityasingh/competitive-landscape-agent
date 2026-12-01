package com.adityasingh.agent.tools;

import com.adityasingh.agent.dto.ToolResult;
import com.adityasingh.agent.limiter.RunLimit;
import com.adityasingh.agent.trace.RunTrace;
import com.sun.net.httpserver.HttpServer;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.io.IOException;
import java.net.InetSocketAddress;
import java.nio.charset.StandardCharsets;
import java.util.ArrayDeque;
import java.util.Deque;
import java.util.concurrent.atomic.AtomicInteger;

import static org.assertj.core.api.Assertions.assertThat;

// A fake search service on this computer stands in for Tavily
class WebSearchTest {

    private static final String RESULTS =
            "{\"results\":[{\"title\":\"A title\",\"url\":\"https://example.com\",\"content\":\"A snippet\"}]}";

    private HttpServer server;
    private final AtomicInteger requests = new AtomicInteger();
    // Status codes to answer with, in order. After they are used up, the fake answers 200
    private final Deque<Integer> statuses = new ArrayDeque<>();
    private final RunTrace runTrace = new RunTrace();

    @BeforeEach
    void startServer() throws IOException {
        server = HttpServer.create(new InetSocketAddress("127.0.0.1", 0), 0);
        server.createContext("/search", exchange -> {
            exchange.getRequestBody().readAllBytes();
            requests.incrementAndGet();
            int status = statuses.isEmpty() ? 200 : statuses.pop();
            byte[] body = (status == 200 ? RESULTS : "{}").getBytes(StandardCharsets.UTF_8);
            exchange.getResponseHeaders().add("Content-Type", "application/json");
            exchange.sendResponseHeaders(status, body.length);
            exchange.getResponseBody().write(body);
            exchange.close();
        });
        server.start();
    }

    @AfterEach
    void stopServer() {
        server.stop(0);
    }

    private WebSearch webSearch(boolean injectFailure) {
        String url = "http://127.0.0.1:" + server.getAddress().getPort() + "/search";
        return new WebSearch("test-key", url, 0, new RunLimit(), new ToolLogger(runTrace), runTrace,
                new FailureInjector(injectFailure));
    }

    @Test
    void returnsTitlesAddressesAndSnippets() {
        ToolResult result = webSearch(false).search("example");

        assertThat(result.success()).isTrue();
        assertThat(result.message()).contains("A title", "https://example.com", "A snippet");
    }

    @Test
    void retriesARateLimitOnceAfterAPause() {
        statuses.add(429);

        assertThat(webSearch(false).search("example").success()).isTrue();
        assertThat(requests).hasValue(2);
    }

    @Test
    void doesNotRetryARejectedKey() {
        statuses.add(401);

        assertThat(webSearch(false).search("example").error()).isEqualTo("AUTH_ERROR");
        assertThat(requests).hasValue(1);
    }

    @Test
    void injectedTimeoutFailsTheFirstSearchAndItsRetryThenTheNextOneWorks() {
        WebSearch webSearch = webSearch(true);

        ToolResult first = webSearch.search("example");
        ToolResult second = webSearch.search("example reworded");

        assertThat(first.error()).isEqualTo("TIMEOUT");
        assertThat(second.success()).isTrue();
        // The two simulated attempts never reached the server
        assertThat(requests).hasValue(1);
        assertThat(runTrace.events()).extracting(RunTrace.Event::text)
                .anyMatch(text -> text.startsWith("SIMULATED"))
                .anyMatch(text -> text.contains("retried once: failed with TIMEOUT"));
    }

    @Test
    void rejectsAnEmptyQueryWithoutSendingIt() {
        assertThat(webSearch(false).search(" ").error()).isEqualTo("INVALID_INPUT");
        assertThat(requests).hasValue(0);
    }
}
