package com.smartbanking.fraud.dto;

import com.fasterxml.jackson.annotation.JsonProperty;

public class AiPredictionResponse {
    private String prediction;

    @JsonProperty("fraud_probability")
    private double fraudProbability;

    @JsonProperty("risk_score")
    private int riskScore;

    @JsonProperty("risk_level")
    private String riskLevel;

    @JsonProperty("model_version")
    private String modelVersion;

    private String disclaimer;

    public String getPrediction() { return prediction; }
    public void setPrediction(String prediction) { this.prediction = prediction; }

    public double getFraudProbability() { return fraudProbability; }
    public void setFraudProbability(double fraudProbability) { this.fraudProbability = fraudProbability; }

    public int getRiskScore() { return riskScore; }
    public void setRiskScore(int riskScore) { this.riskScore = riskScore; }

    public String getRiskLevel() { return riskLevel; }
    public void setRiskLevel(String riskLevel) { this.riskLevel = riskLevel; }

    public String getModelVersion() { return modelVersion; }
    public void setModelVersion(String modelVersion) { this.modelVersion = modelVersion; }

    public String getDisclaimer() { return disclaimer; }
    public void setDisclaimer(String disclaimer) { this.disclaimer = disclaimer; }
}
