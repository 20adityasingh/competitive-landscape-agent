package com.adityasingh.agent.service;

import com.adityasingh.agent.dto.Plan;
import com.adityasingh.agent.dto.PlanStep;
import com.adityasingh.agent.dto.StepResult;
import com.adityasingh.agent.limiter.RunLimit;
import com.adityasingh.agent.tools.Calculator;
import com.adityasingh.agent.tools.ReportWriter;
import com.adityasingh.agent.tools.WebPageFetch;
import com.adityasingh.agent.tools.WebSearch;
import com.adityasingh.agent.trace.RunTrace;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.core.io.Resource;

import java.nio.file.Path;
import java.util.Arrays;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.nullable;
import static org.mockito.Mockito.*;

// The model is a mock, so these tests check only the Java retry logic
class ExecutorTest {

    private final ChatClient chatClient = mock(ChatClient.class);
    private final ChatClient.ChatClientRequestSpec request = mock(ChatClient.ChatClientRequestSpec.class, RETURNS_SELF);
    private final ChatClient.CallResponseSpec response = mock(ChatClient.CallResponseSpec.class);

    private final ReportWriter reportWriter = mock(ReportWriter.class);
    private final RunLimit runLimit = new RunLimit();
    private final RunTrace runTrace = new RunTrace();
    private final Executor executor = new Executor(chatClient, mock(Calculator.class), mock(WebSearch.class),
            mock(WebPageFetch.class), reportWriter, runLimit, runTrace);

    private final PlanStep research = new PlanStep(1, "research", "webSearch", "facts");
    private final PlanStep report = new PlanStep(2, "save", "reportWriter", "file");

    @BeforeEach
    void connectMocks() {
        when(chatClient.prompt()).thenReturn(request);
        when(request.system(nullable(Resource.class))).thenReturn(request);
        when(request.user(anyString())).thenReturn(request);
        when(request.call()).thenReturn(response);
    }

    // What the tools would record when they really work. A success claim is checked against this
    private void recordASearch() {
        runTrace.startStep(research.id());
        runTrace.addToolCall("webSearch", "query", true, null, "results", 1);
    }

    private void recordASavedReport() {
        runTrace.reportSaved(Path.of("report.md"));
    }

    @Test
    void rejectsAResearchSuccessWithNoSuccessfulToolCall() {
        when(response.entity(StepResult.class)).thenReturn(succeeded());

        StepResult result = executor.executeWithRetry(research, new AgentState("goal"), 3);

        assertThat(result.success()).isFalse();
        assertThat(result.problem()).contains("No webSearch or webPageFetch call succeeded");
    }

    @Test
    void retriesWhenTheModelSaysTheReportIsSavedButNoFileExists() {
        when(response.entity(StepResult.class))
                .thenReturn(succeeded())
                .thenAnswer(invocation -> {
                    // On the second attempt the report really gets saved
                    recordASavedReport();
                    return succeeded();
                });

        StepResult result = executor.executeWithRetry(report, new AgentState("goal"), 3);

        assertThat(result.success()).isTrue();
        ArgumentCaptor<String> messages = ArgumentCaptor.forClass(String.class);
        verify(request, times(2)).user(messages.capture());
        assertThat(messages.getAllValues().get(1)).contains("No report file was saved");
    }

    private static StepResult failed(String findings, String problem) {
        return new StepResult(false, findings, List.of(), problem);
    }

    private static StepResult succeeded() {
        return new StepResult(true, "found", List.of(), "");
    }

    @Test
    void tellsTheModelWhatFailedWhenItRetries() {
        recordASearch();
        when(response.entity(StepResult.class)).thenReturn(failed("", "page was blocked"), succeeded());

        StepResult result = executor.executeWithRetry(research, new AgentState("goal"), 3);

        assertThat(result.success()).isTrue();
        ArgumentCaptor<String> messages = ArgumentCaptor.forClass(String.class);
        verify(request, times(2)).user(messages.capture());
        assertThat(messages.getAllValues().get(0)).doesNotContain("THIS IS A RETRY");
        assertThat(messages.getAllValues().get(1)).contains("THIS IS A RETRY", "page was blocked");
    }

    @Test
    void makesAtMostThreeAttemptsAndKeepsEarlierFindings() {
        when(response.entity(StepResult.class))
                .thenReturn(failed("partial facts", "first"), failed("", "second"), failed("", "third"));
        AgentState state = new AgentState("goal");

        executor.executeWithRetry(research, state, 3);

        verify(response, times(3)).entity(StepResult.class);
        assertThat(state.getResults().get(1).findings()).isEqualTo("partial facts");
        assertThat(state.getResults().get(1).problem()).isEqualTo("third");
    }

    @Test
    void treatsAnExceptionFromTheModelAsAFailedAttempt() {
        recordASearch();
        when(response.entity(StepResult.class))
                .thenThrow(new RuntimeException("connection lost"))
                .thenReturn(succeeded());

        assertThat(executor.executeWithRetry(research, new AgentState("goal"), 3).success()).isTrue();
    }

    @Test
    void doesNotRetryWhenNoModelRequestsAreLeft() {
        while(runLimit.tryModelCall()) {
            // use up the limit for this step
        }
        when(response.entity(StepResult.class)).thenReturn(failed("", "limit"));

        executor.executeWithRetry(research, new AgentState("goal"), 3);

        verify(response, times(1)).entity(StepResult.class);
    }

    @Test
    void continuesWithTheNextStepAfterAFailure() {
        recordASearch();
        recordASavedReport();
        when(response.entity(StepResult.class))
                .thenReturn(failed("", "a"), failed("", "b"), failed("", "c"), succeeded());

        AgentState state = executor.executePlan("goal", new Plan(List.of(research, report), true, ""));

        assertThat(state.getResults().get(1).success()).isFalse();
        assertThat(state.getResults().get(2).success()).isTrue();
        assertThat(runTrace.attemptsFor(1)).isEqualTo(3);
    }

    @Test
    void offersTheReportWriterOnlyToTheReportStep() {
        recordASearch();
        recordASavedReport();
        when(response.entity(StepResult.class)).thenReturn(succeeded());

        executor.executePlan("goal", new Plan(List.of(research, report), true, ""));

        List<List<Object>> toolsPerCall = mockingDetails(request).getInvocations().stream()
                .filter(invocation -> invocation.getMethod().getName().equals("tools"))
                .map(invocation -> Arrays.asList((Object[]) invocation.getRawArguments()[0]))
                .toList();

        assertThat(toolsPerCall.get(0)).doesNotContain(reportWriter);
        assertThat(toolsPerCall.get(1)).contains(reportWriter);
    }
}
