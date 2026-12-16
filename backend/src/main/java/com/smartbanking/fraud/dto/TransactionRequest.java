package com.smartbanking.fraud.dto;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import java.math.BigDecimal;

public class TransactionRequest {

    @NotBlank(message = "Synthetic customerId is required")
    private String customerId;

    @NotNull(message = "Amount is required")
    @DecimalMin(value = "1.0", message = "Amount must be positive")
    private BigDecimal amount;

    private String currency = "INR";

    @NotBlank(message = "Location is required")
    private String location;

    @NotBlank(message = "Merchant category is required")
    private String merchantCategory;

    @NotBlank(message = "Device type is required")
    private String deviceType;

    @Min(0)
    @Max(23)
    private int transactionHour = 12;

    private boolean international = false;

    @Min(0)
    private int failedAttempts24h = 0;

    @Min(0)
    private double distanceFromHomeKm = 5.0;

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
}
