package com.adityasingh.agent.service;

import com.adityasingh.agent.dto.Plan;
import com.adityasingh.agent.dto.PlanStep;
import com.adityasingh.agent.dto.StepResult;
import com.adityasingh.agent.limiter.RunLimit;
import com.adityasingh.agent.tools.ReportWriter;
import com.adityasingh.agent.tools.ToolLogger;
import com.adityasingh.agent.trace.RunTrace;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

class ReporterTest {

    @TempDir
    Path folder;

    private final RunTrace runTrace = new RunTrace();

    private final Plan plan = new Plan(List.of(
            new PlanStep(1, "research | compare", "webSearch", "facts"),
            new PlanStep(2, "save", "reportWriter", "file")), true, "");

    private ReportWriter writer() {
        return new ReportWriter(folder.toString(), new ToolLogger(runTrace), runTrace);
    }

    private Reporter reporter(ReportWriter writer) {
        return new Reporter(writer, runTrace, new RunLimit(), "test-model");
    }

    @Test
    void addsTheRealRunDetailsAfterTheModelsReport() throws IOException {
        ReportWriter writer = writer();
        runTrace.startStep(1);
        runTrace.startAttempt();
        runTrace.addToolCall("webPageFetch", "https://example.com/a", false, "HTTP_ERROR", "403", 5);
        runTrace.addToolCall("webPageFetch", "https://example.com/b", true, null, "page text", 5);
        writer.save("Example", "# Model brief");

        AgentState state = new AgentState("Brief for Example");
        state.addResult(1, new StepResult(true, "facts", List.of(), ""));

        String text = Files.readString(reporter(writer).finishReport(plan, state));

        assertThat(text).startsWith("# Model brief")
                .contains("## Run details", "Model: test-model", "## Agent trace", "Run started:")
                .contains("webPageFetch returned HTTP_ERROR (1x). A later webPageFetch call in this step succeeded.")
                .contains("research \\| compare")
                .contains("The calculator was not called.");
    }

    @Test
    void writesAnIncompleteReportWhenTheModelSavedNone() throws IOException {
        AgentState state = new AgentState("Brief for Example");
        state.addResult(1, new StepResult(false, "partial facts", List.of(), "limit reached"));

        Path file = reporter(writer()).finishReport(plan, state);

        assertThat(file.getFileName().toString()).startsWith("incomplete-");
        assertThat(Files.readString(file))
                .contains("# Incomplete competitive-landscape brief", "partial facts", "limit reached")
                .contains("Steps that stayed failed: 1");
    }
}
