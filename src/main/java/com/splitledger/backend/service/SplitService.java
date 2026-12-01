package com.splitledger.backend.service;

import com.splitledger.backend.dto.ExpenseRequest;
import com.splitledger.backend.strategy.SplitStrategy;
import com.splitledger.backend.strategy.SplitStrategyFactory;
import org.springframework.stereotype.Service;

import java.util.*;

@Service
public class SplitService {

    private final Map<String, Long> netBalances = new LinkedHashMap<>();
    private final List<Map<String, Object>> expenseHistory = new ArrayList<>();
    private final List<Map<String, Object>> settlementHistory = new ArrayList<>();

    public synchronized Map<String, Object> addExpense(ExpenseRequest request) {
        if (request == null || request.paidByPaise == null || request.paidByPaise.isEmpty()) {
            throw new IllegalArgumentException("At least one payer is required.");
        }

        long totalPaidPaise = 0L;
        for (Map.Entry<String, Long> entry : request.paidByPaise.entrySet()) {
            long paid = entry.getValue() == null ? 0L : entry.getValue();
            if (paid < 0) {
                throw new IllegalArgumentException("Paid amount cannot be negative for: " + entry.getKey());
            }
            totalPaidPaise += paid;
        }

        if (totalPaidPaise <= 0) {
            throw new IllegalArgumentException("Total paid amount must be greater than 0 paise.");
        }

        String splitType = (request.splitType == null || request.splitType.isBlank()) ? "EQUAL" : request.splitType;
        SplitStrategy strategy = SplitStrategyFactory.getStrategy(splitType);
        Map<String, Long> sharesPaise = strategy.calculateSplits(
                totalPaidPaise,
                request.participants,
                request.customValuesPaise
        );

        // Net Balance = Total Paid - Total Expense Share
        request.paidByPaise.forEach((person, paid) ->
                netBalances.put(person, netBalances.getOrDefault(person, 0L) + paid));

        sharesPaise.forEach((person, share) ->
                netBalances.put(person, netBalances.getOrDefault(person, 0L) - share));

        Map<String, Object> record = new LinkedHashMap<>();
        record.put("description", request.description == null ? "Expense" : request.description);
        record.put("splitType", splitType.toUpperCase());
        record.put("totalAmountPaise", totalPaidPaise);
        record.put("paidByPaise", request.paidByPaise);
        record.put("sharesPaise", sharesPaise);
        expenseHistory.add(0, record);

        return getSummary();
    }

    public synchronized Map<String, Object> recordSettlement(String fromUser, String toUser, long amountPaise) {
        if (fromUser == null || toUser == null || fromUser.equals(toUser)) {
            throw new IllegalArgumentException("Invalid settlement participants.");
        }
        if (amountPaise <= 0) {
            throw new IllegalArgumentException("Settlement amount must be greater than 0 paise.");
        }

        netBalances.put(fromUser, netBalances.getOrDefault(fromUser, 0L) + amountPaise);
        netBalances.put(toUser, netBalances.getOrDefault(toUser, 0L) - amountPaise);

        settlementHistory.add(0, Map.of(
                "from", fromUser,
                "to", toUser,
                "amountPaise", amountPaise
        ));

        return getSummary();
    }

    public synchronized Map<String, Object> getSummary() {
        return Map.of(
                "netBalancesPaise", new LinkedHashMap<>(netBalances),
                "settlements", simplifyDebts(netBalances),
                "expenses", new ArrayList<>(expenseHistory),
                "settlementHistory", new ArrayList<>(settlementHistory)
        );
    }

    public synchronized void reset() {
        netBalances.clear();
        expenseHistory.clear();
        settlementHistory.clear();
    }

    public List<Map<String, Object>> simplifyDebts(Map<String, Long> balances) {
        PriorityQueue<Map.Entry<String, Long>> creditors = new PriorityQueue<>(
                (a, b) -> Long.compare(b.getValue(), a.getValue()));
        PriorityQueue<Map.Entry<String, Long>> debtors = new PriorityQueue<>(
                (a, b) -> Long.compare(b.getValue(), a.getValue()));

        for (Map.Entry<String, Long> entry : balances.entrySet()) {
            if (entry.getValue() > 0) {
                creditors.offer(new AbstractMap.SimpleEntry<>(entry.getKey(), entry.getValue()));
            } else if (entry.getValue() < 0) {
                debtors.offer(new AbstractMap.SimpleEntry<>(entry.getKey(), -entry.getValue()));
            }
        }

        List<Map<String, Object>> plan = new ArrayList<>();
        while (!debtors.isEmpty() && !creditors.isEmpty()) {
            var debtor = debtors.poll();
            var creditor = creditors.poll();

            long settlePaise = Math.min(debtor.getValue(), creditor.getValue());
            plan.add(Map.of(
                    "from", debtor.getKey(),
                    "to", creditor.getKey(),
                    "amountPaise", settlePaise,
                    "display", String.format("%s pays %s: ₹%.2f", debtor.getKey(), creditor.getKey(), settlePaise / 100.0)
            ));

            if (debtor.getValue() > settlePaise) {
                debtors.offer(new AbstractMap.SimpleEntry<>(debtor.getKey(), debtor.getValue() - settlePaise));
            }
            if (creditor.getValue() > settlePaise) {
                creditors.offer(new AbstractMap.SimpleEntry<>(creditor.getKey(), creditor.getValue() - settlePaise));
            }
        }
        return plan;
    }
}
