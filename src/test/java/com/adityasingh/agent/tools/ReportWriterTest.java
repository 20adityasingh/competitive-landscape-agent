package com.adityasingh.agent.tools;

import com.adityasingh.agent.dto.ToolResult;
import com.adityasingh.agent.trace.RunTrace;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;

import static org.assertj.core.api.Assertions.assertThat;

class ReportWriterTest {

    @TempDir
    Path folder;

    private final RunTrace runTrace = new RunTrace();

    private ReportWriter writer() {
        return new ReportWriter(folder.toString(), new ToolLogger(runTrace), runTrace);
    }

    @Test
    void savesTheTextAndRemembersTheFile() throws IOException {
        ToolResult result = writer().saveReport("Example Co", "# Brief ₹100");

        assertThat(result.success()).isTrue();
        assertThat(result.message()).startsWith("Report saved to: ");
        assertThat(Files.readString(runTrace.reportFile())).isEqualTo("# Brief ₹100");
    }

    @Test
    void neverOverwritesAnEarlierReport() throws IOException {
        writer().saveReport("Example", "first");
        Path first = runTrace.reportFile();
        writer().saveReport("Example", "second");

        assertThat(runTrace.reportFile()).isNotEqualTo(first);
        assertThat(Files.readString(first)).isEqualTo("first");
    }

    @Test
    void keepsAPathAttackInsideTheOutputFolder() {
        writer().saveReport("../../secret", "text");

        assertThat(runTrace.reportFile().getParent()).isEqualTo(folder);
        assertThat(runTrace.reportFile().getFileName().toString()).startsWith("secret-");
    }

    @Test
    void rejectsEmptyInput() {
        assertThat(writer().saveReport(" ", "text").error()).isEqualTo("INVALID_INPUT");
        assertThat(writer().saveReport("Example", "").error()).isEqualTo("INVALID_INPUT");
        assertThat(writer().saveReport("!!!", "text").error()).isEqualTo("INVALID_INPUT");
    }
}
