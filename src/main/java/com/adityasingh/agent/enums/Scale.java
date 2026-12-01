package com.adityasingh.agent.enums;

import java.math.BigDecimal;

// The word after a number. Java does the multiplication, so the model never converts numbers itself
public enum Scale {
    ONE("", 1L),
    THOUSAND("thousand", 1_000L),
    LAKH("lakh", 100_000L),
    MILLION("million", 1_000_000L),
    CRORE("crore", 10_000_000L),
    BILLION("billion", 1_000_000_000L),
    TRILLION("trillion", 1_000_000_000_000L);

    private final String word;
    private final BigDecimal multiplier;

    Scale(String word, long multiplier) {
        this.word = word;
        this.multiplier = BigDecimal.valueOf(multiplier);
    }

    public String word() {
        return word;
    }

    public BigDecimal multiplier() {
        return multiplier;
    }
}
