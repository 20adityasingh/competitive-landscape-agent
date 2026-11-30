package com.adityasingh.agent.dto;

import java.util.List;

public record Plan(
        List<PlanStep> steps,
        Boolean valid,
        String suggestion
) {
}
