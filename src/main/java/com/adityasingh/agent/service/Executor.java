package com.adityasingh.agent.service;

import com.adityasingh.agent.dto.Plan;
import com.adityasingh.agent.dto.PlanStep;
import com.adityasingh.agent.dto.StepResult;
import com.adityasingh.agent.exception.ExecutorException;
import com.adityasingh.agent.limiter.RunLimit;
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

import java.time.LocalDate;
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

    RunLimit runLimit;

    private String buildMessage(PlanStep step, AgentState state){
        if(step == null) {
            throw new ExecutorException("PlanStep cannot be null");
        }
        if(state == null) {
            throw new ExecutorException("AgentState cannot be null");
        }

        String message = """
          Today's date: %s
          Goal: %s

          Current step: %s
          Task: %s
          Suggested tool: %s
          Expected output: %s

          Earlier results:
          %s
          """.formatted(LocalDate.now(), state.getGoal(), step.id(), step.description(), step.suggestedTool(), step.expectedOutput(), state.describeResults());

        // A saved result for this same step means an earlier attempt failed
        StepResult previous = state.getResults().get(step.id());
        if(previous != null) {
            message += """

              THIS IS A RETRY. The previous attempt of this step failed: %s
              Try a different search query or a different URL. Do not repeat a call that failed.
              If a tool limit is reached, finish with the information you already have and say what is missing.
              """.formatted(previous.problem());
        }

        return message;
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
                log.error("Model call failed in step {}: {}", step.id(), e.getMessage(), e);
                result = new StepResult(false, "", List.of(), "Model call failed: " + e.getMessage());
            }

            if (Boolean.TRUE.equals(result.success())) {
                state.addResult(step.id(), result); // Store the successful result
                return result; // Successful execution
            }
            retryCount++;
            result = keepEarlierFindings(state.getResults().get(step.id()), result);
            state.addResult(step.id(), result); // Store the failed result for context in the next attempt
            log.warn("Step {} attempt {} of {} failed: {}", step.id(), retryCount, maxRetries, result.problem());

            // Retrying cannot help if the model may not be called again
            if (!runLimit.hasModelCalls()) {
                log.warn("Step {} will not be retried: model request limit reached", step.id());
                break;
            }
        }

        return new StepResult(false, "", List.of(), "Failed to execute step after " + retryCount + " attempts. Last error: " + (result != null ? result.problem() : "Unknown error"));
    }

    // A failed retry with no findings must not erase what an earlier attempt found
    private StepResult keepEarlierFindings(StepResult previous, StepResult latest) {
        boolean latestIsEmpty = latest.findings() == null || latest.findings().isBlank();

        if (previous == null || !latestIsEmpty) {
            return latest;
        }
        return new StepResult(false, previous.findings(), previous.sources(), latest.problem());
    }

    public AgentState executePlan(String goal, Plan plan){

        AgentState state = new AgentState(goal);

        for (PlanStep step : plan.steps()) {
            log.info("STEP {}/{} started [suggested tool: {}]: {}",
                    step.id(), plan.steps().size(), step.suggestedTool(), step.description());

            // Resets the per-step limits. The report step may also use the reserved model requests
            runLimit.startStep("reportWriter".equals(step.suggestedTool()));

            StepResult result = executeWithRetry(step, state, 3);

            String findings = state.getResults().get(step.id()).findings();
            log.info("STEP {} findings: {}", step.id(),
                    findings == null ? "" : findings.replaceAll("[\\p{Cntrl}\\s]+", " "));

            if (Boolean.TRUE.equals(result.success())) {
                log.info("STEP {}/{} succeeded", step.id(), plan.steps().size());
                // A step can succeed and still report something that went wrong on the way
                if (result.problem() != null && !result.problem().isBlank()) {
                    log.warn("STEP {} reported a problem: {}", step.id(), result.problem());
                }
            } else {
                log.error("STEP {}/{} failed, continuing with the next step: {}",
                        step.id(), plan.steps().size(), result.problem());
            }
        }

        return state;
    }

}
