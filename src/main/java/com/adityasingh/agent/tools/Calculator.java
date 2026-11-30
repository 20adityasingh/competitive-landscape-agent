package com.adityasingh.agent.tools;

import com.adityasingh.agent.dto.ToolResult;
import net.objecthunter.exp4j.ExpressionBuilder;
import org.springframework.ai.tool.annotation.Tool;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.math.MathContext;

@Component
public class Calculator {

    @Tool(name = "calculator", description = "Evaluates one arithmetic expression, such as (120 - 100) / 100 * 100. "
            + "Supports + - * /, parentheses and decimals. Use plain numbers without commas, units or % signs.")
    public ToolResult calculate(String expression) {

        // 1. Allow only digits, dots, spaces, brackets and + - * /
        if (expression == null || !expression.matches("[0-9+\\-*/(). ]{1,200}")) {
            return ToolResult.error("Use only numbers, + - * / and brackets, up to 200 characters", "INVALID_INPUT");
        }

        try {
            // 2. Let exp4j work out the answer
            double result = new ExpressionBuilder(expression)
                    .implicitMultiplication(false)
                    .build()
                    .evaluate();

            // 3. Round, so that 0.1 + 0.2 gives 0.3
            String answer = BigDecimal.valueOf(result)
                    .round(new MathContext(15))
                    .stripTrailingZeros()
                    .toPlainString();

            return ToolResult.ok(answer);
        } catch (ArithmeticException e) {
            return ToolResult.error("Cannot calculate: " + e.getMessage(), "MATH_ERROR");
        } catch (RuntimeException e) {
            return ToolResult.error("Invalid expression: " + expression, "INVALID_INPUT");
        }
    }
}
