package com.example.Autonomous.Incident.Management.Platform.service;

import com.example.Autonomous.Incident.Management.Platform.dto.AlertRequest;
import com.example.Autonomous.Incident.Management.Platform.dto.AlertResponse;
import com.example.Autonomous.Incident.Management.Platform.dto.IncidentRequest;
import com.example.Autonomous.Incident.Management.Platform.dto.IncidentResponse;
import com.example.Autonomous.Incident.Management.Platform.model.Alert;
import com.example.Autonomous.Incident.Management.Platform.model.Incident;
import com.example.Autonomous.Incident.Management.Platform.repository.AlertRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Slf4j
public class AlertService {

    private final AlertRepository alertRepository;
    private final IncidentService incidentService;

    @Transactional
    public AlertResponse processAlert(AlertRequest request) {
        log.info("Processing alert: {} from source: {}",
                request.getAlertName(), request.getSource());

        // Step 1 — Generate fingerprint for deduplication
        String fingerprint = generateFingerprint(request);
        log.info("Alert fingerprint: {}", fingerprint);

        // Step 2 — Check if same alert is already FIRING
        boolean isDuplicate = alertRepository.existsByFingerprintAndStatus(
                fingerprint, Alert.AlertStatus.FIRING);

        if (isDuplicate) {
            log.warn("Duplicate alert suppressed: {} | fingerprint: {}",
                    request.getAlertName(), fingerprint);

            Alert existing = alertRepository.findByFingerprint(fingerprint)
                    .orElseThrow();

            return mapToResponse(existing, true);
        }

        // Step 3 — Save new alert
        Alert alert = Alert.builder()
                .alertName(request.getAlertName())
                .source(request.getSource())
                .serviceName(request.getServiceName())
                .environment(request.getEnvironment())
                .message(request.getMessage())
                .severity(request.getSeverity())
                .status(Alert.AlertStatus.FIRING)
                .fingerprint(fingerprint)
                .labels(request.getLabels() != null
                        ? request.getLabels().toString() : null)
                .build();

        Alert savedAlert = alertRepository.save(alert);
        log.info("Alert saved with ID: {}", savedAlert.getId());

        // Step 4 — Auto create incident from alert
        IncidentResponse incident = autoCreateIncident(request, savedAlert);
        savedAlert.setIncidentId(incident.getId());
        alertRepository.save(savedAlert);

        log.info("Incident auto-created: {} for alert: {}",
                incident.getId(), savedAlert.getId());

        return mapToResponse(savedAlert, false);
    }

    @Transactional
    public AlertResponse resolveAlert(UUID alertId) {
        Alert alert = alertRepository.findById(alertId)
                .orElseThrow(() -> new RuntimeException(
                        "Alert not found with id: " + alertId));

        alert.setStatus(Alert.AlertStatus.RESOLVED);
        alert.setResolvedAt(LocalDateTime.now());
        alertRepository.save(alert);

        // Auto resolve the linked incident
        if (alert.getIncidentId() != null) {
            incidentService.updateStatus(
                    alert.getIncidentId(), Incident.Status.RESOLVED);
            log.info("Auto-resolved incident: {} from alert: {}",
                    alert.getIncidentId(), alertId);
        }

        return mapToResponse(alert, false);
    }

    @Transactional(readOnly = true)
    public List<AlertResponse> getAllAlerts() {
        return alertRepository.findAll()
                .stream()
                .map(a -> mapToResponse(a, false))
                .collect(Collectors.toList());
    }

    @Transactional(readOnly = true)
    public List<AlertResponse> getFiringAlerts() {
        return alertRepository.findByStatus(Alert.AlertStatus.FIRING)
                .stream()
                .map(a -> mapToResponse(a, false))
                .collect(Collectors.toList());
    }

    // Generates a unique fingerprint for deduplication
    // Same alert from same service = same fingerprint
    private String generateFingerprint(AlertRequest request) {
        String raw = request.getAlertName()
                + "|" + request.getSource()
                + "|" + request.getServiceName()
                + "|" + request.getSeverity();
        try {
            MessageDigest digest = MessageDigest.getInstance("SHA-256");
            byte[] hash = digest.digest(raw.getBytes(StandardCharsets.UTF_8));
            StringBuilder hex = new StringBuilder();
            for (byte b : hash) {
                hex.append(String.format("%02x", b));
            }
            return hex.toString();
        } catch (NoSuchAlgorithmException e) {
            log.error("Fingerprint generation failed", e);
            return UUID.randomUUID().toString();
        }
    }

    private IncidentResponse autoCreateIncident(AlertRequest request,
                                                Alert alert) {
        IncidentRequest incidentRequest = IncidentRequest.builder()
                .title("[AUTO] " + request.getAlertName())
                .description("Auto-created from alert. Source: "
                        + request.getSource()
                        + " | Message: " + request.getMessage())
                .severity(request.getSeverity())
                .source(request.getSource())
                .serviceName(request.getServiceName())
                .build();

        return incidentService.createIncident(incidentRequest);
    }

    private AlertResponse mapToResponse(Alert alert, boolean deduplicated) {
        return AlertResponse.builder()
                .id(alert.getId())
                .alertName(alert.getAlertName())
                .source(alert.getSource())
                .serviceName(alert.getServiceName())
                .environment(alert.getEnvironment())
                .message(alert.getMessage())
                .severity(alert.getSeverity())
                .status(alert.getStatus())
                .fingerprint(alert.getFingerprint())
                .incidentId(alert.getIncidentId())
                .receivedAt(alert.getReceivedAt())
                .resolvedAt(alert.getResolvedAt())
                .deduplicated(deduplicated)
                .build();
    }
}