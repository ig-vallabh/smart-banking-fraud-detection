package com.smartbanking.fraud.entity;

import jakarta.persistence.*;
import java.time.Instant;

/**
 * Stores telemetry readings from ESP32 ATM security sensors (PIR motion & magnetic door sensor)
 * or from the simulated IoT mode.
 */
@Entity
@Table(name = "iot_sensor_logs")
public class IotSensorLog {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "atm_id", nullable = false, length = 40)
    private String atmId;

    @Column(nullable = false, length = 120)
    private String location;

    @Column(name = "motion_detected", nullable = false)
    private boolean motionDetected;

    @Column(name = "door_open", nullable = false)
    private boolean doorOpen;

    @Column(name = "vibration_level", nullable = false)
    private double vibrationLevel;

    @Column(name = "temperature_c", nullable = false)
    private double temperatureC;

    @Enumerated(EnumType.STRING)
    @Column(name = "security_status", nullable = false, length = 20)
    private SecurityStatus securityStatus = SecurityStatus.NORMAL;

    @Column(name = "alert_message", length = 255)
    private String alertMessage;

    @Column(name = "source_mode", nullable = false, length = 30)
    private String sourceMode = "SIMULATED";

    @Column(name = "recorded_at", nullable = false)
    private Instant recordedAt = Instant.now();

    public IotSensorLog() {}

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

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

    public SecurityStatus getSecurityStatus() { return securityStatus; }
    public void setSecurityStatus(SecurityStatus securityStatus) { this.securityStatus = securityStatus; }

    public String getAlertMessage() { return alertMessage; }
    public void setAlertMessage(String alertMessage) { this.alertMessage = alertMessage; }

    public String getSourceMode() { return sourceMode; }
    public void setSourceMode(String sourceMode) { this.sourceMode = sourceMode; }

    public Instant getRecordedAt() { return recordedAt; }
    public void setRecordedAt(Instant recordedAt) { this.recordedAt = recordedAt; }
}
