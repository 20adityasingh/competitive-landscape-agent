package com.adityasingh.agent.tools;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

// SIMULATED failure, used only to demonstrate recovery. Off unless agent.inject-search-timeout is true
@Component
public class FailureInjector {

    // Two: the first search AND the automatic retry fail, so the model also has to react
    private static final int SIMULATED_TIMEOUTS = 2;

    private final boolean enabled;
    private int remaining;

    public FailureInjector(@Value("${agent.inject-search-timeout:false}") boolean enabled) {
        this.enabled = enabled;
        reset();
    }

    // called when a new goal starts
    public void reset() {
        remaining = enabled ? SIMULATED_TIMEOUTS : 0;
    }

    public boolean isEnabled() {
        return enabled;
    }

    public boolean nextSearchShouldTimeOut() {
        if(remaining == 0) {
            return false;
        }
        remaining--;
        return true;
    }
}
