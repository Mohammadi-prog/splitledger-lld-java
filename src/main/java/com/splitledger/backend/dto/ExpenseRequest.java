package com.splitledger.backend.dto;

import java.util.List;
import java.util.Map;

public class ExpenseRequest {
    public String description;
    public String splitType; // "EQUAL" or "EXACT"
    public Map<String, Long> paidByPaise;
    public List<String> participants;
    public Map<String, Long> customValuesPaise; // Required only for EXACT splits
}
