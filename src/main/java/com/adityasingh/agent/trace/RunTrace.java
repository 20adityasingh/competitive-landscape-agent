package com.adityasingh.agent.trace;

import org.springframework.stereotype.Component;

import java.nio.file.Path;
import java.time.Duration;
import java.time.ZonedDateTime;
import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

// What actually happened during ONE goal. The report's agent trace is built from this, not from the model's memory
@Component
public class RunTrace {

    public record ToolCall(int stepId, String tool, String input, boolean success, String error,
                           String output, long millis) {
    }

    // An attempt that failed, or something the application did to recover
    public record Event(int stepId, String text) {
    }

    private ZonedDateTime startedAt = ZonedDateTime.now();
    private int currentStep;
    private Path reportFile;

    private final List<ToolCall> toolCalls = new ArrayList<>();
    private final List<Event> events = new ArrayList<>();
    private final Map<Integer, Integer> attempts = new LinkedHashMap<>();

    // called when a new goal starts
    public void reset() {
        startedAt = ZonedDateTime.now();
        currentStep = 0;
        reportFile = null;
        toolCalls.clear();
        events.clear();
        attempts.clear();
    }

    public void startStep(int stepId) {
        currentStep = stepId;
    }

    public void startAttempt() {
        attempts.merge(currentStep, 1, Integer::sum);
    }

    public void addToolCall(String tool, String input, boolean success, String error, String output, long millis) {
        toolCalls.add(new ToolCall(currentStep, tool, input, success, error, output, millis));
    }

    public void addEvent(String text) {
        events.add(new Event(currentStep, text));
    }

    public void reportSaved(Path file) {
        reportFile = file;
    }

    public ZonedDateTime startedAt() {
        return startedAt;
    }

    public long secondsSinceStart() {
        return Duration.between(startedAt, ZonedDateTime.now()).toSeconds();
    }

    // The last report saved for this goal, or null if none was saved
    public Path reportFile() {
        return reportFile;
    }

    public List<ToolCall> toolCalls() {
        return Collections.unmodifiableList(toolCalls);
    }

    public List<Event> events() {
        return Collections.unmodifiableList(events);
    }

    public int attemptsFor(int stepId) {
        return attempts.getOrDefault(stepId, 0);
    }

    public boolean hasSuccessfulResearch(int stepId) {
        return toolCalls.stream().anyMatch(call -> call.stepId() == stepId && call.success()
                && (call.tool().equals("webSearch") || call.tool().equals("webPageFetch")));
    }

    public int retries() {
        return attempts.values().stream().mapToInt(count -> count - 1).sum();
    }
}
