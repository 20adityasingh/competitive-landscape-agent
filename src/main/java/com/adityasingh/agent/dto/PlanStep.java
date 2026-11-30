package com.adityasingh.agent.dto;

public record PlanStep(
    Integer id,
    String description,
    String suggestedTool,
    String expectedOutput
) {
}
