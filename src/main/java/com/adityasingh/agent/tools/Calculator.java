package com.adityasingh.agent.tools;

import com.adityasingh.agent.dto.Figure;
import com.adityasingh.agent.dto.ToolResult;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import net.objecthunter.exp4j.ExpressionBuilder;
import org.springframework.ai.tool.annotation.Tool;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.math.MathContext;
import java.math.RoundingMode;
import java.util.Locale;
import java.util.Set;

@Slf4j
@Component
@RequiredArgsConstructor
public class Calculator {

    // Words that do not say which period a number belongs to
    private static final Set<String> VAGUE_PERIODS =
            Set.of("unknown", "n/a", "na", "none", "latest", "recent", "current", "not stated", "not specified");

    private final ToolLogger toolLogger;

    @Tool(name = "calculator", description = "Calculates a percentage from two published figures. "
            + "It accepts only two kinds of pair, with the same measure and unit: "
            + "(1) two different companies in the same period: the result is how much higher or lower the first is than the second. "
            + "(2) one company in two different periods, earlier figure first: the result is the change over time. "
            + "All other pairs are rejected.")
    public ToolResult calculate(Figure first, Figure second) {
        String input = describe(first) + " AND " + describe(second);
        return toolLogger.run("calculator", input, () -> doCalculate(first, second));
    }

    private ToolResult doCalculate(Figure first, Figure second) {
        // 1. Both figures must be complete
        if(isIncomplete(first) || isIncomplete(second)) {
            return ToolResult.error("Each figure needs company, measure, value, scale, unit and a stated period.", "INVALID_INPUT");
        }

        // 2. They must measure the same thing in the same unit
        if(first.measure() != second.measure()) {
            return ToolResult.error("Different measures cannot be compared: " + first.measure() + " and "
                    + second.measure() + ". Do not relabel a figure to make it match.", "MEASURE_MISMATCH");
        }
        if(!sameText(first.unit(), second.unit())) {
            return ToolResult.error("Different units or currencies cannot be compared: " + first.unit() + " and "
                    + second.unit() + ". Do not convert them.", "UNIT_MISMATCH");
        }

        // 3. Either two companies in one period, or one company in two periods
        boolean sameCompany = sameText(first.company(), second.company());
        boolean samePeriod = sameText(first.period(), second.period());

        if(sameCompany && samePeriod) {
            return ToolResult.error("Both figures describe the same company and period. There is nothing to compare.", "INVALID_INPUT");
        }
        if(!sameCompany && !samePeriod) {
            return ToolResult.error("Figures of different companies must be for the same period: " + first.period()
                    + " and " + second.period() + ".", "PERIOD_MISMATCH");
        }

        // 4. For a change over time the base is the earlier figure, otherwise it is the second company
        BigDecimal base = fullValue(sameCompany ? first : second);
        BigDecimal other = fullValue(sameCompany ? second : first);

        if(base.signum() <= 0) {
            return ToolResult.error("A percentage of zero or a negative number would be misleading.", "INVALID_BASE");
        }

        String expression = "((" + other.toPlainString() + ") - (" + base.toPlainString() + ")) / ("
                + base.toPlainString() + ") * 100";

        ToolResult answer = evaluate(expression);
        if(!answer.success()) {
            return answer;
        }

        BigDecimal percent = new BigDecimal(answer.message()).setScale(2, RoundingMode.HALF_UP);
        String sentence;
        if(sameCompany) {
            sentence = first.company() + " " + first.measure() + " changed by " + percent.toPlainString() + "% from "
                    + amount(first) + " (" + first.period() + ") to " + amount(second) + " (" + second.period() + ").";
        } else {
            sentence = first.company() + " " + first.measure() + " of " + amount(first) + " is "
                    + percent.abs().toPlainString() + "% " + (percent.signum() < 0 ? "lower" : "higher") + " than "
                    + second.company() + "'s " + amount(second) + " (both " + first.period() + ").";
        }

        return ToolResult.ok(sentence + " Expression: " + expression);
    }

    // Safe arithmetic with exp4j. Only digits, dots, spaces, brackets and + - * / are accepted
    private ToolResult evaluate(String expression) {
        if(!expression.matches("[0-9+\\-*/(). ]{1,200}")) {
            return ToolResult.error("The numbers are too long to calculate.", "INVALID_INPUT");
        }

        try {
            double result = new ExpressionBuilder(expression)
                    .implicitMultiplication(false)
                    .build()
                    .evaluate();

            // Round, so that 0.1 + 0.2 gives 0.3
            String answer = BigDecimal.valueOf(result)
                    .round(new MathContext(15))
                    .stripTrailingZeros()
                    .toPlainString();

            return ToolResult.ok(answer);
        } catch (ArithmeticException e) {
            return ToolResult.error("Cannot calculate: " + e.getMessage(), "MATH_ERROR");
        } catch (RuntimeException e) {
            log.warn("exp4j rejected the expression: {}", e.getMessage());
            return ToolResult.error("Invalid expression: " + expression, "INVALID_INPUT");
        }
    }

    private boolean isIncomplete(Figure figure) {
        return figure == null
                || isBlank(figure.company())
                || figure.measure() == null
                || figure.value() == null
                || !Double.isFinite(figure.value())
                || figure.scale() == null
                || isBlank(figure.unit())
                || isBlank(figure.period())
                || VAGUE_PERIODS.contains(figure.period().trim().toLowerCase(Locale.ROOT));
    }

    private boolean isBlank(String text) {
        return text == null || text.isBlank();
    }

    // Ignores capital letters and extra spaces
    private boolean sameText(String a, String b) {
        return a.trim().replaceAll("\\s+", " ").equalsIgnoreCase(b.trim().replaceAll("\\s+", " "));
    }

    private BigDecimal fullValue(Figure figure) {
        return BigDecimal.valueOf(figure.value()).multiply(figure.scale().multiplier()).stripTrailingZeros();
    }

    // For example: 1.9 trillion USD
    private String amount(Figure figure) {
        String number = BigDecimal.valueOf(figure.value()).stripTrailingZeros().toPlainString();
        String word = figure.scale().word();
        return number + (word.isEmpty() ? "" : " " + word) + " " + figure.unit();
    }

    private String describe(Figure figure) {
        if(figure == null) {
            return "null";
        }
        return figure.company() + " " + figure.measure() + " " + figure.value() + " " + figure.scale() + " "
                + figure.unit() + " (" + figure.period() + ")";
    }
}
