package com.adityasingh.agent.tools;

import com.adityasingh.agent.dto.Figure;
import com.adityasingh.agent.enums.Measure;
import com.adityasingh.agent.enums.Scale;
import com.adityasingh.agent.dto.ToolResult;
import com.adityasingh.agent.trace.RunTrace;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

class CalculatorTest {

    private final Calculator calculator = new Calculator(new ToolLogger(new RunTrace()));

    private Figure figure(String company, Measure measure, double value, Scale scale, String unit, String period) {
        return new Figure(company, measure, value, scale, unit, period);
    }

    @Test
    void comparesTwoCompaniesAndConvertsScaleWordsItself() {
        ToolResult result = calculator.calculate(
                figure("Alpha", Measure.PAYMENT_VOLUME, 1.9, Scale.TRILLION, "USD", "2025"),
                figure("Beta", Measure.PAYMENT_VOLUME, 380, Scale.BILLION, "usd", "2025"));

        assertThat(result.success()).isTrue();
        assertThat(result.message()).contains("400.00% higher", "1900000000000", "380000000000");
    }

    @Test
    void calculatesChangeOverTimeForOneCompany() {
        ToolResult result = calculator.calculate(
                figure("Alpha", Measure.REVENUE, 100, Scale.CRORE, "INR", "FY2024"),
                figure("Alpha", Measure.REVENUE, 150, Scale.CRORE, "INR", "FY2025"));

        assertThat(result.success()).isTrue();
        assertThat(result.message()).contains("changed by 50.00%");
    }

    @Test
    void rejectsDifferentMeasures() {
        ToolResult result = calculator.calculate(
                figure("Alpha", Measure.REVENUE, 33, Scale.BILLION, "USD", "2025"),
                figure("Alpha", Measure.PAYMENT_VOLUME, 486, Scale.BILLION, "USD", "2025"));

        assertThat(result.error()).isEqualTo("MEASURE_MISMATCH");
    }

    @Test
    void rejectsDifferentCurrencies() {
        ToolResult result = calculator.calculate(
                figure("Alpha", Measure.REVENUE, 1, Scale.BILLION, "USD", "2025"),
                figure("Beta", Measure.REVENUE, 1, Scale.BILLION, "INR", "2025"));

        assertThat(result.error()).isEqualTo("UNIT_MISMATCH");
    }

    @Test
    void rejectsDifferentPeriodsForDifferentCompanies() {
        ToolResult result = calculator.calculate(
                figure("Alpha", Measure.REVENUE, 1, Scale.BILLION, "USD", "Q2 2026"),
                figure("Beta", Measure.REVENUE, 4, Scale.BILLION, "USD", "FY2025"));

        assertThat(result.error()).isEqualTo("PERIOD_MISMATCH");
    }

    @Test
    void rejectsVaguePeriodsMissingValuesAndZeroBase() {
        Figure good = figure("Alpha", Measure.USERS, 10, Scale.MILLION, "COUNT", "2025");

        assertThat(calculator.calculate(good, figure("Beta", Measure.USERS, 5, Scale.MILLION, "COUNT", "latest")).error())
                .isEqualTo("INVALID_INPUT");
        assertThat(calculator.calculate(good, new Figure("Beta", Measure.USERS, null, Scale.MILLION, "COUNT", "2025")).error())
                .isEqualTo("INVALID_INPUT");
        assertThat(calculator.calculate(good, null).error()).isEqualTo("INVALID_INPUT");
        assertThat(calculator.calculate(good, figure("Beta", Measure.USERS, 0, Scale.ONE, "COUNT", "2025")).error())
                .isEqualTo("INVALID_BASE");
        assertThat(calculator.calculate(good, good).error()).isEqualTo("INVALID_INPUT");
    }
}
