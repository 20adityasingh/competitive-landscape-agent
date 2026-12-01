package com.adityasingh.agent.service;

import com.adityasingh.agent.dto.Plan;
import com.adityasingh.agent.dto.PlanStep;
import com.adityasingh.agent.exception.PlanParsingException;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.core.io.Resource;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.nullable;
import static org.mockito.Mockito.*;

// The model is a mock, so these tests check only the Java validation and retry
class PlannerTest {

    private final ChatClient chatClient = mock(ChatClient.class);
    private final ChatClient.ChatClientRequestSpec request = mock(ChatClient.ChatClientRequestSpec.class, RETURNS_SELF);
    private final ChatClient.CallResponseSpec response = mock(ChatClient.CallResponseSpec.class);
    private final Planner planner = new Planner(chatClient);

    private final Plan goodPlan = new Plan(List.of(
            new PlanStep(1, "search", "webSearch", "facts"),
            new PlanStep(2, "save", "reportWriter", "file")), true, "");
    private final Plan planWithoutReportStep = new Plan(List.of(
            new PlanStep(1, "search", "webSearch", "facts")), true, "");

    @BeforeEach
    void connectMocks() {
        when(chatClient.prompt()).thenReturn(request);
        when(request.system(nullable(Resource.class))).thenReturn(request);
        when(request.user(anyString())).thenReturn(request);
        when(request.call()).thenReturn(response);
    }

    @Test
    void sendsTheErrorBackAndAcceptsTheCorrectedPlan() {
        when(response.entity(Plan.class)).thenReturn(planWithoutReportStep, goodPlan);

        assertThat(planner.generatePlan("Example")).isEqualTo(goodPlan);
        verify(request).user(org.mockito.ArgumentMatchers.contains("Last step must be reportWriter"));
    }

    @Test
    void givesUpAfterThreeInvalidPlans() {
        when(response.entity(Plan.class)).thenReturn(planWithoutReportStep);

        assertThatThrownBy(() -> planner.generatePlan("Example")).isInstanceOf(PlanParsingException.class);
        verify(response, times(3)).entity(Plan.class);
    }
}
