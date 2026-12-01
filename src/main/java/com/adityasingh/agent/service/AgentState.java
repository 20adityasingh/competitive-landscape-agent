package com.adityasingh.agent.service;

import com.adityasingh.agent.dto.StepResult;

import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.Map;

// Memory for ONE goal. Not a Spring bean: create a new object for every goal
public class AgentState {

    private final String goal;

    // Step id -> result. LinkedHashMap keeps the order in which results were added
    private final Map<Integer, StepResult> results = new LinkedHashMap<>();

    public AgentState(String goal) {
        this.goal = goal;
    }

    public String getGoal() {
        return goal;
    }

    public void addResult(int stepId, StepResult result) {
        results.put(stepId, result);
    }

    // Read-only view, so other classes cannot add or remove results
    public Map<Integer, StepResult> getResults() {
        return Collections.unmodifiableMap(results);
    }

    // The earlier results as text, to send to the model with the next step
    public String describeResults() {
        if(results.isEmpty()) {
            return "No earlier results.";
        }

        StringBuilder text = new StringBuilder();

        for(Map.Entry<Integer, StepResult> entry : results.entrySet()) {
            StepResult result = entry.getValue();
            String status = Boolean.TRUE.equals(result.success()) ? "succeeded" : "failed";

            text.append("Step ").append(entry.getKey()).append(" (").append(status).append(")\n");
            text.append("Findings: ").append(result.findings() == null ? "" : result.findings()).append('\n');

            if(result.sources() != null && !result.sources().isEmpty()) {
                text.append("Sources: ").append(String.join(", ", result.sources())).append('\n');
            }
            if(result.problem() != null && !result.problem().isBlank()) {
                text.append("Problem: ").append(result.problem()).append('\n');
            }
            text.append('\n');
        }

        return text.toString().trim();
    }
}
