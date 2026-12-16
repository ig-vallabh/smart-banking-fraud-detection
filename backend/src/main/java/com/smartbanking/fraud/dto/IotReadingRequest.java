package com.smartbanking.fraud.dto;

import jakarta.validation.constraints.NotBlank;

public class IotReadingRequest {

    @NotBlank(message = "ATM ID is required")
    private String atmId;

    @NotBlank(message = "Location is required")
    private String location;

    private boolean motionDetected;
    private boolean doorOpen;
    private double vibrationLevel = 0.1;
    private double temperatureC = 25.0;
    private boolean authorizedMaintenance = false;
    private String sourceMode = "HARDWARE_ESP32";

    public String getAtmId() { return atmId; }
    public void setAtmId(String atmId) { this.atmId = atmId; }

    public String getLocation() { return location; }
    public void setLocation(String location) { this.location = location; }

    public boolean isMotionDetected() { return motionDetected; }
    public void setMotionDetected(boolean motionDetected) { this.motionDetected = motionDetected; }

    public boolean isDoorOpen() { return doorOpen; }
    public void setDoorOpen(boolean doorOpen) { this.doorOpen = doorOpen; }

    public double getVibrationLevel() { return vibrationLevel; }
    public void setVibrationLevel(double vibrationLevel) { this.vibrationLevel = vibrationLevel; }

    public double getTemperatureC() { return temperatureC; }
    public void setTemperatureC(double temperatureC) { this.temperatureC = temperatureC; }

    public boolean isAuthorizedMaintenance() { return authorizedMaintenance; }
    public void setAuthorizedMaintenance(boolean authorizedMaintenance) { this.authorizedMaintenance = authorizedMaintenance; }

    public String getSourceMode() { return sourceMode; }
    public void setSourceMode(String sourceMode) { this.sourceMode = sourceMode; }
}
