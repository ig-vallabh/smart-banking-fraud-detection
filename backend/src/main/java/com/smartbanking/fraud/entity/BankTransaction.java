package com.smartbanking.fraud.entity;

import jakarta.persistence.*;
import java.math.BigDecimal;
import java.time.Instant;

/**
 * Simulated banking transaction entity with AI fraud score and blockchain integrity metadata.
 * Uses synthetic customer identifiers only (never real banking credentials or PII).
 */
@Entity
@Table(name = "transactions")
public class BankTransaction {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "transaction_code", nullable = false, unique = true, length = 64)
    private String transactionCode;

    @Column(name = "customer_id", nullable = false, length = 40)
    private String customerId;

    @Column(nullable = false, precision = 14, scale = 2)
    private BigDecimal amount;

    @Column(nullable = false, length = 10)
    private String currency = "INR";

    @Column(nullable = false, length = 100)
    private String location;

    @Column(name = "merchant_category", nullable = false, length = 60)
    private String merchantCategory;

    @Column(name = "device_type", nullable = false, length = 40)
    private String deviceType;

    @Column(name = "transaction_hour", nullable = false)
    private int transactionHour;

    @Column(name = "is_international", nullable = false)
    private boolean international;

    @Column(name = "failed_attempts_24h", nullable = false)
    private int failedAttempts24h;

    @Column(name = "distance_from_home_km", nullable = false)
    private double distanceFromHomeKm;

    @Column(name = "transaction_timestamp", nullable = false)
    private Instant transactionTimestamp = Instant.now();

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 30)
    private TransactionStatus status = TransactionStatus.LEGITIMATE;

    @Column(name = "fraud_probability", nullable = false)
    private double fraudProbability;

    @Column(name = "risk_score", nullable = false)
    private int riskScore;

    @Column(name = "prediction_label", nullable = false, length = 30)
    private String predictionLabel = "LEGITIMATE";

    @Column(name = "model_version", length = 40)
    private String modelVersion = "rf-v1";

    @Column(name = "payload_hash", length = 66)
    private String payloadHash;

    @Column(name = "blockchain_tx_hash", length = 80)
    private String blockchainTxHash;

    @Column(name = "blockchain_verified", nullable = false)
    private boolean blockchainVerified = false;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "created_by_user_id")
    private User createdBy;

    public BankTransaction() {}

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public String getTransactionCode() { return transactionCode; }
    public void setTransactionCode(String transactionCode) { this.transactionCode = transactionCode; }

    public String getCustomerId() { return customerId; }
    public void setCustomerId(String customerId) { this.customerId = customerId; }

    public BigDecimal getAmount() { return amount; }
    public void setAmount(BigDecimal amount) { this.amount = amount; }

    public String getCurrency() { return currency; }
    public void setCurrency(String currency) { this.currency = currency; }

    public String getLocation() { return location; }
    public void setLocation(String location) { this.location = location; }

    public String getMerchantCategory() { return merchantCategory; }
    public void setMerchantCategory(String merchantCategory) { this.merchantCategory = merchantCategory; }

    public String getDeviceType() { return deviceType; }
    public void setDeviceType(String deviceType) { this.deviceType = deviceType; }

    public int getTransactionHour() { return transactionHour; }
    public void setTransactionHour(int transactionHour) { this.transactionHour = transactionHour; }

    public boolean isInternational() { return international; }
    public void setInternational(boolean international) { this.international = international; }

    public int getFailedAttempts24h() { return failedAttempts24h; }
    public void setFailedAttempts24h(int failedAttempts24h) { this.failedAttempts24h = failedAttempts24h; }

    public double getDistanceFromHomeKm() { return distanceFromHomeKm; }
    public void setDistanceFromHomeKm(double distanceFromHomeKm) { this.distanceFromHomeKm = distanceFromHomeKm; }

    public Instant getTransactionTimestamp() { return transactionTimestamp; }
    public void setTransactionTimestamp(Instant transactionTimestamp) { this.transactionTimestamp = transactionTimestamp; }

    public TransactionStatus getStatus() { return status; }
    public void setStatus(TransactionStatus status) { this.status = status; }

    public double getFraudProbability() { return fraudProbability; }
    public void setFraudProbability(double fraudProbability) { this.fraudProbability = fraudProbability; }

    public int getRiskScore() { return riskScore; }
    public void setRiskScore(int riskScore) { this.riskScore = riskScore; }

    public String getPredictionLabel() { return predictionLabel; }
    public void setPredictionLabel(String predictionLabel) { this.predictionLabel = predictionLabel; }

    public String getModelVersion() { return modelVersion; }
    public void setModelVersion(String modelVersion) { this.modelVersion = modelVersion; }

    public String getPayloadHash() { return payloadHash; }
    public void setPayloadHash(String payloadHash) { this.payloadHash = payloadHash; }

    public String getBlockchainTxHash() { return blockchainTxHash; }
    public void setBlockchainTxHash(String blockchainTxHash) { this.blockchainTxHash = blockchainTxHash; }

    public boolean isBlockchainVerified() { return blockchainVerified; }
    public void setBlockchainVerified(boolean blockchainVerified) { this.blockchainVerified = blockchainVerified; }

    public User getCreatedBy() { return createdBy; }
    public void setCreatedBy(User createdBy) { this.createdBy = createdBy; }
}
