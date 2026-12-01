package com.adityasingh.agent.tools;

import com.adityasingh.agent.limiter.RunLimit;
import com.adityasingh.agent.trace.RunTrace;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

// These tests use only addresses that are rejected before any request is sent
class WebPageFetchTest {

    private final RunLimit runLimit = new RunLimit();
    private final WebPageFetch webPageFetch = new WebPageFetch(runLimit, new ToolLogger(new RunTrace()));

    @Test
    void blocksAddressesOnThisComputerAndPrivateNetworks() {
        assertThat(webPageFetch.fetchWebPage("http://127.0.0.1/admin").error()).isEqualTo("INTERNAL_IP");
        assertThat(webPageFetch.fetchWebPage("http://192.168.1.1/").error()).isEqualTo("INTERNAL_IP");

        runLimit.startStep(false);
        assertThat(webPageFetch.fetchWebPage("http://169.254.169.254/latest").error()).isEqualTo("INTERNAL_IP");
    }

    @Test
    void rejectsOtherSchemesAndEmptyInput() {
        assertThat(webPageFetch.fetchWebPage("file:///etc/passwd").error()).isEqualTo("INVALID_URL");
        assertThat(webPageFetch.fetchWebPage(" ").error()).isEqualTo("INVALID_URL");
    }

    @Test
    void doesNotTryAFailedAddressAgain() {
        webPageFetch.fetchWebPage("http://127.0.0.1/page");

        assertThat(webPageFetch.fetchWebPage("http://127.0.0.1/page").error()).isEqualTo("ALREADY_FAILED");
    }

    @Test
    void stopsAtThePageLimitForOneStep() {
        for(int number = 1; number <= 3; number++) {
            webPageFetch.fetchWebPage("http://127.0.0.1/" + number);
        }

        assertThat(webPageFetch.fetchWebPage("http://127.0.0.1/4").error()).isEqualTo("LIMIT_REACHED");
    }
}
