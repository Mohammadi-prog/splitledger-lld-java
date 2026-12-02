package com.splitledger.backend;

import com.splitledger.backend.dto.ExpenseRequest;
import com.splitledger.backend.service.SplitService;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;

class BackendApplicationTests {

	@Test
	void testEqualSplitAndTwoHeapSettlement() {
		SplitService service = new SplitService();

		ExpenseRequest req = new ExpenseRequest();
		req.description = "Team Dinner";
		req.splitType = "EQUAL";
		req.paidByPaise = Map.of("Aarav", 200000L, "Priya", 100000L);
		req.participants = List.of("Aarav", "Priya", "Rohan");

		Map<String, Object> summary = service.addExpense(req);
		@SuppressWarnings("unchecked")
		Map<String, Long> balances = (Map<String, Long>) summary.get("netBalancesPaise");

		assertEquals(100000L, balances.get("Aarav"));
		assertEquals(0L, balances.get("Priya"));
		assertEquals(-100000L, balances.get("Rohan"));
	}

	@Test
	void testExactSplitMismatchThrowsException() {
		SplitService service = new SplitService();

		ExpenseRequest badReq = new ExpenseRequest();
		badReq.description = "Invalid Split";
		badReq.splitType = "EXACT";
		badReq.paidByPaise = Map.of("Aarav", 100000L);
		badReq.customValuesPaise = Map.of("Aarav", 60000L, "Priya", 30000L); // Sums to 90000 != 100000

		assertThrows(IllegalArgumentException.class, () -> service.addExpense(badReq));
	}
}
