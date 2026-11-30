package com.adityasingh.agent.exception;

/**
 * Thrown when the planner's reply cannot be turned into a usable plan.
 */
public class PlanParsingException extends RuntimeException {

    public PlanParsingException(String message) {
        super(message);
    }

    public PlanParsingException(String message, Throwable cause) {
        super(message, cause);
    }
}
