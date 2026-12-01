package com.adityasingh.agent.cli;

import com.adityasingh.agent.dto.Plan;
import com.adityasingh.agent.dto.PlanStep;
import com.adityasingh.agent.dto.StepResult;
import com.adityasingh.agent.limiter.RunLimit;
import com.adityasingh.agent.service.AgentState;
import com.adityasingh.agent.service.Executor;
import com.adityasingh.agent.service.Planner;
import com.adityasingh.agent.service.Reporter;
import com.adityasingh.agent.tools.FailureInjector;
import com.adityasingh.agent.trace.RunTrace;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Map;
import java.util.Scanner;

@Slf4j
@Component
@FieldDefaults(makeFinal = true, level = AccessLevel.PRIVATE)
@RequiredArgsConstructor
public class CommandLineInterpreter implements CommandLineRunner {

    static int LINE_WIDTH = 90;

    Planner planner;
    Executor executor;
    RunLimit runLimit;
    RunTrace runTrace;
    FailureInjector failureInjector;
    Reporter reporter;

    @Override
    public void run(String... args) throws Exception {
        System.out.println("Welcome to the Competitive-Landscape Brief Agent.");
        if (failureInjector.isEnabled()) {
            System.out.println("FAILURE INJECTION IS ON: for each goal, the first search and its automatic "
                    + "retry get a SIMULATED timeout.");
        }

        // Not closed on purpose: closing the Scanner would also close System.in
        Scanner scanner = new Scanner(System.in);
        System.out.println("Enter a company name or goal (type 'exit' to quit)");
        while (true) {
            System.out.print("> ");

            // false when the input stream is closed, e.g. Ctrl+D in IntelliJ
            if (!scanner.hasNextLine()) {
                break;
            }

            String input = scanner.nextLine().trim();

            if (input.isEmpty()) {
                continue;
            }
            if (input.equalsIgnoreCase("exit") || input.equalsIgnoreCase("quit")) {
                break;
            }

            if (input.startsWith("--")) {
                System.out.println("Options starting with -- don't work here. Enter a company name or goal.");
                continue;
            }

            runSafely(input);
        }

        System.out.println("Goodbye.");

    }

    // One failed goal must not crash the application
    private void runSafely(String goal) {
        try {
            runGoal(goal);
        } catch (Exception e) {
            System.out.println("Could not complete the goal. See the log for details.");
            log.error("Goal failed: {}", goal, e);
        }
    }

    private void runGoal(String goal) {
        System.out.println();
        System.out.println("Creating a plan...");
        // Nothing from an earlier goal is carried over
        runLimit.reset();
        runTrace.reset();
        failureInjector.reset();
        log.info("Goal received: {}", goal);

        Plan plan = planner.generatePlan(goal);

        if (!plan.valid()) {
            System.out.println(plan.suggestion());
            System.out.println();
            return;
        }

        printPlan(plan);


        System.out.println("Executing the plan...");

        AgentState state = executor.executePlan(goal, plan);

        long succeeded = state.getResults().values().stream()
                .filter(result -> Boolean.TRUE.equals(result.success()))
                .count();
        log.info("Goal finished: {} of {} steps succeeded", succeeded, plan.steps().size());

        printResults(state);
        printReport(reporter.finishReport(plan, state));
    }

    // The report is shown in the terminal as well as saved to a file
    private void printReport(Path file) {
        if (file == null) {
            System.out.println("No report could be saved. See the log for details.");
            return;
        }
        try {
            System.out.println(Files.readString(file, StandardCharsets.UTF_8));
        } catch (IOException e) {
            log.error("Could not read the report {}: {}", file, e.getMessage(), e);
        }
        System.out.println("=".repeat(LINE_WIDTH));
        System.out.println("Report saved to: " + file.toString().replace('\\', '/'));
        System.out.println();
    }

    private void printResults(AgentState state) {
        System.out.println();
        System.out.println("=".repeat(LINE_WIDTH));
        System.out.println("RESULTS");
        System.out.println("=".repeat(LINE_WIDTH));

        for (Map.Entry<Integer, StepResult> entry : state.getResults().entrySet()) {
            StepResult result = entry.getValue();
            String status = Boolean.TRUE.equals(result.success()) ? "SUCCESS" : "FAILED";

            System.out.println();
            System.out.println("Step " + entry.getKey() + "  [" + status + "]");

            // The findings are already in the log lines above
            if (result.problem() != null && !result.problem().isBlank()) {
                printWrapped("  Problem : ", result.problem());
            }
        }

        System.out.println("=".repeat(LINE_WIDTH));
        System.out.println();
    }

    private void printPlan(Plan plan) {
        System.out.println();
        System.out.println("=".repeat(LINE_WIDTH));
        System.out.println("PLAN (" + plan.steps().size() + " steps)");
        System.out.println("=".repeat(LINE_WIDTH));

        if (plan.suggestion() != null && !plan.suggestion().isBlank()) {
            printWrapped("Assumption: ", plan.suggestion());
        }

        for (PlanStep step : plan.steps()) {
            String tool = step.suggestedTool().equals("none") ? "none (analysis only)" : step.suggestedTool();

            System.out.println();
            System.out.println("Step " + step.id() + "  [" + tool + "]");
            printWrapped("  Task    : ", step.description());
            printWrapped("  Expected: ", step.expectedOutput());
        }

        System.out.println("=".repeat(LINE_WIDTH));
        System.out.println();
    }

    // Wraps long text at word boundaries and indents the following lines under the first
    private void printWrapped(String label, String text) {
        StringBuilder line = new StringBuilder(label);
        boolean lineHasWord = false;

        for (String word : text.trim().split("\\s+")) {
            if (lineHasWord && line.length() + 1 + word.length() > LINE_WIDTH) {
                System.out.println(line);
                line = new StringBuilder(" ".repeat(label.length()));
                lineHasWord = false;
            }
            if (lineHasWord) {
                line.append(' ');
            }
            line.append(word);
            lineHasWord = true;
        }

        System.out.println(line);
    }
}
