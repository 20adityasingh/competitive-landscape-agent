package com.adityasingh.agent.dto;

import com.adityasingh.agent.enums.Measure;
import com.adityasingh.agent.enums.Scale;

import org.springframework.ai.tool.annotation.ToolParam;

// One published number with everything needed to decide whether it can be compared
public record Figure(
        @ToolParam(description = "Company that the number belongs to")
        String company,
        @ToolParam(description = "What the number measures, exactly as the source describes it")
        Measure measure,
        @ToolParam(description = "The number as the source writes it, for example 1.9 for 1.9 trillion")
        Double value,
        @ToolParam(description = "The word after the number, or ONE if there is none")
        Scale scale,
        @ToolParam(description = "Currency code such as USD or INR, or COUNT for users, merchants and other counts")
        String unit,
        @ToolParam(description = "Period stated by the source, such as FY2025, 2025 or Q2 2026")
        String period
) {
}
