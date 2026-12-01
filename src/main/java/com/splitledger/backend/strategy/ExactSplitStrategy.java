package com.splitledger.backend.strategy;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

public class ExactSplitStrategy implements SplitStrategy {

    @Override
    public Map<String, Long> calculateSplits(
            long totalAmountPaise,
            List<String> participants,
            Map<String, Long> customValues) {

        if (totalAmountPaise <= 0) {
            throw new IllegalArgumentException("Total amount must be greater than 0 paise.");
        }
        if (customValues == null || customValues.isEmpty()) {
            throw new IllegalArgumentException("Custom split amounts are required for EXACT split.");
        }

        long sumPaise = 0L;
        Map<String, Long> splits = new LinkedHashMap<>();

        for (Map.Entry<String, Long> entry : customValues.entrySet()) {
            long share = entry.getValue() == null ? 0L : entry.getValue();
            if (share < 0) {
                throw new IllegalArgumentException("Share cannot be negative for: " + entry.getKey());
            }
            if (share > 0) {
                splits.put(entry.getKey(), share);
                sumPaise += share;
            }
        }

        if (sumPaise != totalAmountPaise) {
            throw new IllegalArgumentException(
                    "Exact split sum (" + sumPaise + " paise) must equal total (" + totalAmountPaise + " paise).");
        }

        return splits;
    }
}
