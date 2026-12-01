package com.splitledger.backend.strategy;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

public class EqualSplitStrategy implements SplitStrategy {

    @Override
    public Map<String, Long> calculateSplits(
            long totalAmountPaise,
            List<String> participants,
            Map<String, Long> customValues) {

        if (totalAmountPaise <= 0) {
            throw new IllegalArgumentException("Total amount must be greater than 0 paise.");
        }
        if (participants == null || participants.isEmpty()) {
            throw new IllegalArgumentException("At least one participant is required.");
        }

        int count = participants.size();
        long baseShare = totalAmountPaise / count;
        long remainder = totalAmountPaise % count;

        Map<String, Long> splits = new LinkedHashMap<>();
        for (String person : participants) {
            long extraPaisa = (remainder > 0) ? 1L : 0L;
            if (remainder > 0) {
                remainder--;
            }
            splits.put(person, baseShare + extraPaisa);
        }
        return splits;
    }
}
