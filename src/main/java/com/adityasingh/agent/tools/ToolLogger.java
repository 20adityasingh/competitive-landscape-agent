package com.adityasingh.agent.tools;

import com.adityasingh.agent.dto.ToolResult;
import com.adityasingh.agent.trace.RunTrace;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import java.util.function.Supplier;

// Logs and records every tool call in one place: input, result and duration
@Slf4j
@Component
@RequiredArgsConstructor
public class ToolLogger {

    private static final int MAX_LOG_LENGTH = 200;
    // The trace keeps more text, so calculator results stay complete in the report
    private static final int MAX_TRACE_LENGTH = 500;

    private final RunTrace runTrace;

    public ToolResult run(String tool, String input, Supplier<ToolResult> action) {
        log.info("TOOL {} input: {}", tool, shorten(input, MAX_LOG_LENGTH));
        long start = System.nanoTime();

        ToolResult result;
        try {
            result = action.get();
        } catch (RuntimeException e) {
            log.error("TOOL {} crashed after {} ms: {}", tool, millisSince(start), e.getMessage(), e);
            runTrace.addToolCall(tool, shorten(input, MAX_TRACE_LENGTH), false, "CRASH",
                    shorten(e.getMessage(), MAX_TRACE_LENGTH), millisSince(start));
            throw e;
        }

        long millis = millisSince(start);
        if(result.success()) {
            log.info("TOOL {} succeeded in {} ms: {}", tool, millis, shorten(result.message(), MAX_LOG_LENGTH));
        } else {
            log.warn("TOOL {} failed in {} ms: {} - {}", tool, millis, result.error(), shorten(result.message(), MAX_LOG_LENGTH));
        }
        runTrace.addToolCall(tool, shorten(input, MAX_TRACE_LENGTH), result.success(), result.error(),
                shorten(result.message(), MAX_TRACE_LENGTH), millis);

        return result;
    }

    private long millisSince(long start) {
        return (System.nanoTime() - start) / 1_000_000;
    }

    // One short line per entry. Web text can contain line breaks and control characters
    private String shorten(String text, int maxLength) {
        if(text == null) {
            return "null";
        }
        String line = text.replaceAll("[\\p{Cntrl}\\s]+", " ").trim();
        return line.length() > maxLength ? line.substring(0, maxLength) + "..." : line;
    }
}
