package com.adityasingh.agent.limiter;

import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

class RunLimitTest {

    private final RunLimit runLimit = new RunLimit();

    @Test
    void limitsSearchesInOneStep() {
        assertThat(runLimit.trySearch()).isTrue();
        assertThat(runLimit.trySearch()).isTrue();
        assertThat(runLimit.trySearch()).isFalse();

        runLimit.startStep(false);
        assertThat(runLimit.trySearch()).isTrue();
    }

    @Test
    void limitsSearchesAndFetchesForTheWholeGoal() {
        int searches = 0;
        int fetches = 0;
        for(int step = 0; step < 20; step++) {
            runLimit.startStep(false);
            while(runLimit.trySearch()) {
                searches++;
            }
            while(runLimit.tryPageFetch()) {
                fetches++;
            }
        }

        assertThat(searches).isEqualTo(14);
        assertThat(fetches).isEqualTo(18);
    }

    @Test
    void keepsModelRequestsBackForTheReportStep() {
        for(int step = 0; step < 10; step++) {
            runLimit.startStep(false);
            while(runLimit.tryModelCall()) {
                // use everything that research may use
            }
        }
        assertThat(runLimit.modelCallsUsed()).isEqualTo(42);

        runLimit.startStep(true);
        int reportCalls = 0;
        while(runLimit.tryModelCall()) {
            reportCalls++;
        }
        assertThat(reportCalls).isEqualTo(8);
    }

    @Test
    void resetClearsEverythingForTheNextGoal() {
        runLimit.trySearch();
        runLimit.trySearch();
        runLimit.tryModelCall();
        runLimit.markFailed("https://example.com/a");

        runLimit.reset();

        assertThat(runLimit.trySearch()).isTrue();
        assertThat(runLimit.modelCallsUsed()).isZero();
        assertThat(runLimit.hasFailed("https://example.com/a")).isFalse();
    }
}
