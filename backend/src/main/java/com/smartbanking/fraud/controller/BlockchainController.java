package com.smartbanking.fraud.controller;

import com.smartbanking.fraud.dto.BlockchainVerifyResponse;
import com.smartbanking.fraud.dto.TransactionResponse;
import com.smartbanking.fraud.entity.BankTransaction;
import com.smartbanking.fraud.repository.BankTransactionRepository;
import com.smartbanking.fraud.service.BlockchainService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/api/blockchain")
public class BlockchainController {

    private final BlockchainService blockchainService;
    private final BankTransactionRepository transactionRepository;

    public BlockchainController(BlockchainService blockchainService,
                                BankTransactionRepository transactionRepository) {
        this.blockchainService = blockchainService;
        this.transactionRepository = transactionRepository;
    }

    @GetMapping("/status")
    public ResponseEntity<Map<String, Object>> status() {
        return ResponseEntity.ok(Map.of(
                "connected", blockchainService.isBlockchainConnected(),
                "contractAddress", blockchainService.getContractAddress(),
                "verifiedRecordsCount", transactionRepository.countByBlockchainVerifiedTrue()
        ));
    }

    @GetMapping("/verify/{transactionCode}")
    public ResponseEntity<BlockchainVerifyResponse> verify(@PathVariable String transactionCode) {
        return ResponseEntity.ok(blockchainService.verifyTransactionIntegrity(transactionCode));
    }

    @PostMapping("/record/{transactionCode}")
    public ResponseEntity<TransactionResponse> recordNow(@PathVariable String transactionCode) {
        BankTransaction tx = transactionRepository.findByTransactionCode(transactionCode)
                .orElseThrow(() -> new IllegalArgumentException("Transaction not found: " + transactionCode));
        BankTransaction updated = blockchainService.recordTransactionOnChain(tx);
        return ResponseEntity.ok(TransactionResponse.fromEntity(updated));
    }
}
