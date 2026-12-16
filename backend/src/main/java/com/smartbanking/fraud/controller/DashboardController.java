package com.smartbanking.fraud.controller;

import com.smartbanking.fraud.dto.DashboardSummaryResponse;
import com.smartbanking.fraud.entity.SecurityAlert;
import com.smartbanking.fraud.service.DashboardService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api")
public class DashboardController {

    private final DashboardService dashboardService;

    public DashboardController(DashboardService dashboardService) {
        this.dashboardService = dashboardService;
    }

    @GetMapping("/health")
    public ResponseEntity<Map<String, String>> health() {
        return ResponseEntity.ok(Map.of("status", "UP", "service", "smart-banking-backend"));
    }

    @GetMapping("/dashboard/summary")
    public ResponseEntity<DashboardSummaryResponse> getSummary() {
        return ResponseEntity.ok(dashboardService.getSummary());
    }

    @GetMapping("/alerts")
    public ResponseEntity<List<SecurityAlert>> getAlerts() {
        return ResponseEntity.ok(dashboardService.getAllAlerts());
    }

    @PatchMapping("/alerts/{id}/resolve")
    public ResponseEntity<SecurityAlert> resolveAlert(@PathVariable Long id) {
        return ResponseEntity.ok(dashboardService.resolveAlert(id));
    }
}
