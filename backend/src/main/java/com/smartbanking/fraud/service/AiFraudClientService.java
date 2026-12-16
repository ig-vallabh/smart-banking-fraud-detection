package com.smartbanking.fraud.service;

import com.smartbanking.fraud.dto.AiPredictionResponse;
import com.smartbanking.fraud.dto.TransactionRequest;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;

import java.util.HashMap;
import java.util.Map;

/**
 * Calls the Python Scikit-learn AI microservice for transaction fraud probability and risk scoring.
 * Falls back to a transparent heuristic score only when the Python AI server is offline.
 */
@Service
public class AiFraudClientService {

    private static final Logger log = LoggerFactory.getLogger(AiFraudClientService.class);

    private final RestTemplate restTemplate = new RestTemplate();
    private final String aiServiceUrl;

    public AiFraudClientService(@Value("${app.ai.service-url}") String aiServiceUrl) {
        this.aiServiceUrl = aiServiceUrl;
    }

    public boolean isAiServiceHealthy() {
        try {
            ResponseEntity<Map> res = restTemplate.getForEntity(aiServiceUrl + "/health", Map.class);
            return res.getStatusCode().is2xxSuccessful();
        } catch (Exception ex) {
            return false;
        }
    }

    public AiPredictionResponse predictFraud(TransactionRequest req) {
        Map<String, Object> payload = new HashMap<>();
        payload.put("amount", req.getAmount().doubleValue());
        payload.put("transaction_hour", req.getTransactionHour());
        payload.put("is_international", req.isInternational() ? 1 : 0);
        payload.put("location", req.getLocation());
        payload.put("merchant_category", req.getMerchantCategory());
        payload.put("device_type", req.getDeviceType());
        payload.put("failed_attempts_24h", req.getFailedAttempts24h());
        payload.put("distance_from_home_km", req.getDistanceFromHomeKm());

        try {
            ResponseEntity<AiPredictionResponse> response = restTemplate.postForEntity(
                    aiServiceUrl + "/predict", payload, AiPredictionResponse.class);
            if (response.getStatusCode().is2xxSuccessful() && response.getBody() != null) {
                return response.getBody();
            }
        } catch (Exception ex) {
            log.warn("Python AI service unreachable at {} ({}). Using offline fallback scoring.",
                    aiServiceUrl, ex.getMessage());
        }

        return fallbackPrediction(req);
    }

    private AiPredictionResponse fallbackPrediction(TransactionRequest req) {
        double score = 0.05;
        if (req.getAmount().doubleValue() > 75000) score += 0.35;
        if (req.isInternational()) score += 0.25;
        if (req.getFailedAttempts24h() >= 3) score += 0.25;
        if (req.getDistanceFromHomeKm() > 500) score += 0.15;
        if (req.getTransactionHour() >= 0 && req.getTransactionHour() <= 4) score += 0.10;
        score = Math.min(0.99, score);

        AiPredictionResponse fallback = new AiPredictionResponse();
        fallback.setFraudProbability(Math.round(score * 10000.0) / 10000.0);
        int riskScore = (int) Math.round(score * 100);
        fallback.setRiskScore(riskScore);
        fallback.setPrediction(riskScore >= 55 ? "SUSPICIOUS" : "LEGITIMATE");
        fallback.setRiskLevel(riskScore >= 75 ? "HIGH" : (riskScore >= 45 ? "MEDIUM" : "LOW"));
        fallback.setModelVersion("fallback-heuristic-offline");
        fallback.setDisclaimer("AI service offline; heuristic estimate does not guarantee fraud detection.");
        return fallback;
    }
}
