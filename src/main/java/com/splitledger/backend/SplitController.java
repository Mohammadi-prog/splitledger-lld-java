package com.splitledger.backend;

import com.splitledger.backend.dto.ExpenseRequest;
import com.splitledger.backend.service.SplitService;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/splits")
@CrossOrigin(origins = "*")
public class SplitController {

    private final SplitService splitService;

    public SplitController(SplitService splitService) {
        this.splitService = splitService;
    }

    @PostMapping("/expense")
    public Map<String, Object> addExpense(@RequestBody ExpenseRequest request) {
        return splitService.addExpense(request);
    }

    @GetMapping("/balances")
    public Map<String, Long> getBalances() {
        return splitService.getBalances();
    }

    @GetMapping("/settlements")
    public List<String> getSettlements() {
        return splitService.calculateSettlements();
    }
}
