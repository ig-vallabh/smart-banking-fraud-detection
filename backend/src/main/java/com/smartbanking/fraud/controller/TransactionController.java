package com.smartbanking.fraud.controller;

import com.smartbanking.fraud.dto.TransactionRequest;
import com.smartbanking.fraud.dto.TransactionResponse;
import com.smartbanking.fraud.service.TransactionService;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/transactions")
public class TransactionController {

    private final TransactionService transactionService;

    public TransactionController(TransactionService transactionService) {
        this.transactionService = transactionService;
    }

    @GetMapping
    public ResponseEntity<List<TransactionResponse>> listTransactions() {
        return ResponseEntity.ok(transactionService.getAllTransactions());
    }

    @GetMapping("/{transactionCode}")
    public ResponseEntity<TransactionResponse> getTransaction(@PathVariable String transactionCode) {
        return ResponseEntity.ok(transactionService.getByCode(transactionCode));
    }

    @PostMapping
    public ResponseEntity<TransactionResponse> createTransaction(
            @Valid @RequestBody TransactionRequest request,
            Authentication authentication) {
        String username = authentication != null ? authentication.getName() : null;
        return ResponseEntity.ok(transactionService.createAndEvaluateTransaction(request, username));
    }

    @PostMapping("/simulate")
    public ResponseEntity<TransactionResponse> simulateTransaction(
            @RequestParam(defaultValue = "false") boolean highRisk,
            Authentication authentication) {
        String username = authentication != null ? authentication.getName() : null;
        return ResponseEntity.ok(transactionService.simulateRandomTransaction(highRisk, username));
    }
}
