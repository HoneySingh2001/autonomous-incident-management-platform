package com.example.Autonomous.Incident.Management.Platform.service;

import com.example.Autonomous.Incident.Management.Platform.dto.CorrelationResult;
import com.example.Autonomous.Incident.Management.Platform.dto.RootCauseAnalysis;
import com.example.Autonomous.Incident.Management.Platform.model.Alert;
import com.example.Autonomous.Incident.Management.Platform.model.Incident;
import com.example.Autonomous.Incident.Management.Platform.repository.AlertRepository;
import com.example.Autonomous.Incident.Management.Platform.repository.IncidentRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.*;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Slf4j
public class AICorrelationEngine {

    private final AlertRepository alertRepository;
    private final IncidentRepository incidentRepository;
    private final IncidentService incidentService;
    private final GeminiRCAService geminiRCAService;
    private final NotificationService notificationService;  // ADD THIS

    @Scheduled(fixedDelay = 60000)
    @Transactional
    public void runCorrelationCycle() {
        log.info("🤖 AI Correlation Engine — starting correlation cycle");

        List<Alert> firingAlerts = alertRepository
                .findByStatus(Alert.AlertStatus.FIRING);

        if (firingAlerts.isEmpty()) {
            log.info("No firing alerts to correlate");
            return;
        }

        log.info("Analyzing {} firing alerts for correlation patterns",
                firingAlerts.size());

        Map<String, List<Alert>> alertsByService = firingAlerts.stream()
                .filter(a -> a.getServiceName() != null)
                .collect(Collectors.groupingBy(Alert::getServiceName));

        detectAlertStorm(firingAlerts);
        detectServiceCascade(alertsByService);
        autoEscalateCritical();

        log.info("🤖 Correlation cycle complete");
    }

    private void detectAlertStorm(List<Alert> alerts) {
        LocalDateTime stormWindow = LocalDateTime.now().minusMinutes(5);

        List<Alert> recentAlerts = alerts.stream()
                .filter(a -> a.getReceivedAt() != null
                        && a.getReceivedAt().isAfter(stormWindow))
                .collect(Collectors.toList());

        if (recentAlerts.size() >= 5) {
            log.warn("🌩️ ALERT STORM DETECTED — {} alerts in last 5 minutes",
                    recentAlerts.size());

            List<String> affectedServices = recentAlerts.stream()
                    .map(Alert::getServiceName)
                    .filter(Objects::nonNull)
                    .distinct()
                    .collect(Collectors.toList());

            Incident.Severity maxSeverity = recentAlerts.stream()
                    .map(Alert::getSeverity)
                    .max(Comparator.comparingInt(Enum::ordinal))
                    .orElse(Incident.Severity.HIGH);

            log.warn("Storm affects services: {} | Max severity: {}",
                    affectedServices, maxSeverity);

            // Call real Gemini AI for root cause
            log.info("🤖 Triggering Gemini RCA for alert storm...");
            RootCauseAnalysis rca = geminiRCAService
                    .analyzeRootCause(recentAlerts);
            log.info("🧠 AI Root Cause: {}", rca.getRootCause());
            log.info("📊 Confidence: {}%", rca.getConfidence());
            log.info("💥 Impact: {}", rca.getEstimatedImpact());

            boolean stormIncidentExists = incidentRepository
                    .findAllActiveIncidents()
                    .stream()
                    .anyMatch(i -> i.getTitle().contains("[STORM]"));

            if (!stormIncidentExists) {
                createCorrelatedIncident(
                        "[STORM] Alert storm detected — "
                                + recentAlerts.size() + " alerts firing",
                        "AI Analysis: " + rca.getRootCause()
                                + " | Affected: " + affectedServices,
                        Incident.Severity.CRITICAL,
                        affectedServices.isEmpty() ? "unknown"
                                : affectedServices.get(0)
                );
            }
        }
    }

