package com.splitledger.backend;

import com.splitledger.backend.dto.ExpenseRequest;
import com.splitledger.backend.service.SplitService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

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
    public ResponseEntity<?> addExpense(@RequestBody ExpenseRequest request) {
        try {
            return ResponseEntity.ok(splitService.addExpense(request));
        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest().body(Map.of("error", e.getMessage()));
        }
    }

    @PostMapping("/settle")
    public ResponseEntity<?> settle(@RequestBody Map<String, Object> body) {
        try {
            String from = (String) body.get("from");
            String to = (String) body.get("to");
            long amountPaise = ((Number) body.get("amountPaise")).longValue();
            return ResponseEntity.ok(splitService.recordSettlement(from, to, amountPaise));
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(Map.of("error", e.getMessage()));
        }
    }

    @GetMapping("/summary")
    public ResponseEntity<?> getSummary() {
        return ResponseEntity.ok(splitService.getSummary());
    }

    @PostMapping("/reset")
    public ResponseEntity<?> reset() {
        splitService.reset();
        return ResponseEntity.ok(Map.of("message", "Ledger reset successfully"));
    }
}
