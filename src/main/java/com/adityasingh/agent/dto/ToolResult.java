package com.adityasingh.agent.dto;

public record ToolResult(
        boolean success,
        String message,
        String error
) {

    public static ToolResult ok(String message) {
        return new ToolResult(true, message, null);
    }

    public static ToolResult error(String message, String error) {
        return new ToolResult(false, message, error);
    }
}
