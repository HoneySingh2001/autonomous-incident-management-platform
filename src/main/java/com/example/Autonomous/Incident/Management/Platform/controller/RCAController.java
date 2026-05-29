package com.example.Autonomous.Incident.Management.Platform.controller;

import com.example.Autonomous.Incident.Management.Platform.dto.RootCauseAnalysis;
import com.example.Autonomous.Incident.Management.Platform.model.Alert;
import com.example.Autonomous.Incident.Management.Platform.model.Incident;
import com.example.Autonomous.Incident.Management.Platform.repository.AlertRepository;
import com.example.Autonomous.Incident.Management.Platform.repository.IncidentRepository;
import com.example.Autonomous.Incident.Management.Platform.service.GeminiRCAService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/v1/rca")
@RequiredArgsConstructor
public class RCAController {

    private final GeminiRCAService geminiRCAService;
    private final AlertRepository alertRepository;
    private final IncidentRepository incidentRepository;

    // Analyze all firing alerts
    @PostMapping("/analyze-alerts")
    public ResponseEntity<RootCauseAnalysis> analyzeAlerts() {
        List<Alert> firingAlerts = alertRepository
                .findByStatus(Alert.AlertStatus.FIRING);

        if (firingAlerts.isEmpty()) {
            return ResponseEntity.ok(RootCauseAnalysis.builder()
                    .rootCause("No firing alerts to analyze")
                    .confidence(100)
                    .aiGenerated(false)
                    .analyzedAt(LocalDateTime.now())
                    .build());
        }

        RootCauseAnalysis rca = geminiRCAService.analyzeRootCause(firingAlerts);
        rca.setAnalyzedAt(LocalDateTime.now());
        return ResponseEntity.ok(rca);
    }

    // Analyze specific incident
    @PostMapping("/analyze-incident/{incidentId}")
    public ResponseEntity<RootCauseAnalysis> analyzeIncident(
            @PathVariable UUID incidentId) {

        Incident incident = incidentRepository.findById(incidentId)
                .orElseThrow(() -> new RuntimeException(
                        "Incident not found: " + incidentId));

        List<Alert> relatedAlerts = alertRepository
                .findByServiceName(incident.getServiceName());

        RootCauseAnalysis rca = geminiRCAService
                .analyzeIncident(incident, relatedAlerts);
        rca.setAnalyzedAt(LocalDateTime.now());
        return ResponseEntity.ok(rca);
    }

    // Generate runbook for incident
    @PostMapping("/runbook/{incidentId}")
    public ResponseEntity<String> generateRunbook(
            @PathVariable UUID incidentId) {

        Incident incident = incidentRepository.findById(incidentId)
                .orElseThrow(() -> new RuntimeException(
                        "Incident not found: " + incidentId));

        String runbook = geminiRCAService.generateRunbook(incident);
        return ResponseEntity.ok(runbook);
    }
}
