package com.splitledger.backend.strategy;

import java.util.List;
import java.util.Map;

public interface SplitStrategy {
    /**
     * Calculates each participant's exact share in integer paise.
     *
     * @param totalAmountPaise Total expense amount in paise (₹1 = 100 paise)
     * @param participants     Ordered list of user IDs/names sharing the expense
     * @param customValues     Optional per-user values (exact paise or percentages)
     * @return Map of participant -> exact share in integer paise
     */
    Map<String, Long> calculateSplits(
            long totalAmountPaise,
            List<String> participants,
            Map<String, Long> customValues
    );
}
