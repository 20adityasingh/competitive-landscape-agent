package com.adityasingh.agent.limiter;

import org.springframework.stereotype.Component;

import java.util.HashSet;
import java.util.Set;

@Component
public class RunLimit {
    // Limits for one goal
    private static final int MAX_SEARCHES = 14;
    private static final int MAX_PAGE_FETCHES = 18;
    private static final int MAX_MODEL_CALLS = 50;
    // Part of MAX_MODEL_CALLS that only the report step may use
    private static final int REPORT_MODEL_CALLS = 8;

    // Limits for one step, including its retries, so one step cannot use everything
    private static final int MAX_SEARCHES_PER_STEP = 2;
    private static final int MAX_PAGE_FETCHES_PER_STEP = 3;
    private static final int MAX_MODEL_CALLS_PER_STEP = 10;


    private int searches;   // used so far
    private int pageFetches; // used so far
    private int modelCalls;  // used so far

    private int stepSearches;
    private int stepPageFetches;
    private int stepModelCalls;
    private boolean reportStep;

    private final Set<String> failedUrls = new HashSet<>();

    // called when a new goal starts
    public void reset() {
        searches = 0;
        pageFetches = 0;
        modelCalls = 0;
        failedUrls.clear();
        startStep(false);
    }

    // called when a new plan step starts
    public void startStep(boolean isReportStep) {
        stepSearches = 0;
        stepPageFetches = 0;
        stepModelCalls = 0;
        reportStep = isReportStep;
    }

    // true = allowed (and counted), false = limit reached
    public boolean trySearch() {
        if (searches >= MAX_SEARCHES || stepSearches >= MAX_SEARCHES_PER_STEP) {
            return false;
        }
        searches++;
        stepSearches++;
        return true;
    }

    public boolean tryPageFetch() {
        if (pageFetches >= MAX_PAGE_FETCHES || stepPageFetches >= MAX_PAGE_FETCHES_PER_STEP) {
            return false;
        }
        pageFetches++;
        stepPageFetches++;
        return true;
    }

    public boolean tryModelCall() {
        if (!hasModelCalls()) {
            return false;
        }
        modelCalls++;
        stepModelCalls++;
        return true;
    }

    // true if the current step may still send a request to the model
    public boolean hasModelCalls() {
        int goalLimit = reportStep ? MAX_MODEL_CALLS : MAX_MODEL_CALLS - REPORT_MODEL_CALLS;
        return modelCalls < goalLimit && stepModelCalls < MAX_MODEL_CALLS_PER_STEP;
    }

    public int modelCallsUsed() {
        return modelCalls;
    }

    public boolean hasFailed(String url) {
        return failedUrls.contains(url);
    }

    public void markFailed(String url) {
        failedUrls.add(url);
    }

}
