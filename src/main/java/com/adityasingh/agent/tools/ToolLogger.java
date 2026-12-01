package com.adityasingh.agent.tools;

import com.adityasingh.agent.dto.ToolResult;
import lombok.extern.slf4j.Slf4j;

import java.util.function.Supplier;

// Logs every tool call in one place: input, result and duration
@Slf4j
public final class ToolLogger {

    private static final int MAX_TEXT_LENGTH = 200;

    private ToolLogger() {
    }

    public static ToolResult run(String tool, String input, Supplier<ToolResult> action) {
        log.info("TOOL {} input: {}", tool, shorten(input));
        long start = System.nanoTime();

        ToolResult result;
        try {
            result = action.get();
        } catch (RuntimeException e) {
            log.error("TOOL {} crashed after {} ms: {}", tool, millisSince(start), e.getMessage(), e);
            throw e;
        }

        if(result.success()) {
            log.info("TOOL {} succeeded in {} ms: {}", tool, millisSince(start), shorten(result.message()));
        } else {
            log.warn("TOOL {} failed in {} ms: {} - {}", tool, millisSince(start), result.error(), shorten(result.message()));
        }

        return result;
    }

    private static long millisSince(long start) {
        return (System.nanoTime() - start) / 1_000_000;
    }

    // One short line per entry. Web text can contain line breaks and control characters
    private static String shorten(String text) {
        if(text == null) {
            return "null";
        }
        String line = text.replaceAll("[\\p{Cntrl}\\s]+", " ").trim();
        return line.length() > MAX_TEXT_LENGTH ? line.substring(0, MAX_TEXT_LENGTH) + "..." : line;
    }
}
