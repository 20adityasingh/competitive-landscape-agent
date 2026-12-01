package com.adityasingh.agent.tools;

import com.adityasingh.agent.dto.ToolResult;
import com.adityasingh.agent.trace.RunTrace;
import lombok.extern.slf4j.Slf4j;
import org.springframework.ai.tool.annotation.Tool;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.FileAlreadyExistsException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardOpenOption;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.Locale;

@Slf4j
@Component
public class ReportWriter {

    private static final int MAX_REPORT_LENGTH = 100_000;
    private static final int MAX_NAME_LENGTH = 50;
    private static final int MAX_FILES_PER_MINUTE = 20;
    private static final DateTimeFormatter TIMESTAMP = DateTimeFormatter.ofPattern("yyyy-MM-dd-HHmm");

    private final Path outputDirectory;

    private final ToolLogger toolLogger;
    private final RunTrace runTrace;

    public ReportWriter(@Value("${report.output-dir}") String outputDirectory,
                        ToolLogger toolLogger, RunTrace runTrace) {
        this.outputDirectory = Path.of(outputDirectory);
        this.toolLogger = toolLogger;
        this.runTrace = runTrace;
    }

    @Tool(
        name = "reportWriter",
        description = "Saves a finished Markdown report to a file and returns the file path. "
                + "Needs the company name and the full report text."
    )
    public ToolResult saveReport(String companyName, String content) {
        // The whole report is not logged, only its company name and length
        String input = companyName + " (" + (content == null ? 0 : content.length()) + " characters)";
        return toolLogger.run("reportWriter", input, () -> save(companyName, content));
    }

    // Also used by the application when the model could not save a report
    public ToolResult save(String companyName, String content) {
        // 1. Check the input
        if(companyName == null || companyName.isBlank()) {
            return ToolResult.error("Company name cannot be empty.", "INVALID_INPUT");
        }
        if(content == null || content.isBlank()) {
            return ToolResult.error("Report content cannot be empty.", "INVALID_INPUT");
        }
        if(content.length() > MAX_REPORT_LENGTH) {
            return ToolResult.error("Report is too long. Use at most " + MAX_REPORT_LENGTH + " characters.", "INVALID_INPUT");
        }

        // 2. The model chooses the company name, so make it safe to use in a file name
        String safeName = toFileName(companyName);
        if(safeName.isEmpty()) {
            return ToolResult.error("Company name must contain letters or numbers.", "INVALID_INPUT");
        }

        String baseName = safeName + "-" + LocalDateTime.now().format(TIMESTAMP);

        try {
            // 3. Create the folder if it does not exist
            Files.createDirectories(outputDirectory);

            // 4. Write a new file. An existing report is never overwritten
            for(int number = 1; number <= MAX_FILES_PER_MINUTE; number++) {
                String suffix = number == 1 ? "" : "-" + number;
                Path file = outputDirectory.resolve(baseName + suffix + ".md");
                try {
                    Files.writeString(file, content, StandardCharsets.UTF_8, StandardOpenOption.CREATE_NEW);
                    runTrace.reportSaved(file);
                    return ToolResult.ok("Report saved to: " + file.toString().replace('\\', '/'));
                } catch (FileAlreadyExistsException e) {
                    // This name is taken, so try the next number
                }
            }
            return ToolResult.error("Too many reports with the same name. Try again in a minute.", "WRITE_FAILED");

        } catch (IOException e) {
            log.error("Could not save the report: {}", e.getMessage(), e);
            return ToolResult.error("Could not save the report: " + e.getMessage(), "WRITE_FAILED");
        }
    }

    // Keeps only letters and numbers, joined by dashes. This removes / \ . and so on,
    // so a name such as "../../secret" cannot point outside the output folder
    private String toFileName(String companyName) {
        String name = companyName.toLowerCase(Locale.ROOT)
                .replaceAll("[^\\p{L}\\p{N}]+", "-")
                .replaceAll("^-+|-+$", "");

        return name.length() > MAX_NAME_LENGTH ? name.substring(0, MAX_NAME_LENGTH) : name;
    }
}
