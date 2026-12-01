package com.adityasingh.agent.service;

import com.adityasingh.agent.dto.Plan;
import com.adityasingh.agent.dto.PlanStep;
import com.adityasingh.agent.dto.StepResult;
import com.adityasingh.agent.dto.ToolResult;
import com.adityasingh.agent.limiter.RunLimit;
import com.adityasingh.agent.tools.ReportWriter;
import com.adityasingh.agent.trace.RunTrace;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardOpenOption;
import java.time.format.DateTimeFormatter;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

// Finishes the report. The model writes the brief; the facts about the run are added here, in Java
@Slf4j
@Service
public class Reporter {

    private static final DateTimeFormatter DATE_TIME = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss xxx");

    private final ReportWriter reportWriter;
    private final RunTrace runTrace;
    private final RunLimit runLimit;
    private final String model;

    public Reporter(ReportWriter reportWriter, RunTrace runTrace, RunLimit runLimit,
                    @Value("${spring.ai.openai.chat.model}") String model) {
        this.reportWriter = reportWriter;
        this.runTrace = runTrace;
        this.runLimit = runLimit;
        this.model = model;
    }

    // Returns the finished report file, or null if no report could be saved
    public Path finishReport(Plan plan, AgentState state) {
        Path file = runTrace.reportFile();

        if(file == null) {
            log.warn("The model did not save a report. Writing an incomplete report from the step results");
            runTrace.addEvent("The model did not save a report, so the application wrote an incomplete one");

            ToolResult saved = reportWriter.save("incomplete-" + state.getGoal(), incompleteReport(state));
            if(!saved.success()) {
                log.error("Could not save the incomplete report: {}", saved.message());
                return null;
            }
            file = runTrace.reportFile();
        }

        try {
            Files.writeString(file, runDetails(plan, state), StandardCharsets.UTF_8, StandardOpenOption.APPEND);
        } catch (IOException e) {
            log.error("Could not add the run details to {}: {}", file, e.getMessage(), e);
        }
        return file;
    }

    private String incompleteReport(AgentState state) {
        StringBuilder text = new StringBuilder();
        text.append("# Incomplete competitive-landscape brief\n\n");
        text.append("The model did not produce and save the brief. The application wrote this file from the ")
                .append("results that were collected. It is not a finished analysis.\n\n");
        text.append("## Collected results\n\n```text\n")
                .append(state.describeResults().replace("```", "'''"))
                .append("\n```\n");
        return text.toString();
    }

    private String runDetails(Plan plan, AgentState state) {
        StringBuilder text = new StringBuilder("\n\n---\n\n");

        text.append("## Run details\n\n");
        text.append("*Everything from here down was recorded by the application, not written by the model.*\n\n");
        text.append("- Goal: ").append(clean(state.getGoal(), 500)).append('\n');
        text.append("- Run started: ").append(runTrace.startedAt().format(DATE_TIME)).append('\n');
        text.append("- Model: ").append(model).append('\n');
        text.append("- Duration: ").append(runTrace.secondsSinceStart()).append(" seconds\n");
        text.append("- Model requests: ").append(runLimit.modelCallsUsed()).append('\n');
        text.append("- Tool calls: ").append(runTrace.toolCalls().size()).append('\n');
        text.append("- Step retries: ").append(runTrace.retries()).append('\n');
        if(plan.suggestion() != null && !plan.suggestion().isBlank()) {
            text.append("- Planner's assumption: ").append(clean(plan.suggestion(), 500)).append('\n');
        }

        appendSteps(text, plan, state);
        appendToolCalls(text);
        appendFailures(text, state);
        appendCalculations(text);

        return text.toString();
    }

    private void appendSteps(StringBuilder text, Plan plan, AgentState state) {
        text.append("\n## Agent trace\n\n### Plan and step results\n\n");
        text.append("*Result is the model's own judgement of the step.*\n\n");
        text.append("| Step | Task | Suggested tool | Tools called | Attempts | Result |\n");
        text.append("|---|---|---|---|---|---|\n");

        for(PlanStep step : plan.steps()) {
            StepResult result = state.getResults().get(step.id());
            String status = result == null ? "not run"
                    : Boolean.TRUE.equals(result.success()) ? "succeeded" : "failed";

            String called = runTrace.toolCalls().stream()
                    .filter(call -> call.stepId() == step.id())
                    .map(RunTrace.ToolCall::tool)
                    .distinct()
                    .collect(Collectors.joining(", "));

            text.append("| ").append(step.id())
                    .append(" | ").append(clean(step.description(), 200))
                    .append(" | ").append(step.suggestedTool())
                    .append(" | ").append(called.isEmpty() ? "none" : called)
                    .append(" | ").append(runTrace.attemptsFor(step.id()))
                    .append(" | ").append(status)
                    .append(" |\n");
        }
    }

