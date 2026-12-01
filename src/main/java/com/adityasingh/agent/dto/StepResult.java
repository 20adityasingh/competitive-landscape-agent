package com.adityasingh.agent.dto;

import java.util.List;

public record StepResult(
        Boolean success,
        String findings,
        List<String> sources,
        String problem
) {
}
