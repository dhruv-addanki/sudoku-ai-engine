package com.sudokuai.solver;

import java.util.Collections;
import java.util.List;

/**
 * Represents a single explainable deduction or guess.
 */
public final class Step {
    private final String strategy;
    private final List<Integer> placements;
    private final List<String> eliminations;
    private final String explanation;

    public Step(String strategy, List<Integer> placements, List<String> eliminations, String explanation) {
        this.strategy = strategy;
        this.placements = placements == null ? List.of() : List.copyOf(placements);
        this.eliminations = eliminations == null ? List.of() : List.copyOf(eliminations);
        this.explanation = explanation == null ? "" : explanation;
    }

    public String strategy() {
        return strategy;
    }

    public List<Integer> placements() {
        return Collections.unmodifiableList(placements);
    }

    public List<String> eliminations() {
        return Collections.unmodifiableList(eliminations);
    }

    public String explanation() {
        return explanation;
    }
}
