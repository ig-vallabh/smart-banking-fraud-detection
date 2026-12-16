package com.smartbanking.fraud.service;

import com.smartbanking.fraud.dto.AiPredictionResponse;
import com.smartbanking.fraud.dto.TransactionRequest;
import com.smartbanking.fraud.dto.TransactionResponse;
import com.smartbanking.fraud.entity.*;
import com.smartbanking.fraud.repository.BankTransactionRepository;
import com.smartbanking.fraud.repository.SecurityAlertRepository;
import com.smartbanking.fraud.repository.UserRepository;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.time.Instant;
import java.time.ZoneOffset;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Random;
import java.util.UUID;

@Service
public class TransactionService {

    private static final String[] LOCATIONS = {
            "Bengaluru, IN", "Mumbai, IN", "Hyderabad, IN", "Delhi, IN", "London, UK", "Singapore, SG"
    };
    private static final String[] CATEGORIES = {
            "GROCERY", "UTILITIES", "RETAIL", "ELECTRONICS", "TRAVEL", "WIRE_TRANSFER"
    };
    private static final String[] DEVICES = {
            "MOBILE_APP", "WEB_BROWSER", "POS_TERMINAL", "ATM_CARD"
    };

    private final BankTransactionRepository transactionRepository;
    private final SecurityAlertRepository alertRepository;
    private final UserRepository userRepository;
    private final AiFraudClientService aiClient;
    private final BlockchainService blockchainService;
    private final Random random = new Random();

    public TransactionService(BankTransactionRepository transactionRepository,
                              SecurityAlertRepository alertRepository,
                              UserRepository userRepository,
                              AiFraudClientService aiClient,
                              BlockchainService blockchainService) {
        this.transactionRepository = transactionRepository;
        this.alertRepository = alertRepository;
        this.userRepository = userRepository;
        this.aiClient = aiClient;
        this.blockchainService = blockchainService;
    }

    public TransactionResponse createAndEvaluateTransaction(TransactionRequest request, String username) {
        AiPredictionResponse prediction = aiClient.predictFraud(request);

        BankTransaction tx = new BankTransaction();
        tx.setTransactionCode(generateTransactionCode());
        tx.setCustomerId(request.getCustomerId());
        tx.setAmount(request.getAmount());
        tx.setCurrency(request.getCurrency() == null ? "INR" : request.getCurrency());
        tx.setLocation(request.getLocation());
        tx.setMerchantCategory(request.getMerchantCategory());
        tx.setDeviceType(request.getDeviceType());
        tx.setTransactionHour(request.getTransactionHour());
        tx.setInternational(request.isInternational());
        tx.setFailedAttempts24h(request.getFailedAttempts24h());
        tx.setDistanceFromHomeKm(request.getDistanceFromHomeKm());
        tx.setTransactionTimestamp(Instant.now());

        tx.setFraudProbability(prediction.getFraudProbability());
        tx.setRiskScore(prediction.getRiskScore());
        tx.setPredictionLabel(prediction.getPrediction());
        tx.setModelVersion(prediction.getModelVersion());
        tx.setStatus("SUSPICIOUS".equalsIgnoreCase(prediction.getPrediction())
                ? TransactionStatus.SUSPICIOUS
                : TransactionStatus.LEGITIMATE);

        if (username != null) {
            userRepository.findByUsername(username).ifPresent(tx::setCreatedBy);
        }

        BankTransaction saved = transactionRepository.save(tx);
        saved = blockchainService.recordTransactionOnChain(saved);

        if (saved.getStatus() == TransactionStatus.SUSPICIOUS) {
            createFraudAlert(saved);
        }

        return TransactionResponse.fromEntity(saved);
    }

    public TransactionResponse simulateRandomTransaction(boolean highRiskScenario, String username) {
        TransactionRequest req = new TransactionRequest();
        req.setCustomerId("CUST-SYN-" + (1000 + random.nextInt(9000)));
        req.setCurrency("INR");

        if (highRiskScenario) {
            req.setAmount(BigDecimal.valueOf(95000 + random.nextInt(150000)));
            req.setLocation(random.nextBoolean() ? "Moscow, RU" : "Lagos, NG");
            req.setMerchantCategory("WIRE_TRANSFER");
            req.setDeviceType("WEB_BROWSER");
            req.setTransactionHour(random.nextInt(4));
            req.setInternational(true);
            req.setFailedAttempts24h(3 + random.nextInt(4));
            req.setDistanceFromHomeKm(3200 + random.nextInt(4000));
        } else {
            req.setAmount(BigDecimal.valueOf(250 + random.nextInt(4500)));
            req.setLocation(LOCATIONS[random.nextInt(4)]);
            req.setMerchantCategory(CATEGORIES[random.nextInt(3)]);
            req.setDeviceType(DEVICES[random.nextInt(3)]);
            req.setTransactionHour(9 + random.nextInt(12));
            req.setInternational(false);
            req.setFailedAttempts24h(0);
            req.setDistanceFromHomeKm(1.0 + random.nextInt(25));
        }

        return createAndEvaluateTransaction(req, username);
    }

    public List<TransactionResponse> getAllTransactions() {
        return transactionRepository.findAllByOrderByTransactionTimestampDesc()
                .stream()
                .map(TransactionResponse::fromEntity)
                .toList();
    }

    public TransactionResponse getByCode(String code) {
        BankTransaction tx = transactionRepository.findByTransactionCode(code)
                .orElseThrow(() -> new IllegalArgumentException("Transaction not found: " + code));
        return TransactionResponse.fromEntity(tx);
    }

    private void createFraudAlert(BankTransaction tx) {
        SecurityAlert alert = new SecurityAlert();
        alert.setAlertType(AlertType.FRAUD_TRANSACTION);
        alert.setSeverity(tx.getRiskScore() >= 75 ? AlertSeverity.HIGH : AlertSeverity.MEDIUM);
        alert.setTitle("Suspicious Transaction Flagged: " + tx.getTransactionCode());
        alert.setDescription(String.format(
                "Customer %s | Amount: %s %s | Location: %s | AI Risk Score: %d/100 (prob=%.2f)",
                tx.getCustomerId(), tx.getAmount(), tx.getCurrency(),
                tx.getLocation(), tx.getRiskScore(), tx.getFraudProbability()
        ));
        alert.setReferenceId(tx.getTransactionCode());
        alertRepository.save(alert);
    }

    private String generateTransactionCode() {
        String datePart = DateTimeFormatter.ofPattern("yyyyMMdd")
                .withZone(ZoneOffset.UTC)
                .format(Instant.now());
        String suffix = UUID.randomUUID().toString().substring(0, 6).toUpperCase();
        return "TXN-" + datePart + "-" + suffix;
    }
}
