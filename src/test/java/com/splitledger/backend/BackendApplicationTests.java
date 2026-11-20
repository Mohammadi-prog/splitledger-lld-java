package com.splitledger.backend;

import com.splitledger.backend.dto.ExpenseRequest;
import com.splitledger.backend.service.SplitService;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;

class BackendApplicationTests {
	@Test
	void testEqualSplitAndSettlement() {
		SplitService service = new SplitService();

		ExpenseRequest req = new ExpenseRequest();
		req.paidByPaise = Map.of("Aarav", 30000L);
		req.sharesPaise = Map.of("Aarav", 10000L, "Diya", 10000L, "Rohan", 10000L);

		Map<String, Object> result = service.addExpense(req);
		List<String> settlements = (List<String>) result.get("settlements");

		assertEquals(2, settlements.size());
		assertTrue(settlements.contains("Diya pays Aarav ₹100.00"));
		assertTrue(settlements.contains("Rohan pays Aarav ₹100.00"));
	}

	@Test
	void testMismatchedTotalsThrowsException() {
		SplitService service = new SplitService();

		ExpenseRequest badReq = new ExpenseRequest();
		badReq.paidByPaise = Map.of("Aarav", 30000L);
		badReq.sharesPaise = Map.of("Diya", 10000L); // Only 10000 instead of 30000

		assertThrows(IllegalArgumentException.class, () -> service.addExpense(badReq));
	}
}
