package com.example.Autonomous.Incident.Management.Platform.controller;

import com.example.Autonomous.Incident.Management.Platform.dto.AlertRequest;
import com.example.Autonomous.Incident.Management.Platform.dto.AlertResponse;
import com.example.Autonomous.Incident.Management.Platform.service.AlertService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/v1/alerts")
@RequiredArgsConstructor
@Tag(name = "Alerts", description = "Alert ingestion and deduplication APIs")
public class AlertController {

    private final AlertService alertService;

    @PostMapping
    @Operation(
            summary = "Process incoming alert",
            description = "Ingests alert, deduplicates via fingerprint, auto-creates incident"
    )
    public ResponseEntity<AlertResponse> processAlert(
            @Valid @RequestBody AlertRequest request) {
        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(alertService.processAlert(request));
    }

    @PatchMapping("/{id}/resolve")
    @Operation(
            summary = "Resolve an alert",
            description = "Resolves alert and auto-resolves linked incident"
    )
    public ResponseEntity<AlertResponse> resolveAlert(
            @PathVariable UUID id) {
        return ResponseEntity.ok(alertService.resolveAlert(id));
    }

    @GetMapping
    @Operation(summary = "Get all alerts")
    public ResponseEntity<List<AlertResponse>> getAllAlerts() {
        return ResponseEntity.ok(alertService.getAllAlerts());
    }

    @GetMapping("/firing")
    @Operation(summary = "Get all firing alerts")
    public ResponseEntity<List<AlertResponse>> getFiringAlerts() {
        return ResponseEntity.ok(alertService.getFiringAlerts());
    }
}