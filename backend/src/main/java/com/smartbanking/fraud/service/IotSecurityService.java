package com.smartbanking.fraud.service;

import com.smartbanking.fraud.dto.IotReadingRequest;
import com.smartbanking.fraud.entity.AlertSeverity;
import com.smartbanking.fraud.entity.AlertType;
import com.smartbanking.fraud.entity.IotSensorLog;
import com.smartbanking.fraud.entity.SecurityAlert;
import com.smartbanking.fraud.entity.SecurityStatus;
import com.smartbanking.fraud.repository.IotSensorLogRepository;
import com.smartbanking.fraud.repository.SecurityAlertRepository;
import org.springframework.stereotype.Service;

import java.time.Instant;
import java.util.List;

@Service
public class IotSecurityService {

    private final IotSensorLogRepository iotRepository;
    private final SecurityAlertRepository alertRepository;

    public IotSecurityService(IotSensorLogRepository iotRepository, SecurityAlertRepository alertRepository) {
        this.iotRepository = iotRepository;
        this.alertRepository = alertRepository;
    }

    public IotSensorLog processReading(IotReadingRequest request) {
        IotSensorLog logEntry = new IotSensorLog();
        logEntry.setAtmId(request.getAtmId());
        logEntry.setLocation(request.getLocation());
        logEntry.setMotionDetected(request.isMotionDetected());
        logEntry.setDoorOpen(request.isDoorOpen());
        logEntry.setVibrationLevel(request.getVibrationLevel());
        logEntry.setTemperatureC(request.getTemperatureC());
        logEntry.setSourceMode(request.getSourceMode() == null ? "HARDWARE_ESP32" : request.getSourceMode());
        logEntry.setRecordedAt(Instant.now());

        SecurityStatus status = SecurityStatus.NORMAL;
        String message = "ATM enclosure secure. Normal telemetry.";
        AlertSeverity alertSeverity = null;

        if (request.isDoorOpen() && !request.isAuthorizedMaintenance()) {
            status = SecurityStatus.ALERT;
            message = "CRITICAL: Unauthorized ATM service door opening detected!";
            alertSeverity = AlertSeverity.HIGH;
        } else if (request.getVibrationLevel() >= 3.5) {
            status = SecurityStatus.ALERT;
            message = "CRITICAL: Abnormal physical vibration / tampering detected at ATM!";
            alertSeverity = AlertSeverity.HIGH;
        } else if (request.isMotionDetected() && request.getVibrationLevel() >= 1.5) {
            status = SecurityStatus.WARNING;
            message = "WARNING: Unusual PIR motion with elevated vibration near ATM.";
            alertSeverity = AlertSeverity.MEDIUM;
        } else if (request.isMotionDetected()) {
            status = SecurityStatus.NORMAL;
            message = "PIR motion detected (normal customer approach).";
        }

        logEntry.setSecurityStatus(status);
        logEntry.setAlertMessage(message);
        IotSensorLog saved = iotRepository.save(logEntry);

        if (alertSeverity != null) {
            SecurityAlert alert = new SecurityAlert();
            alert.setAlertType(AlertType.ATM_SECURITY);
            alert.setSeverity(alertSeverity);
            alert.setTitle("ATM Security Incident: " + saved.getAtmId());
            alert.setDescription(saved.getLocation() + " — " + message
                    + " (DoorOpen=" + saved.isDoorOpen()
                    + ", Motion=" + saved.isMotionDetected()
                    + ", Vibration=" + saved.getVibrationLevel() + ")");
            alert.setReferenceId(saved.getAtmId());
            alertRepository.save(alert);
        }

        return saved;
    }

    public List<IotSensorLog> getRecentLogs() {
        return iotRepository.findTop20ByOrderByRecordedAtDesc();
    }

    public IotSensorLog getLatestLog() {
        return iotRepository.findTop1ByOrderByRecordedAtDesc().orElse(null);
    }
}
