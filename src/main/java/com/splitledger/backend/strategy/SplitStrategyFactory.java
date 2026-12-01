package com.splitledger.backend.strategy;

import java.util.Map;

public class SplitStrategyFactory {

    private static final Map<String, SplitStrategy> STRATEGIES = Map.of(
            "EQUAL", new EqualSplitStrategy(),
            "EXACT", new ExactSplitStrategy()
    );

    public static SplitStrategy getStrategy(String splitType) {
        if (splitType == null || splitType.isBlank()) {
            throw new IllegalArgumentException("Split type is required (e.g., EQUAL, EXACT).");
        }

        SplitStrategy strategy = STRATEGIES.get(splitType.trim().toUpperCase());
        if (strategy == null) {
            throw new IllegalArgumentException("Unsupported split type: " + splitType);
        }
        return strategy;
    }
}
