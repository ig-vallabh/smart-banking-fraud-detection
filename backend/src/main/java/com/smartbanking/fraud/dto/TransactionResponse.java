package com.smartbanking.fraud.dto;

import com.smartbanking.fraud.entity.BankTransaction;
import java.math.BigDecimal;
import java.time.Instant;

public class TransactionResponse {
    private Long id;
    private String transactionCode;
    private String customerId;
    private BigDecimal amount;
    private String currency;
    private String location;
    private String merchantCategory;
    private String deviceType;
    private int transactionHour;
    private boolean international;
    private int failedAttempts24h;
    private double distanceFromHomeKm;
    private Instant transactionTimestamp;
    private String status;
    private double fraudProbability;
    private int riskScore;
    private String predictionLabel;
    private String modelVersion;
    private String payloadHash;
    private String blockchainTxHash;
    private boolean blockchainVerified;

    public static TransactionResponse fromEntity(BankTransaction tx) {
        TransactionResponse r = new TransactionResponse();
        r.id = tx.getId();
        r.transactionCode = tx.getTransactionCode();
        r.customerId = tx.getCustomerId();
        r.amount = tx.getAmount();
        r.currency = tx.getCurrency();
        r.location = tx.getLocation();
        r.merchantCategory = tx.getMerchantCategory();
        r.deviceType = tx.getDeviceType();
        r.transactionHour = tx.getTransactionHour();
        r.international = tx.isInternational();
        r.failedAttempts24h = tx.getFailedAttempts24h();
        r.distanceFromHomeKm = tx.getDistanceFromHomeKm();
        r.transactionTimestamp = tx.getTransactionTimestamp();
        r.status = tx.getStatus().name();
        r.fraudProbability = tx.getFraudProbability();
        r.riskScore = tx.getRiskScore();
        r.predictionLabel = tx.getPredictionLabel();
        r.modelVersion = tx.getModelVersion();
        r.payloadHash = tx.getPayloadHash();
        r.blockchainTxHash = tx.getBlockchainTxHash();
        r.blockchainVerified = tx.isBlockchainVerified();
        return r;
    }

    public Long getId() { return id; }
    public String getTransactionCode() { return transactionCode; }
    public String getCustomerId() { return customerId; }
    public BigDecimal getAmount() { return amount; }
    public String getCurrency() { return currency; }
    public String getLocation() { return location; }
    public String getMerchantCategory() { return merchantCategory; }
    public String getDeviceType() { return deviceType; }
    public int getTransactionHour() { return transactionHour; }
    public boolean isInternational() { return international; }
    public int getFailedAttempts24h() { return failedAttempts24h; }
    public double getDistanceFromHomeKm() { return distanceFromHomeKm; }
    public Instant getTransactionTimestamp() { return transactionTimestamp; }
    public String getStatus() { return status; }
    public double getFraudProbability() { return fraudProbability; }
    public int getRiskScore() { return riskScore; }
    public String getPredictionLabel() { return predictionLabel; }
    public String getModelVersion() { return modelVersion; }
    public String getPayloadHash() { return payloadHash; }
    public String getBlockchainTxHash() { return blockchainTxHash; }
    public boolean isBlockchainVerified() { return blockchainVerified; }
}
