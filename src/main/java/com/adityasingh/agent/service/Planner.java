package com.adityasingh.agent.service;

import com.adityasingh.agent.dto.Plan;
import com.adityasingh.agent.dto.PlanStep;
import com.adityasingh.agent.exception.PlanParsingException;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import lombok.experimental.NonFinal;
import lombok.extern.slf4j.Slf4j;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.io.Resource;
import org.springframework.stereotype.Service;
import tools.jackson.core.JacksonException;

import java.util.Set;

import static lombok.AccessLevel.PRIVATE;

@Service
@FieldDefaults(makeFinal = true, level = PRIVATE)
@RequiredArgsConstructor
@Slf4j
public class Planner {

    @Value("classpath:prompts/planner.st")
    @NonFinal
    Resource resource;

    ChatClient chatClient;

    static Set<String> ALLOWED_TOOLS =
            Set.of("webSearch", "webPageFetch", "calculator", "reportWriter", "none");


    public Plan generatePlan(String objective) {

        String message = objective;
        RuntimeException lastError = null;

        int retryCount = 0;
        while (retryCount < 3) {
            Plan plan = null;
            try {
                plan = chatClient.prompt()
                        .system(resource)
                        .user(message)
                        .call()
                        .entity(Plan.class);

                // The only way a plan leaves this method is by passing validation
                Plan checkedPlan = validate(plan);
                log.info("Plan accepted: valid={}, {} steps", checkedPlan.valid(),
                        checkedPlan.steps() == null ? 0 : checkedPlan.steps().size());
                return checkedPlan;

            } catch (PlanParsingException | JacksonException e) {
                lastError = e;
                retryCount++;
                log.warn("Plan attempt {} rejected: {}", retryCount, e.getMessage());

                message = objective
                        + (plan == null ? "" : "\n\nYour previous plan: " + plan)
                        + "\n\nIt was rejected because: " + e.getMessage()
                        + "\nFix this problem and return the complete corrected plan.";
            }
        }
        throw new PlanParsingException("Failed to generate a valid plan after 3 attempts.", lastError);
    }


    private Plan validate(Plan plan){
        if(plan == null){
            throw new PlanParsingException("Plan is null");
        }

        if(plan.valid() == null){
            throw new PlanParsingException("Valid is missing in plan");
        }

        if(plan.valid() == false){
            if(plan.suggestion() == null || plan.suggestion().isBlank()){
                throw new PlanParsingException("Plan is invalid but suggestion is missing");
            }

            if(plan.steps() == null || !plan.steps().isEmpty()){
                throw new PlanParsingException("Goal is invalid, so steps must be an empty list.");
            }

            return plan;
        }

        if(plan.steps() == null || plan.steps().isEmpty()){
            throw new PlanParsingException("Plan is valid but steps are missing");
        }

        if(plan.steps().size() > 10){
            throw new PlanParsingException("Plan has more than 10 steps");
        }

        int ctr = 1;

        for(PlanStep step : plan.steps()){
            if(step == null){
                throw new PlanParsingException("Step is null");
            }

            if(step.id() == null || step.id() != ctr){
                throw new PlanParsingException("Step id is missing or not in order. Expected: " + ctr + ", Found: " + step.id());
            }

            if(step.description() == null || step.description().isBlank()){
                throw new PlanParsingException("Step description is missing");
            }

            if(step.suggestedTool() == null || step.suggestedTool().isBlank()){
                throw new PlanParsingException("Step suggestedTool is missing");
            }

            if(step.expectedOutput() == null || step.expectedOutput().isBlank()){
                throw new PlanParsingException("Step expectedOutput is missing");
            }

            if(!ALLOWED_TOOLS.contains(step.suggestedTool())){
                throw new PlanParsingException("Step " + ctr + " suggestedTool '" + step.suggestedTool() + "' is not allowed. Allowed tools: " + ALLOWED_TOOLS);
            }
            ctr++;
        }
        if(!plan.steps().getLast().suggestedTool().equals("reportWriter")){
            throw new PlanParsingException("Last step must be reportWriter");
        }
        return plan;
    }
}