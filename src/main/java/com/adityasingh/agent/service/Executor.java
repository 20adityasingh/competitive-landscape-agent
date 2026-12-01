package com.adityasingh.agent.service;

import com.adityasingh.agent.dto.Plan;
import com.adityasingh.agent.dto.PlanStep;
import com.adityasingh.agent.dto.StepResult;
import com.adityasingh.agent.exception.ExecutorException;
import com.adityasingh.agent.tools.Calculator;
import com.adityasingh.agent.tools.ReportWriter;
import com.adityasingh.agent.tools.WebPageFetch;
import com.adityasingh.agent.tools.WebSearch;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import lombok.experimental.NonFinal;
import lombok.extern.slf4j.Slf4j;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.io.Resource;
import org.springframework.stereotype.Service;
import tools.jackson.core.JacksonException;

import java.util.List;

import static lombok.AccessLevel.PRIVATE;

@Service
@RequiredArgsConstructor
@Slf4j
@FieldDefaults(makeFinal = true, level = PRIVATE)
public class Executor {

    @Value("classpath:prompts/executor.st")
    @NonFinal
    Resource resource;

    ChatClient chatClient;

    Calculator calculator;
    WebSearch webSearch;
    WebPageFetch webPageFetch;
    ReportWriter reportWriter;

    private String buildMessage(PlanStep step, AgentState state){
        if(step == null) {
            throw new ExecutorException("PlanStep cannot be null");
        }
        if(state == null) {
            throw new ExecutorException("AgentState cannot be null");
        }

        return """
          Goal: %s

          Current step: %s
          Task: %s
          Suggested tool: %s
          Expected output: %s
          
          Earlier results: 
          %s
          """.formatted(state.getGoal(), step.id(), step.description(), step.suggestedTool(), step.expectedOutput(), state.describeResults());
    }

    public StepResult executeStep(PlanStep step, AgentState state) {
        String message = null;
        try {
            message = buildMessage(step, state);
        } catch (ExecutorException e) {
            return new StepResult(false, "", List.of(), e.getMessage());
        }

        StepResult result = null;
        try {
            result = chatClient.prompt()
                    .system(resource)
                    .user(message)
                    .tools(calculator, webSearch, webPageFetch, reportWriter)
                    .call()
                    .entity(StepResult.class);
            if(result == null || result.success() == null) {
                return new StepResult(false, "", List.of(),  "Executor returned null or missing success field.");
            }
        } catch (JacksonException e) {
            return new StepResult(false, "", List.of(), "Failed to parse the result: " + e.getMessage());
        }

        return result;
    }

    public StepResult executeWithRetry(PlanStep step, AgentState state, int maxRetries) {
        int retryCount = 0;
        StepResult result = null;

        while (retryCount < maxRetries) {
            try {
                result = executeStep(step, state);
            } catch (RuntimeException e) {
                result = new StepResult(false, "", List.of(), "Model call failed: " + e.getMessage());
            }

            if (Boolean.TRUE.equals(result.success())) {
                state.addResult(step.id(), result); // Store the successful result
                return result; // Successful execution
            }
            retryCount++;
            state.addResult(step.id(), result); // Store the failed result for context in the next attempt
            log.warn("Execution attempt {} failed: {}", retryCount, result.problem());
        }

        return new StepResult(false, "", List.of(), "Failed to execute step after " + maxRetries + " attempts. Last error: " + (result != null ? result.problem() : "Unknown error"));
    }

    public AgentState executePlan(String goal, Plan plan){

        AgentState state = new AgentState(goal);

        for (PlanStep step : plan.steps()) {
            StepResult result = executeWithRetry(step, state, 3);
            if (!Boolean.TRUE.equals(result.success())) {
                log.error("Execution failed for step {}: {}", step.id(), result.problem());
            }
        }

        return state;
    }

}
