package com.smartbanking.fraud.controller;

import com.smartbanking.fraud.dto.IotReadingRequest;
import com.smartbanking.fraud.entity.IotSensorLog;
import com.smartbanking.fraud.service.IotSecurityService;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/iot")
public class IotController {

    private final IotSecurityService iotSecurityService;
    private final String iotApiKey;

    public IotController(IotSecurityService iotSecurityService,
                         @Value("${app.iot.api-key}") String iotApiKey) {
        this.iotSecurityService = iotSecurityService;
        this.iotApiKey = iotApiKey;
    }

    /**
     * Accepts readings from physical ESP32 hardware (authenticated via X-IoT-API-Key)
     * or from authenticated dashboard users.
     */
    @PostMapping("/readings")
    public ResponseEntity<?> ingestReading(
            @RequestHeader(value = "X-IoT-API-Key", required = false) String apiKey,
            @Valid @RequestBody IotReadingRequest request,
            Authentication authentication) {
        boolean hasValidKey = apiKey != null && apiKey.equals(iotApiKey);
        boolean isAuthenticatedUser = authentication != null && authentication.isAuthenticated();

        if (!hasValidKey && !isAuthenticatedUser) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                    .body(Map.of("error", "Valid X-IoT-API-Key or user authentication required"));
        }

        return ResponseEntity.ok(iotSecurityService.processReading(request));
    }

    @PostMapping("/simulate")
    public ResponseEntity<IotSensorLog> simulateReading(
            @RequestParam(defaultValue = "false") boolean intrusion) {
        IotReadingRequest req = new IotReadingRequest();
        req.setAtmId("ATM-BLR-01");
        req.setLocation("MG Road Branch, Bengaluru");
        req.setSourceMode("SIMULATED");
        req.setTemperatureC(intrusion ? 29.4 : 24.6);

        if (intrusion) {
            req.setMotionDetected(true);
            req.setDoorOpen(true);
            req.setVibrationLevel(4.2);
            req.setAuthorizedMaintenance(false);
        } else {
            req.setMotionDetected(true);
            req.setDoorOpen(false);
            req.setVibrationLevel(0.2);
            req.setAuthorizedMaintenance(false);
        }

        return ResponseEntity.ok(iotSecurityService.processReading(req));
    }

    @GetMapping("/logs")
    public ResponseEntity<List<IotSensorLog>> getLogs() {
        return ResponseEntity.ok(iotSecurityService.getRecentLogs());
    }

    @GetMapping("/status")
    public ResponseEntity<?> getLatestStatus() {
        IotSensorLog latest = iotSecurityService.getLatestLog();
        if (latest == null) {
            return ResponseEntity.ok(Map.of("securityStatus", "NO_DATA"));
        }
        return ResponseEntity.ok(latest);
    }
}
