package com.splitledger.backend.service;

import com.splitledger.backend.dto.ExpenseRequest;
import org.springframework.stereotype.Service;

import java.util.*;
import java.util.concurrent.ConcurrentHashMap;

@Service
public class SplitService {

    private final Map<String, Long> netBalances = new ConcurrentHashMap<>();

    public Map<String, Object> addExpense(ExpenseRequest request) {
        if (request == null || request.paidByPaise == null || request.sharesPaise == null) {
            throw new IllegalArgumentException("paidByPaise and sharesPaise are required");
        }

        long paidSum = request.paidByPaise.values().stream().mapToLong(Long::longValue).sum();
        long shareSum = request.sharesPaise.values().stream().mapToLong(Long::longValue).sum();

        if (paidSum != shareSum) {
            throw new IllegalArgumentException(
                    "Paid amount (" + paidSum + ") must equal shares (" + shareSum + ")"
            );
        }

        request.paidByPaise.forEach((user, paid) -> netBalances.merge(user, paid, Long::sum));
        request.sharesPaise.forEach((user, share) -> netBalances.merge(user, -share, Long::sum));

        return Map.of(
                "message", "Expense added successfully",
                "netBalancesPaise", Collections.unmodifiableMap(netBalances),
                "settlements", calculateSettlements()
        );
    }

    public List<String> calculateSettlements() {
        PriorityQueue<Map.Entry<String, Long>> creditors =
                new PriorityQueue<>((a, b) -> Long.compare(b.getValue(), a.getValue()));
        PriorityQueue<Map.Entry<String, Long>> debtors =
                new PriorityQueue<>(Comparator.comparingLong(Map.Entry::getValue));

        for (Map.Entry<String, Long> entry : netBalances.entrySet()) {
            if (entry.getValue() > 0) creditors.offer(Map.entry(entry.getKey(), entry.getValue()));
            else if (entry.getValue() < 0) debtors.offer(Map.entry(entry.getKey(), entry.getValue()));
        }

        List<String> settlements = new ArrayList<>();
        while (!creditors.isEmpty() && !debtors.isEmpty()) {
            var creditor = creditors.poll();
            var debtor = debtors.poll();

            long settleAmount = Math.min(creditor.getValue(), -debtor.getValue());
            settlements.add(String.format("%s pays %s ₹%.2f",
                    debtor.getKey(), creditor.getKey(), settleAmount / 100.0));

            long remCredit = creditor.getValue() - settleAmount;
            long remDebt = debtor.getValue() + settleAmount;

            if (remCredit > 0) creditors.offer(Map.entry(creditor.getKey(), remCredit));
            if (remDebt < 0) debtors.offer(Map.entry(debtor.getKey(), remDebt));
        }
        return settlements;
    }

    public Map<String, Long> getBalances() {
        return Collections.unmodifiableMap(netBalances);
    }
}