    private void appendToolCalls(StringBuilder text) {
        text.append("\n### Tool calls\n\n");
        if(runTrace.toolCalls().isEmpty()) {
            text.append("No tools were called.\n");
            return;
        }

        text.append("| # | Step | Tool | Input | Outcome | ms |\n|---|---|---|---|---|---|\n");
        int number = 1;
        for(RunTrace.ToolCall call : runTrace.toolCalls()) {
            text.append("| ").append(number++)
                    .append(" | ").append(call.stepId())
                    .append(" | ").append(call.tool())
                    // Backticks stop addresses from becoming clickable links
                    .append(" | `").append(clean(call.input(), 160)).append('`')
                    .append(" | ").append(call.success() ? "success" : call.error())
                    .append(" | ").append(call.millis())
                    .append(" |\n");
        }
    }

    private void appendFailures(StringBuilder text, AgentState state) {
        text.append("\n### Failures and what happened next\n\n");

        // The same failure in the same step is listed once, with a count
        Map<String, List<RunTrace.ToolCall>> failures = runTrace.toolCalls().stream()
                .filter(call -> !call.success())
                .collect(Collectors.groupingBy(call -> call.stepId() + "|" + call.tool() + "|" + call.error(),
                        LinkedHashMap::new, Collectors.toList()));

        if(failures.isEmpty() && runTrace.events().isEmpty()) {
            text.append("No tool or step failures were recorded.\n");
        }

        for(List<RunTrace.ToolCall> group : failures.values()) {
            RunTrace.ToolCall first = group.getFirst();
            text.append("- Step ").append(first.stepId()).append(": ").append(first.tool())
                    .append(" returned ").append(first.error()).append(" (").append(group.size()).append("x). ")
                    .append(whatFollowed(first)).append('\n');
        }

        for(RunTrace.Event event : runTrace.events()) {
            text.append("- Step ").append(event.stepId()).append(": ").append(clean(event.text(), 300)).append('\n');
        }

        String failedSteps = state.getResults().entrySet().stream()
                .filter(entry -> !Boolean.TRUE.equals(entry.getValue().success()))
                .map(entry -> String.valueOf(entry.getKey()))
                .collect(Collectors.joining(", "));
        text.append("\nSteps that stayed failed: ").append(failedSteps.isEmpty() ? "none" : failedSteps).append('\n');
    }

    // Says only what the records show: whether a later tool call in the same step worked
    private String whatFollowed(RunTrace.ToolCall failure) {
        List<RunTrace.ToolCall> calls = runTrace.toolCalls();

        for(int i = calls.indexOf(failure) + 1; i < calls.size(); i++) {
            RunTrace.ToolCall later = calls.get(i);
            if(later.stepId() == failure.stepId() && later.success()) {
                return "A later " + later.tool() + " call in this step succeeded.";
            }
        }
        return "No later tool call in this step succeeded.";
    }

    private void appendCalculations(StringBuilder text) {
        text.append("\n### Calculations run by the calculator\n\n");
        text.append("*Only the results listed here came from the calculator. Java checks that the labels of the two ")
                .append("figures match; it cannot check that the model copied the figures and labels correctly.*\n\n");

        List<RunTrace.ToolCall> calculations = runTrace.toolCalls().stream()
                .filter(call -> call.tool().equals("calculator"))
                .toList();

        if(calculations.isEmpty()) {
            text.append("The calculator was not called.\n");
            return;
        }
        for(RunTrace.ToolCall call : calculations) {
            if(call.success()) {
                text.append("- ").append(clean(call.output(), 500)).append('\n');
            } else {
                text.append("- Rejected (").append(call.error()).append("): `")
                        .append(clean(call.input(), 300)).append("`\n");
            }
        }
    }

    // Keeps text on one line and stops it from breaking the Markdown tables
    private String clean(String value, int maxLength) {
        if(value == null) {
            return "";
        }
        String line = value.replaceAll("[\\p{Cntrl}\\s]+", " ")
                .replace("`", "'")
                .replace("|", "\\|")
                .trim();
        return line.length() > maxLength ? line.substring(0, maxLength) + "..." : line;
    }
}
