package com.smartbanking.fraud.dto;

import com.smartbanking.fraud.entity.IotSensorLog;
import com.smartbanking.fraud.entity.SecurityAlert;
import java.math.BigDecimal;
import java.util.List;

public class DashboardSummaryResponse {
    private long totalTransactions;
    private long legitimateTransactions;
    private long suspiciousTransactions;
    private double fraudDetectionPercentage;
    private BigDecimal totalTransactionValue;
    private long blockchainVerifiedCount;
    private boolean blockchainConnected;
    private boolean aiServiceHealthy;
    private long unresolvedAlertsCount;
    private String atmSecurityStatus;
    private IotSensorLog latestIotReading;
    private List<TransactionResponse> recentSuspiciousActivities;
    private List<SecurityAlert> recentAlerts;

    public long getTotalTransactions() { return totalTransactions; }
    public void setTotalTransactions(long totalTransactions) { this.totalTransactions = totalTransactions; }

    public long getLegitimateTransactions() { return legitimateTransactions; }
    public void setLegitimateTransactions(long legitimateTransactions) { this.legitimateTransactions = legitimateTransactions; }

    public long getSuspiciousTransactions() { return suspiciousTransactions; }
    public void setSuspiciousTransactions(long suspiciousTransactions) { this.suspiciousTransactions = suspiciousTransactions; }

    public double getFraudDetectionPercentage() { return fraudDetectionPercentage; }
    public void setFraudDetectionPercentage(double fraudDetectionPercentage) { this.fraudDetectionPercentage = fraudDetectionPercentage; }

    public BigDecimal getTotalTransactionValue() { return totalTransactionValue; }
    public void setTotalTransactionValue(BigDecimal totalTransactionValue) { this.totalTransactionValue = totalTransactionValue; }

    public long getBlockchainVerifiedCount() { return blockchainVerifiedCount; }
    public void setBlockchainVerifiedCount(long blockchainVerifiedCount) { this.blockchainVerifiedCount = blockchainVerifiedCount; }

    public boolean isBlockchainConnected() { return blockchainConnected; }
    public void setBlockchainConnected(boolean blockchainConnected) { this.blockchainConnected = blockchainConnected; }

    public boolean isAiServiceHealthy() { return aiServiceHealthy; }
    public void setAiServiceHealthy(boolean aiServiceHealthy) { this.aiServiceHealthy = aiServiceHealthy; }

    public long getUnresolvedAlertsCount() { return unresolvedAlertsCount; }
    public void setUnresolvedAlertsCount(long unresolvedAlertsCount) { this.unresolvedAlertsCount = unresolvedAlertsCount; }

    public String getAtmSecurityStatus() { return atmSecurityStatus; }
    public void setAtmSecurityStatus(String atmSecurityStatus) { this.atmSecurityStatus = atmSecurityStatus; }

    public IotSensorLog getLatestIotReading() { return latestIotReading; }
    public void setLatestIotReading(IotSensorLog latestIotReading) { this.latestIotReading = latestIotReading; }

    public List<TransactionResponse> getRecentSuspiciousActivities() { return recentSuspiciousActivities; }
    public void setRecentSuspiciousActivities(List<TransactionResponse> recentSuspiciousActivities) { this.recentSuspiciousActivities = recentSuspiciousActivities; }

    public List<SecurityAlert> getRecentAlerts() { return recentAlerts; }
    public void setRecentAlerts(List<SecurityAlert> recentAlerts) { this.recentAlerts = recentAlerts; }
}