    private void detectServiceCascade(
            Map<String, List<Alert>> alertsByService) {

        List<String> failingServices = alertsByService.entrySet()
                .stream()
                .filter(e -> e.getValue().size() >= 2)
                .map(Map.Entry::getKey)
                .collect(Collectors.toList());

        if (failingServices.size() >= 3) {
            log.warn("🔗 CASCADE FAILURE DETECTED — {} services failing: {}",
                    failingServices.size(), failingServices);

            boolean cascadeExists = incidentRepository
                    .findAllActiveIncidents()
                    .stream()
                    .anyMatch(i -> i.getTitle().contains("[CASCADE]"));

            if (!cascadeExists) {
                createCorrelatedIncident(
                        "[CASCADE] Multi-service cascade failure detected",
                        "Services failing: " + failingServices
                                + ". Possible infrastructure or shared dependency issue.",
                        Incident.Severity.CRITICAL,
                        failingServices.get(0)
                );
            }
        }
    }

    private void autoEscalateCritical() {
        LocalDateTime escalationThreshold = LocalDateTime.now()
                .minusMinutes(10);

        List<Incident> unacknowledged = incidentRepository
                .findAllActiveIncidents()
                .stream()
                .filter(i -> i.getSeverity() == Incident.Severity.CRITICAL
                        && i.getStatus() == Incident.Status.OPEN
                        && i.getCreatedAt() != null
                        && i.getCreatedAt().isBefore(escalationThreshold))
                .collect(Collectors.toList());

        if (!unacknowledged.isEmpty()) {
            log.warn("⚠️ AUTO-ESCALATION — {} unacknowledged CRITICAL incidents",
                    unacknowledged.size());

            // Send Slack escalation for each  ← ADD THIS
            unacknowledged.forEach(incident -> {
                log.warn("  → Escalating: {} | Title: {}",
                        incident.getId(), incident.getTitle());
                notificationService
                        .sendCriticalEscalationNotification(incident);
            });
        }
    }

    public CorrelationResult correlateAlert(Alert alert) {
        log.info("Correlating alert: {} from service: {}",
                alert.getAlertName(), alert.getServiceName());

        List<Alert> recentSimilar = alertRepository
                .findByServiceName(alert.getServiceName())
                .stream()
                .filter(a -> a.getStatus() == Alert.AlertStatus.FIRING
                        && !a.getId().equals(alert.getId()))
                .collect(Collectors.toList());

        if (recentSimilar.isEmpty()) {
            return CorrelationResult.builder()
                    .correlated(false)
                    .correlationScore(0.0)
                    .correlationReason("No related alerts found")
                    .build();
        }

        double score = calculateCorrelationScore(alert, recentSimilar);
        List<String> affectedServices = recentSimilar.stream()
                .map(Alert::getServiceName)
                .distinct()
                .collect(Collectors.toList());

        return CorrelationResult.builder()
                .correlated(score > 0.5)
                .correlationScore(score)
                .correlationReason("Found " + recentSimilar.size()
                        + " related alerts from same service")
                .suggestedSeverity(alert.getSeverity())
                .relatedAlertIds(recentSimilar.stream()
                        .map(Alert::getId)
                        .collect(Collectors.toList()))
                .affectedServices(affectedServices)
                .rootCauseHint("Check " + alert.getServiceName()
                        + " service logs and dependencies")
                .build();
    }

    private double calculateCorrelationScore(Alert alert,
                                             List<Alert> related) {
        double score = 0.0;

        long sameService = related.stream()
                .filter(a -> alert.getServiceName() != null
                        && alert.getServiceName().equals(a.getServiceName()))
                .count();
        score += sameService * 0.3;

        long sameSeverity = related.stream()
                .filter(a -> alert.getSeverity() == a.getSeverity())
                .count();
        score += sameSeverity * 0.2;

        LocalDateTime recentWindow = LocalDateTime.now().minusMinutes(5);
        long recentCount = related.stream()
                .filter(a -> a.getReceivedAt() != null
                        && a.getReceivedAt().isAfter(recentWindow))
                .count();
        score += recentCount * 0.5;

        return Math.min(score, 1.0);
    }

    private void createCorrelatedIncident(String title, String description,
                                          Incident.Severity severity,
                                          String serviceName) {
        log.info("Creating correlated incident: {}", title);
        Incident incident = Incident.builder()
                .title(title)
                .description(description)
                .severity(severity)
                .status(Incident.Status.OPEN)
                .source("AI-Correlation-Engine")
                .serviceName(serviceName)
                .build();
        incidentRepository.save(incident);
        log.info("Correlated incident created: {}", incident.getId());
    }
}