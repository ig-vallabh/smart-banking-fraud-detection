package com.smartbanking.fraud.service;

import com.smartbanking.fraud.dto.DashboardSummaryResponse;
import com.smartbanking.fraud.dto.TransactionResponse;
import com.smartbanking.fraud.entity.IotSensorLog;
import com.smartbanking.fraud.entity.SecurityAlert;
import com.smartbanking.fraud.entity.TransactionStatus;
import com.smartbanking.fraud.repository.BankTransactionRepository;
import com.smartbanking.fraud.repository.SecurityAlertRepository;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.util.List;

@Service
public class DashboardService {

    private final BankTransactionRepository transactionRepository;
    private final SecurityAlertRepository alertRepository;
    private final IotSecurityService iotSecurityService;
    private final BlockchainService blockchainService;
    private final AiFraudClientService aiClient;

    public DashboardService(BankTransactionRepository transactionRepository,
                            SecurityAlertRepository alertRepository,
                            IotSecurityService iotSecurityService,
                            BlockchainService blockchainService,
                            AiFraudClientService aiClient) {
        this.transactionRepository = transactionRepository;
        this.alertRepository = alertRepository;
        this.iotSecurityService = iotSecurityService;
        this.blockchainService = blockchainService;
        this.aiClient = aiClient;
    }

    public DashboardSummaryResponse getSummary() {
        long total = transactionRepository.count();
        long legitimate = transactionRepository.countByStatus(TransactionStatus.LEGITIMATE);
        long suspicious = transactionRepository.countByStatus(TransactionStatus.SUSPICIOUS);
        double fraudPct = total == 0 ? 0.0 : Math.round((suspicious * 10000.0) / total) / 100.0;
        BigDecimal totalValue = transactionRepository.sumTotalAmount();

        IotSensorLog latestIot = iotSecurityService.getLatestLog();
        String atmStatus = latestIot == null ? "NO_DATA" : latestIot.getSecurityStatus().name();

        List<TransactionResponse> recentSuspicious = transactionRepository
                .findTop10ByStatusOrderByTransactionTimestampDesc(TransactionStatus.SUSPICIOUS)
                .stream()
                .map(TransactionResponse::fromEntity)
                .toList();

        List<SecurityAlert> alerts = alertRepository.findAllByOrderByCreatedAtDesc()
                .stream()
                .limit(15)
                .toList();

        DashboardSummaryResponse summary = new DashboardSummaryResponse();
        summary.setTotalTransactions(total);
        summary.setLegitimateTransactions(legitimate);
        summary.setSuspiciousTransactions(suspicious);
        summary.setFraudDetectionPercentage(fraudPct);
        summary.setTotalTransactionValue(totalValue);
        summary.setBlockchainVerifiedCount(transactionRepository.countByBlockchainVerifiedTrue());
        summary.setBlockchainConnected(blockchainService.isBlockchainConnected());
        summary.setAiServiceHealthy(aiClient.isAiServiceHealthy());
        summary.setUnresolvedAlertsCount(alertRepository.countByResolvedFalse());
        summary.setAtmSecurityStatus(atmStatus);
        summary.setLatestIotReading(latestIot);
        summary.setRecentSuspiciousActivities(recentSuspicious);
        summary.setRecentAlerts(alerts);
        return summary;
    }

    public List<SecurityAlert> getAllAlerts() {
        return alertRepository.findAllByOrderByCreatedAtDesc();
    }

    public SecurityAlert resolveAlert(Long id) {
        SecurityAlert alert = alertRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Alert not found: " + id));
        alert.setResolved(true);
        return alertRepository.save(alert);
    }
}
